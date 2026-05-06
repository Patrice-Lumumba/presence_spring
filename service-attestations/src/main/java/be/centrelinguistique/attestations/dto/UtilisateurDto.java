package be.centrelinguistique.attestations.dto;
import java.util.UUID;
public record UtilisateurDto(UUID id, String nom, String prenom, String email) {}
