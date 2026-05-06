package be.centrelinguistique.presences.client;
import be.centrelinguistique.presences.dto.ScanQrRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "service-qr", url = "${services.qr-url:http://localhost:8084}")
public interface QrServiceClient {
    @PostMapping("/api/qr/scanner")
    Map<String,Object> scanner(@RequestBody ScanQrRequest req);

    @PostMapping("/api/qr/sessions/{id}/activer")
    ResponseEntity<Void> activerSession(@PathVariable UUID id);

    @PostMapping("/api/qr/sessions/{id}/desactiver")
    ResponseEntity<Void> desactiverSession(@PathVariable UUID id);

    @PostMapping("/api/qr/generer")
    Map<String,Object> genererQR(@RequestBody Map<String,UUID> body);
}
