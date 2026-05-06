package be.centrelinguistique.notifications.service;

import be.centrelinguistique.notifications.dto.*;
import be.centrelinguistique.notifications.entity.Rappel;
import be.centrelinguistique.notifications.entity.Rappel.*;
import be.centrelinguistique.notifications.repository.RappelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Slf4j
public class NotificationService {

    private final RappelRepository rappelRepo;
    private final WhatsAppService whatsAppService;

    @Transactional
    public void envoyerRappelAbsence(RappelAbsenceRequest req) {
        if (rappelRepo.existsByUtilisateurIdAndTypeAndReferenceId(
                req.utilisateurId(), TypeRappel.absence, req.sessionId())) {
            log.debug("Rappel absence déjà envoyé — utilisateur {}", req.utilisateurId());
            return;
        }

        String msg = String.format(
            "Bonjour %s 👋\n\nVotre présence au cours de *%s* du %s n'a pas été enregistrée.\n" +
            "Si vous étiez présent(e), contactez l'administration.\n\n_Centre Linguistique Bruxelles_",
            req.prenom(), req.cours(), req.date());

        boolean ok = whatsAppService.envoyer(req.utilisateurId().toString(), msg);

        rappelRepo.save(Rappel.builder()
            .utilisateurId(req.utilisateurId())
            .type(TypeRappel.absence)
            .canal(Canal.whatsapp)
            .statut(ok ? Statut.envoye : Statut.echec)
            .referenceId(req.sessionId())
            .contenu(msg)
            .tentatives(1)
            .build());
    }

    @Transactional
    public void envoyerRappelFinInscription(RappelInscriptionRequest req) {
        if (rappelRepo.existsByUtilisateurIdAndTypeAndReferenceId(
                req.utilisateurId(), TypeRappel.fin_inscription, req.inscriptionId())) return;

        String msg = String.format(
            "Bonjour %s 👋\n\nVotre inscription au cours de *%s* arrive à échéance dans *%d jours* (%s).\n" +
            "Contactez-nous pour renouveler et continuer votre progression ! 📚\n\n_Centre Linguistique Bruxelles_",
            req.prenom(), req.cours(), req.joursRestants(), req.dateFin());

        boolean ok = whatsAppService.envoyer(req.utilisateurId().toString(), msg);

        rappelRepo.save(Rappel.builder()
            .utilisateurId(req.utilisateurId())
            .type(TypeRappel.fin_inscription)
            .canal(Canal.whatsapp)
            .statut(ok ? Statut.envoye : Statut.echec)
            .referenceId(req.inscriptionId())
            .contenu(msg)
            .tentatives(1)
            .build());
    }
}
