package be.centrelinguistique.notifications.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="rappels") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Rappel {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="utilisateur_id",nullable=false) private UUID utilisateurId;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private TypeRappel type;
    @Enumerated(EnumType.STRING) private Canal canal;
    @Enumerated(EnumType.STRING) private Statut statut;
    @Column(name="reference_id") private UUID referenceId;
    private String contenu;
    @Column(name="envoye_a") private OffsetDateTime envoyeA;
    private int tentatives = 0;
    @Column(name="created_at",updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();

    public enum TypeRappel { absence, fin_inscription, renouvellement }
    public enum Canal { whatsapp, sms, les_deux }
    public enum Statut { en_attente, envoye, echec, ignore }
}
