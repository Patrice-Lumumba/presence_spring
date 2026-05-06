package be.centrelinguistique.auth.repository;

import be.centrelinguistique.auth.entity.UtilisateurAuth;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface UtilisateurAuthRepository extends JpaRepository<UtilisateurAuth, UUID> {
    Optional<UtilisateurAuth> findByEmail(String email);
    boolean existsByEmail(String email);
}
