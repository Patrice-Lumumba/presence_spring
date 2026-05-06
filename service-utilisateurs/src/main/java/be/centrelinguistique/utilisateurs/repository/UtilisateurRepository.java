package be.centrelinguistique.utilisateurs.repository;
import be.centrelinguistique.utilisateurs.entity.Utilisateur;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> findByFmId(String fmId);
    Optional<Utilisateur> findByAuthId(UUID authId);
    Page<Utilisateur> findByRole(Utilisateur.Role role, Pageable pageable);
    boolean existsByEmail(String email);
}
