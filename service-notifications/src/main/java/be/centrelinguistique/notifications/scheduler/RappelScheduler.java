package be.centrelinguistique.notifications.scheduler;

import be.centrelinguistique.notifications.dto.RappelInscriptionRequest;
import be.centrelinguistique.notifications.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.*;

@Component @RequiredArgsConstructor @Slf4j
public class RappelScheduler {

    private final NotificationService notifService;

    @Value("${rappel.inscription-jours-avant:21}")
    private int joursAvant;

    @Value("${services.cours-url:http://localhost:8083}")
    private String coursUrl;

    private final RestClient restClient = RestClient.create();

    /** Vérifie chaque jour à 9h les inscriptions proches de l'expiration */
    @Scheduled(cron = "0 0 9 * * *")
    public void verifierFinInscriptions() {
        log.info("Vérification inscriptions expirant dans {} jours", joursAvant);
        LocalDate dateRef = LocalDate.now().plusDays(joursAvant);

        try {
            List<Map<String,Object>> inscriptions = restClient.get()
                .uri(coursUrl + "/api/cours/inscriptions/expirant?date=" + dateRef)
                .retrieve().toEntity(List.class).getBody();

            if (inscriptions == null) return;

            inscriptions.forEach(insc -> {
                try {
                    notifService.envoyerRappelFinInscription(new RappelInscriptionRequest(
                        UUID.fromString(String.valueOf(insc.get("utilisateurId"))),
                        String.valueOf(insc.get("prenom")),
                        String.valueOf(insc.get("langue")),
                        String.valueOf(insc.get("dateFin")),
                        joursAvant,
                        UUID.fromString(String.valueOf(insc.get("id")))
                    ));
                } catch (Exception e) {
                    log.warn("Erreur rappel inscription : {}", e.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Erreur scheduler fin inscription : {}", e.getMessage());
        }
    }
}
