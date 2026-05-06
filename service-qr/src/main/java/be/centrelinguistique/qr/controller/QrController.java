package be.centrelinguistique.qr.controller;

import be.centrelinguistique.qr.dto.*;
import be.centrelinguistique.qr.service.QrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/qr") @RequiredArgsConstructor
public class QrController {
    private final QrService qrService;

    @PostMapping("/generer")
    public ResponseEntity<QrResponse> generer(@Valid @RequestBody QrGenererRequest req) {
        return ResponseEntity.ok(qrService.genererQR(req.sessionId()));
    }

    @PostMapping("/scanner")
    public ResponseEntity<ScanResponse> scanner(@Valid @RequestBody ScanRequest req) {
        return ResponseEntity.ok(qrService.validerScan(req));
    }

    @PostMapping("/sessions/{id}/activer")
    public ResponseEntity<Void> activer(@PathVariable UUID id) {
        qrService.activerSession(id); return ResponseEntity.ok().build();
    }

    @PostMapping("/sessions/{id}/desactiver")
    public ResponseEntity<Void> desactiver(@PathVariable UUID id) {
        qrService.desactiverSession(id); return ResponseEntity.ok().build();
    }
}
