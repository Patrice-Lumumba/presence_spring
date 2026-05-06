package be.centrelinguistique.qr.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
public record QrResponse(UUID tokenId, String qrImageBase64, OffsetDateTime expireAt, int dureeMinutes) {}
