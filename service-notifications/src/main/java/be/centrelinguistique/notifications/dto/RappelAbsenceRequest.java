package be.centrelinguistique.notifications.dto;
import java.util.UUID;
public record RappelAbsenceRequest(UUID utilisateurId, String prenom, String cours, String date, UUID sessionId) {}
