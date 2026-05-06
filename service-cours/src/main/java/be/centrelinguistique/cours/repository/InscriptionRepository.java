package be.centrelinguistique.cours.repository;
import be.centrelinguistique.cours.entity.Inscription;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.*;
public interface InscriptionRepository extends JpaRepository<Inscription, UUID> {
    List<Inscription> findByUtilisateurId(UUID uid);
    List<Inscription> findByCoursId(UUID cid);
    @Query("SELECT i FROM Inscription i WHERE i.dateFin BETWEEN :from AND :to AND i.statut='actif'")
    List<Inscription> findExpirantEntre(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
