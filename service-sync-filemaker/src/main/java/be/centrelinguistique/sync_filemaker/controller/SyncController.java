package be.centrelinguistique.sync_filemaker.controller;

import be.centrelinguistique.sync_filemaker.service.SyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/sync") @RequiredArgsConstructor
public class SyncController {
    private final SyncService syncService;

    /** Déclencher une synchronisation manuelle */
    @PostMapping("/filemaker")
    public ResponseEntity<Map<String,String>> syncManuelle() {
        syncService.syncAll();
        return ResponseEntity.ok(Map.of("status","Synchronisation lancée."));
    }
}
