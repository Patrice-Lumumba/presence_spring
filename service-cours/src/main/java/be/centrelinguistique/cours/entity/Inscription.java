package be.centrelinguistique.cours.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.util.UUID;

@Entity @Table(name="inscriptions") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Inscription {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="fm_id") private String fmId;
    @Column(name="utilisateur_id",nullable=false) private UUID utilisateurId;
    @Column(name="cours_id",nullable=false) private UUID coursId;
    @Column(name="date_debut",nullable=false) private LocalDate dateDebut;
    @Column(name="date_fin",nullable=false) private LocalDate dateFin;
    @Enumerated(EnumType.STRING) private Statut statut = Statut.actif;
    @Column(name="created_at",updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
    public enum Statut { actif, suspendu, termine, annule }
}
