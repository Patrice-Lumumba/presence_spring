package be.centrelinguistique.sync_filemaker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.*;

@Service @RequiredArgsConstructor @Slf4j
public class SyncService {

    private final FileMakerClient fmClient;

    @Value("${services.utilisateurs-url:http://localhost:8082}")
    private String utilisateursUrl;

    @Value("${services.cours-url:http://localhost:8083}")
    private String coursUrl;

    private final RestClient restClient = RestClient.create();

    /** Synchronisation toutes les N minutes (configurable) */
    @Scheduled(fixedDelayString = "${sync.interval-ms:600000}")
    public void syncAll() {
        log.info("== Début synchronisation FileMaker ==");
        syncUtilisateurs();
        syncCours();
        syncInscriptions();
        log.info("== Fin synchronisation FileMaker ==");
    }

    private void syncUtilisateurs() {
        List<Map<String,Object>> records = fmClient.findAllRecords("Etudiants");
        log.info("Sync utilisateurs — {} enregistrements FileMaker", records.size());
        records.forEach(r -> {
            Map<String,Object> fieldData = (Map<String,Object>) r.get("fieldData");
            try {
                Map<String,Object> payload = Map.of(
                    "fmId",      String.valueOf(r.get("recordId")),
                    "nom",       fieldData.getOrDefault("Nom",""),
                    "prenom",    fieldData.getOrDefault("Prenom",""),
                    "email",     fieldData.getOrDefault("Email",""),
                    "telephone", fieldData.getOrDefault("Telephone",""),
                    "whatsapp",  fieldData.getOrDefault("WhatsApp","")
                );
                restClient.post()
                    .uri(utilisateursUrl + "/api/utilisateurs/sync")
                    .body(payload).retrieve().toBodilessEntity();
            } catch (Exception e) {
                log.warn("Erreur sync utilisateur fm_id={} : {}", r.get("recordId"), e.getMessage());
            }
        });
    }

    private void syncCours() {
        List<Map<String,Object>> records = fmClient.findAllRecords("Cours");
        log.info("Sync cours — {} enregistrements", records.size());
        records.forEach(r -> {
            Map<String,Object> fieldData = (Map<String,Object>) r.get("fieldData");
            try {
                Map<String,Object> payload = Map.of(
                    "fmId",         String.valueOf(r.get("recordId")),
                    "langue",       fieldData.getOrDefault("Langue",""),
                    "niveau",       fieldData.getOrDefault("Niveau","A1"),
                    "salle",        fieldData.getOrDefault("Salle",""),
                    "heureDebut",   fieldData.getOrDefault("HeureDebut",""),
                    "heureFin",     fieldData.getOrDefault("HeureFin",""),
                    "joursSemaine", fieldData.getOrDefault("Jours","")
                );
                restClient.post()
                    .uri(coursUrl + "/api/cours/sync")
                    .body(payload).retrieve().toBodilessEntity();
            } catch (Exception e) {
                log.warn("Erreur sync cours fm_id={} : {}", r.get("recordId"), e.getMessage());
            }
        });
    }

    private void syncInscriptions() {
        List<Map<String,Object>> records = fmClient.findAllRecords("Inscriptions");
        log.info("Sync inscriptions — {} enregistrements", records.size());
        // Même pattern que ci-dessus — adapté au layout FM réel
    }
}
