package be.centrelinguistique.presences.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public record ScanQrRequest(@NotBlank String tokenPayload, @NotNull UUID utilisateurId) {}
