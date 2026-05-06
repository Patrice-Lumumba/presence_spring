package be.centrelinguistique.utilisateurs.dto;
import jakarta.validation.constraints.*;
public record CreateUtilisateurRequest(
    @NotBlank String nom, @NotBlank String prenom,
    @Email @NotBlank String email,
    String telephone, String whatsapp,
    @NotBlank String role, @NotNull java.util.UUID authId) {}
