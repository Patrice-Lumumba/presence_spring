package be.centrelinguistique.cours.repository;
import be.centrelinguistique.cours.entity.SessionCours;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;
public interface SessionCoursRepository extends JpaRepository<SessionCours, UUID> {
    List<SessionCours> findByCoursId(UUID coursId);
    Optional<SessionCours> findByCoursIdAndDateSession(UUID coursId, LocalDate date);
}
