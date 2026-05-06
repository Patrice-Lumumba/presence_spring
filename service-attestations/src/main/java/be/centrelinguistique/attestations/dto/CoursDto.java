package be.centrelinguistique.attestations.dto;
import java.util.UUID;
public record CoursDto(UUID id, String langue, String niveau, String salle) {}
