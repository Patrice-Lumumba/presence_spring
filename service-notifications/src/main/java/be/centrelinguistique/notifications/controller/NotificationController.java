package be.centrelinguistique.notifications.controller;

import be.centrelinguistique.notifications.dto.*;
import be.centrelinguistique.notifications.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notifService;

    @PostMapping("/rappel-absence")
    public ResponseEntity<Void> rappelAbsence(@RequestBody RappelAbsenceRequest req) {
        notifService.envoyerRappelAbsence(req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/rappel-fin-inscription")
    public ResponseEntity<Void> rappelFinInscription(@RequestBody RappelInscriptionRequest req) {
        notifService.envoyerRappelFinInscription(req);
        return ResponseEntity.ok().build();
    }
}
