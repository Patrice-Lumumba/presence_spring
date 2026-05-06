package be.centrelinguistique.sync_filemaker.service;

import lombok.extern.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.*;

@Component @Slf4j
public class FileMakerClient {

    private final RestClient restClient;
    private final String database;
    private final String username;
    private final String password;

    public FileMakerClient(
            @Value("${fm.host}") String host,
            @Value("${fm.port:443}") int port,
            @Value("${fm.database}") String database,
            @Value("${fm.username}") String username,
            @Value("${fm.password}") String password) {
        this.database = database;
        this.username = username;
        this.password = password;
        this.restClient = RestClient.builder()
            .baseUrl("https://" + host + ":" + port + "/fmi/data/v2")
            .build();
    }

    private String getToken() {
        String credentials = Base64.getEncoder().encodeToString(
            (username + ":" + password).getBytes());
        try {
            var resp = restClient.post()
                .uri("/databases/{db}/sessions", database)
                .header("Authorization", "Basic " + credentials)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{}")
                .retrieve()
                .toEntity(Map.class);
            return (String) ((Map<?,?>) resp.getBody().get("response")).get("token");
        } catch (Exception e) {
            log.error("Impossible d'obtenir un token FileMaker : {}", e.getMessage());
            throw new RuntimeException("Connexion FileMaker échouée.");
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String,Object>> findAllRecords(String layout) {
        String token = getToken();
        try {
            var resp = restClient.get()
                .uri("/databases/{db}/layouts/{layout}/records?_limit=1000", database, layout)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .toEntity(Map.class);
            Map<?,?> response = (Map<?,?>) resp.getBody().get("response");
            return (List<Map<String,Object>>) response.get("data");
        } catch (Exception e) {
            log.error("Erreur lecture layout {} : {}", layout, e.getMessage());
            return Collections.emptyList();
        } finally {
            releaseToken(token);
        }
    }

    private void releaseToken(String token) {
        try {
            restClient.delete()
                .uri("/databases/{db}/sessions/{token}", database, token)
                .retrieve().toBodilessEntity();
        } catch (Exception ignored) {}
    }
}
