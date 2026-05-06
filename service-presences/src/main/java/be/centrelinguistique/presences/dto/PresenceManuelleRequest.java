package be.centrelinguistique.presences.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public record PresenceManuelleRequest(@NotNull UUID utilisateurId, @NotNull UUID sessionId, String note) {}
