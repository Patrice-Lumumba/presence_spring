package be.centrelinguistique.notifications.dto;
import java.util.UUID;
public record RappelInscriptionRequest(UUID utilisateurId, String prenom, String cours,
        String dateFin, int joursRestants, UUID inscriptionId) {}
