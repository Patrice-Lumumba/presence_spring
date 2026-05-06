package be.centrelinguistique.qr.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public record ScanRequest(@NotBlank String tokenPayload, @NotNull UUID utilisateurId) {}
