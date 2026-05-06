package be.centrelinguistique.attestations.client;
import be.centrelinguistique.attestations.dto.PresenceDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@FeignClient(name="presences", url="${services.presences-url:http://localhost:8085}")
public interface PresencesClient {
    @GetMapping("/api/presences/utilisateur/{id}/periode")
    List<PresenceDto> parPeriode(@PathVariable UUID id,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate debut,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fin);
}
