package be.centrelinguistique.presences.controller;

import be.centrelinguistique.presences.dto.*;
import be.centrelinguistique.presences.service.PresenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController @RequestMapping("/api/presences") @RequiredArgsConstructor
public class PresenceController {

    private final PresenceService presenceService;

    /** Scan QR par l'étudiant */
    @PostMapping("/scan")
    public ResponseEntity<PresenceResponse> scan(@Valid @RequestBody ScanQrRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(presenceService.validerScanQR(req));
    }

    /** Saisie manuelle par un admin */
    @PostMapping("/manuelle")
    public ResponseEntity<PresenceResponse> manuelle(
            @Valid @RequestBody PresenceManuelleRequest req,
            @RequestHeader("X-User-Id") UUID adminId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(presenceService.ajouterManuelle(req, adminId));
    }

    /** Historique d'un utilisateur */
    @GetMapping("/utilisateur/{id}")
    public ResponseEntity<List<PresenceResponse>> parUtilisateur(@PathVariable UUID id) {
        return ResponseEntity.ok(presenceService.historiqueUtilisateur(id));
    }

    /** Historique d'une session (pour l'admin) */
    @GetMapping("/session/{id}")
    public ResponseEntity<List<PresenceResponse>> parSession(@PathVariable UUID id) {
        return ResponseEntity.ok(presenceService.historiqueSession(id));
    }

    /** Historique sur période */
    @GetMapping("/utilisateur/{id}/periode")
    public ResponseEntity<List<PresenceResponse>> parPeriode(
            @PathVariable UUID id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(presenceService.historiquePeriode(id, debut, fin));
    }
}
