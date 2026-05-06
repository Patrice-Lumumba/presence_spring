package be.centrelinguistique.utilisateurs.controller;

import be.centrelinguistique.utilisateurs.dto.*;
import be.centrelinguistique.utilisateurs.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController @RequestMapping("/api/utilisateurs") @RequiredArgsConstructor
public class UtilisateurController {
    private final UtilisateurService service;

    @PostMapping
    public ResponseEntity<UtilisateurDto> creer(@Valid @RequestBody CreateUtilisateurRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.creer(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurDto> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<UtilisateurDto>> findAll(
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int size) {
        return ResponseEntity.ok(service.findAll(page, size));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UtilisateurDto> modifier(@PathVariable UUID id,
            @RequestBody UpdateUtilisateurRequest req) {
        return ResponseEntity.ok(service.modifier(id, req));
    }
}
