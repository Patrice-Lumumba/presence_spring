package be.centrelinguistique.utilisateurs.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="utilisateurs") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Utilisateur {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="fm_id") private String fmId;
    @Column(name="auth_id",nullable=false,unique=true) private UUID authId;
    @Column(nullable=false) private String nom;
    @Column(nullable=false) private String prenom;
    @Column(nullable=false,unique=true) private String email;
    private String telephone;
    private String whatsapp;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    private boolean actif = true;
    @Column(name="created_at",updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(name="updated_at") private OffsetDateTime updatedAt = OffsetDateTime.now();
    @PreUpdate public void preUpdate() { updatedAt = OffsetDateTime.now(); }

    public enum Role { etudiant, enseignant, benevole, admin, superadmin }
}
