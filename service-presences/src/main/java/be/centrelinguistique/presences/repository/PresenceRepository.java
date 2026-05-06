package be.centrelinguistique.presences.repository;
import be.centrelinguistique.presences.entity.Presence;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.*;

public interface PresenceRepository extends JpaRepository<Presence, UUID> {
    boolean existsByUtilisateurIdAndSessionId(UUID utilisateurId, UUID sessionId);
    List<Presence> findByUtilisateurIdOrderByPointeADesc(UUID utilisateurId);
    List<Presence> findBySessionId(UUID sessionId);

    @Query("SELECT p FROM Presence p WHERE p.utilisateurId = :uid " +
           "AND CAST(p.pointeA AS LocalDate) BETWEEN :debut AND :fin ORDER BY p.pointeA DESC")
    List<Presence> findByUtilisateurAndPeriode(@Param("uid") UUID uid,
            @Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
