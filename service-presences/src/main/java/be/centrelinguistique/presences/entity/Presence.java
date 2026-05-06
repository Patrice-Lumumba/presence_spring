package be.centrelinguistique.presences.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name = "presences") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Presence {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="utilisateur_id", nullable=false) private UUID utilisateurId;
    @Column(name="session_id", nullable=false) private UUID sessionId;
    @Column(name="pointe_a") private OffsetDateTime pointeA;
    @Enumerated(EnumType.STRING) private Methode methode;
    @Column(name="valide_par") private UUID validePar;
    private String note;
    @Column(name="created_at", updatable=false) private OffsetDateTime createdAt;
    @PrePersist public void prePersist() { createdAt = OffsetDateTime.now(); if(pointeA==null) pointeA=createdAt; }
    public enum Methode { qr_scan, manuel_admin, rattrapage }
}
