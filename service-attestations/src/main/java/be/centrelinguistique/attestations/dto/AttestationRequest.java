package be.centrelinguistique.attestations.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;
public record AttestationRequest(@NotNull UUID utilisateurId, @NotNull UUID coursId,
        @NotNull LocalDate periodDebut, @NotNull LocalDate periodeFin) {}
