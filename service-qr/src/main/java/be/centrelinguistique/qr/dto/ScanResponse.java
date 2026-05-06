package be.centrelinguistique.qr.dto;
import java.time.OffsetDateTime;
import java.util.UUID;
public record ScanResponse(boolean valide, String raison, UUID presenceId, OffsetDateTime pointeA) {}
