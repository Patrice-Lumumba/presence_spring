package be.centrelinguistique.notifications.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Service @Slf4j
public class WhatsAppService {

    private final RestClient restClient;
    private final String session;
    private final String secretKey;
    private final boolean enabled;

    public WhatsAppService(
            @Value("${whatsapp.api-url:}") String apiUrl,
            @Value("${whatsapp.session:}") String session,
            @Value("${whatsapp.secret-key:}") String secretKey) {
        this.session = session;
        this.secretKey = secretKey;
        this.enabled = !apiUrl.isBlank();
        this.restClient = enabled ? RestClient.builder().baseUrl(apiUrl).build() : RestClient.builder().build();
    }

    public boolean envoyer(String numero, String message) {
        if (!enabled) { log.warn("WhatsApp non configuré — message ignoré."); return false; }
        try {
            String tel = normaliser(numero);
            restClient.post()
                .uri("/api/{session}/send-message", session)
                .header("Authorization", secretKey)
                .body(Map.of("phone", tel, "message", message, "isGroup", false))
                .retrieve().toBodilessEntity();
            log.info("WhatsApp envoyé → {}", tel);
            return true;
        } catch (Exception e) {
            log.error("Échec WhatsApp → {} : {}", numero, e.getMessage());
            return false;
        }
    }

    private String normaliser(String n) {
        n = n.replaceAll("[\\s\\-.]", "");
        if (n.startsWith("0")) n = "+32" + n.substring(1);
        if (!n.startsWith("+")) n = "+" + n;
        return n;
    }
}
