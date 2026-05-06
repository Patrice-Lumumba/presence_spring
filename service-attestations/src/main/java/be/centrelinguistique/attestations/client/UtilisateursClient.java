package be.centrelinguistique.attestations.client;
import be.centrelinguistique.attestations.dto.UtilisateurDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@FeignClient(name="utilisateurs", url="${services.utilisateurs-url:http://localhost:8082}")
public interface UtilisateursClient {
    @GetMapping("/api/utilisateurs/{id}")
    UtilisateurDto findById(@PathVariable UUID id);
}
