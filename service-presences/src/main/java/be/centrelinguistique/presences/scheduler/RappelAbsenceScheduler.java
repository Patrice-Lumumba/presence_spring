package be.centrelinguistique.presences.scheduler;

import be.centrelinguistique.presences.client.NotificationServiceClient;
import be.centrelinguistique.presences.repository.PresenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;
import java.util.*;

/**
 * Vérifie N minutes après la fin d'un cours si des étudiants inscrits
 * n'ont pas de présence enregistrée → envoi rappel WhatsApp.
 */
@Component @RequiredArgsConstructor @Slf4j
public class RappelAbsenceScheduler {

    private final PresenceRepository presenceRepo;
    private final NotificationServiceClient notifClient;

    @Value("${rappel.absence-delai-minutes:20}")
    private int delaiMinutes;

    @Value("${services.cours-url:http://localhost:8083}")
    private String coursUrl;

    private final RestClient restClient = RestClient.create();

    /** Toutes les 5 minutes, chercher les sessions terminées sans présence */
    @Scheduled(fixedDelay = 300_000)
    public void verifierAbsences() {
        OffsetDateTime limite = OffsetDateTime.now().minusMinutes(delaiMinutes);

        try {
            // Récupérer les sessions terminées récemment
            List<Map<String,Object>> sessions = restClient.get()
                .uri(coursUrl + "/api/cours/sessions/terminees-avant?limite=" + limite.toInstant().toEpochMilli())
                .retrieve().toEntity(List.class).getBody();

            if (sessions == null) return;

            sessions.forEach(session -> {
                UUID sessionId = UUID.fromString(String.valueOf(session.get("id")));
                List<Map<String,Object>> inscrits = (List<Map<String,Object>>) session.get("inscrits");
                if (inscrits == null) return;

                inscrits.forEach(etudiant -> {
                    UUID uid = UUID.fromString(String.valueOf(etudiant.get("utilisateurId")));
                    boolean present = presenceRepo.existsByUtilisateurIdAndSessionId(uid, sessionId);
                    if (!present) {
                        notifClient.envoyerRappelAbsence(Map.of(
                            "utilisateurId", uid.toString(),
                            "prenom",  etudiant.get("prenom"),
                            "cours",   session.get("langue"),
                            "date",    session.get("dateSession"),
                            "sessionId", sessionId.toString()
                        ));
                        log.info("Rappel absence envoyé — utilisateur {} session {}", uid, sessionId);
                    }
                });
            });
        } catch (Exception e) {
            log.error("Erreur scheduler absence : {}", e.getMessage());
        }
    }
}
