package be.centrelinguistique.cours.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.UUID;

@Entity @Table(name="sessions_cours") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SessionCours {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="cours_id",nullable=false) private UUID coursId;
    @Column(name="date_session",nullable=false) private LocalDate dateSession;
    @Enumerated(EnumType.STRING) private Statut statut = Statut.planifie;
    @Column(name="created_at",updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
    public enum Statut { planifie, en_cours, termine, annule }
}
