package be.centrelinguistique.presences.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
public record PresenceResponse(UUID id, UUID utilisateurId, UUID sessionId,
        OffsetDateTime pointeA, String methode, String note) {}
