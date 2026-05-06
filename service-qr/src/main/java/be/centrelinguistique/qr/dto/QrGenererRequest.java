package be.centrelinguistique.qr.dto;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public record QrGenererRequest(@NotNull UUID sessionId) {}
