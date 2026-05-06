package be.centrelinguistique.cours.repository;
import be.centrelinguistique.cours.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CoursRepository extends JpaRepository<Cours, UUID> {
    Optional<Cours> findByFmId(String fmId);
    List<Cours> findByActif(boolean actif);
}
