package be.centrelinguistique.utilisateurs.dto;
public record UpdateUtilisateurRequest(String nom, String prenom, String telephone, String whatsapp, Boolean actif) {}
