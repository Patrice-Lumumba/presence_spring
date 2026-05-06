package be.centrelinguistique.attestations.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
public record PresenceDto(UUID id, UUID utilisateurId, UUID sessionId, OffsetDateTime pointeA, String methode) {}
