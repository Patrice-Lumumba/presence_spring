package be.centrelinguistique.presences.service;

import be.centrelinguistique.presences.client.*;
import be.centrelinguistique.presences.dto.*;
import be.centrelinguistique.presences.entity.Presence;
import be.centrelinguistique.presences.exception.*;
import be.centrelinguistique.presences.repository.PresenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service @RequiredArgsConstructor @Slf4j
public class PresenceService {

    private final PresenceRepository presenceRepo;
    private final QrServiceClient qrClient;
    private final NotificationServiceClient notifClient;

    @Transactional
    public PresenceResponse validerScanQR(ScanQrRequest req) {
        // Déléguer la validation au service-qr
        Map<String, Object> qrResult = qrClient.scanner(req);
        boolean valide = Boolean.TRUE.equals(qrResult.get("valide"));

        if (!valide) {
            String raison = (String) qrResult.getOrDefault("raison", "Scan invalide.");
            throw new PresenceException(raison);
        }

        // Extraire la sessionId du payload
        String payload = req.tokenPayload();
        UUID sessionId;
        try { sessionId = UUID.fromString(payload.split(":")[1]); }
        catch (Exception e) { throw new PresenceException("Token malformé."); }

        // Vérifier doublon
        if (presenceRepo.existsByUtilisateurIdAndSessionId(req.utilisateurId(), sessionId))
            throw new PresenceException("Présence déjà enregistrée pour cette session.");

        Presence presence = presenceRepo.save(Presence.builder()
                .utilisateurId(req.utilisateurId())
                .sessionId(sessionId)
                .methode(Presence.Methode.qr_scan)
                .build());

        log.info("Présence QR enregistrée — utilisateur {} session {}", req.utilisateurId(), sessionId);
        return toDto(presence);
    }

    @Transactional
    public PresenceResponse ajouterManuelle(PresenceManuelleRequest req, UUID adminId) {
        if (presenceRepo.existsByUtilisateurIdAndSessionId(req.utilisateurId(), req.sessionId()))
            throw new PresenceException("Présence déjà enregistrée.");

        Presence presence = presenceRepo.save(Presence.builder()
                .utilisateurId(req.utilisateurId())
                .sessionId(req.sessionId())
                .methode(Presence.Methode.manuel_admin)
                .validePar(adminId)
                .note(req.note())
                .build());

        log.info("Présence manuelle — admin {} pour utilisateur {}", adminId, req.utilisateurId());
        return toDto(presence);
    }

    @Transactional(readOnly = true)
    public List<PresenceResponse> historiqueUtilisateur(UUID utilisateurId) {
        return presenceRepo.findByUtilisateurIdOrderByPointeADesc(utilisateurId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PresenceResponse> historiqueSession(UUID sessionId) {
        return presenceRepo.findBySessionId(sessionId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PresenceResponse> historiquePeriode(UUID utilisateurId, LocalDate debut, LocalDate fin) {
        return presenceRepo.findByUtilisateurAndPeriode(utilisateurId, debut, fin)
                .stream().map(this::toDto).toList();
    }

    private PresenceResponse toDto(Presence p) {
        return new PresenceResponse(p.getId(), p.getUtilisateurId(), p.getSessionId(),
                p.getPointeA(), p.getMethode().name(), p.getNote());
    }
}
