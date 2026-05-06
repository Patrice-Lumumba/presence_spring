package be.centrelinguistique.utilisateurs.service;

import be.centrelinguistique.utilisateurs.dto.*;
import be.centrelinguistique.utilisateurs.entity.Utilisateur;
import be.centrelinguistique.utilisateurs.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class UtilisateurService {
    private final UtilisateurRepository repo;

    @Transactional
    public UtilisateurDto creer(CreateUtilisateurRequest req) {
        if (repo.existsByEmail(req.email()))
            throw new RuntimeException("Email déjà utilisé.");
        return toDto(repo.save(Utilisateur.builder()
            .authId(req.authId()).nom(req.nom()).prenom(req.prenom())
            .email(req.email()).telephone(req.telephone()).whatsapp(req.whatsapp())
            .role(Utilisateur.Role.valueOf(req.role())).build()));
    }

    @Transactional(readOnly=true)
    public UtilisateurDto findById(UUID id) {
        return repo.findById(id).map(this::toDto)
            .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));
    }

    @Transactional(readOnly=true)
    public Page<UtilisateurDto> findAll(int page, int size) {
        return repo.findAll(PageRequest.of(page, size, Sort.by("nom"))).map(this::toDto);
    }

    @Transactional
    public UtilisateurDto modifier(UUID id, UpdateUtilisateurRequest req) {
        Utilisateur u = repo.findById(id).orElseThrow(() -> new RuntimeException("Introuvable."));
        if (req.nom()      != null) u.setNom(req.nom());
        if (req.prenom()   != null) u.setPrenom(req.prenom());
        if (req.telephone()!= null) u.setTelephone(req.telephone());
        if (req.whatsapp() != null) u.setWhatsapp(req.whatsapp());
        if (req.actif()    != null) u.setActif(req.actif());
        return toDto(repo.save(u));
    }

    private UtilisateurDto toDto(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
            u.getTelephone(), u.getWhatsapp(), u.getRole().name(), u.isActif());
    }
}
