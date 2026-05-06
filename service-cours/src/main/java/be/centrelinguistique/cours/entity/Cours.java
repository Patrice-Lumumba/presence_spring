package be.centrelinguistique.cours.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="cours") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Cours {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="fm_id") private String fmId;
    @Column(nullable=false) private String langue;
    @Column(nullable=false) private String niveau;
    private String salle;
    @Column(name="heure_debut",nullable=false) private LocalTime heureDebut;
    @Column(name="heure_fin",nullable=false) private LocalTime heureFin;
    @Column(name="jours_semaine",nullable=false) private String joursSemaine;
    @Column(name="enseignant_id") private UUID enseignantId;
    private boolean actif = true;
    @Column(name="created_at",updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
}
