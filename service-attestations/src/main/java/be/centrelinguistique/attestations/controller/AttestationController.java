package be.centrelinguistique.attestations.controller;

import be.centrelinguistique.attestations.dto.AttestationRequest;
import be.centrelinguistique.attestations.service.AttestationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/attestations") @RequiredArgsConstructor
public class AttestationController {
    private final AttestationService service;

    @PostMapping(value="/generer", produces=MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generer(@Valid @RequestBody AttestationRequest req) throws Exception {
        byte[] pdf = service.genererAttestation(req);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attestation.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }
}
