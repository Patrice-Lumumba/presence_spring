package be.centrelinguistique.auth.dto;
import be.centrelinguistique.auth.entity.UtilisateurAuth.Role;
import jakarta.validation.constraints.*;
public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min=8) String password, @NotNull Role role) {}
