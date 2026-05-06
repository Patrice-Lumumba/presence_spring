package be.centrelinguistique.notifications.repository;
import be.centrelinguistique.notifications.entity.Rappel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface RappelRepository extends JpaRepository<Rappel, UUID> {
    List<Rappel> findByStatutAndTentativesLessThan(Rappel.Statut statut, int maxTentatives);
    List<Rappel> findByUtilisateurId(UUID utilisateurId);
    boolean existsByUtilisateurIdAndTypeAndReferenceId(UUID uid, Rappel.TypeRappel type, UUID refId);
}
