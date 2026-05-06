package be.centrelinguistique.presences.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity @Table(name="qr_tokens") @Data @NoArgsConstructor @AllArgsConstructor @Builder
public class QrToken {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name="session_id", nullable=false) private UUID sessionId;
    @Column(name="token_hmac", nullable=false, unique=true) private String tokenHmac;
    @Column(name="expire_a", nullable=false) private OffsetDateTime expireA;
    private boolean utilise = false;
    @Column(name="utilise_a") private OffsetDateTime utiliseA;
    @Column(name="utilise_par") private UUID utilisePar;
    @Column(name="created_at", updatable=false) private OffsetDateTime createdAt = OffsetDateTime.now();
}
