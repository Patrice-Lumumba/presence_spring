package be.centrelinguistique.presences.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "service-notifications", url = "${services.notifications-url:http://localhost:8086}")
public interface NotificationServiceClient {
    @PostMapping("/api/notifications/rappel-absence")
    void envoyerRappelAbsence(@RequestBody Map<String,Object> payload);
}
