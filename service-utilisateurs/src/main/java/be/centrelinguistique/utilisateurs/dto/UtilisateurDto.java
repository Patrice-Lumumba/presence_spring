package be.centrelinguistique.utilisateurs.dto;
import java.util.UUID;
public record UtilisateurDto(UUID id, String nom, String prenom, String email,
        String telephone, String whatsapp, String role, boolean actif) {}
