package be.centrelinguistique.qr.service;

import be.centrelinguistique.qr.dto.*;
import be.centrelinguistique.qr.exception.QrException;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service @RequiredArgsConstructor @Slf4j
public class QrService {

    private final QrTokenStore store;

    @Value("${qr.hmac-secret}") private String hmacSecret;
    @Value("${qr.duree-minutes}") private int dureeMinutes;

    private final Set<UUID> sessionsActives = ConcurrentHashMap.newKeySet();

    public void activerSession(UUID sessionId)   { sessionsActives.add(sessionId); }
    public void desactiverSession(UUID sessionId){ sessionsActives.remove(sessionId); }

    public QrResponse genererQR(UUID sessionId) {
        long timestamp = Instant.now().toEpochMilli();
        String hmac    = hmac(sessionId + ":" + timestamp);
        String payload = hmac + ":" + sessionId + ":" + timestamp;

        Instant expireAt = Instant.now().plusSeconds(dureeMinutes * 60L);
        store.storeToken(sessionId, hmac, expireAt);

        String qrBase64 = toBase64QR(payload);
        log.info("QR généré session {} expire {}", sessionId, expireAt);
        return new QrResponse(UUID.randomUUID(), qrBase64,
                OffsetDateTime.ofInstant(expireAt, ZoneOffset.UTC), dureeMinutes);
    }

    public ScanResponse validerScan(ScanRequest req) {
        String[] parts = req.tokenPayload().split(":");
        if (parts.length != 3) return fail("Format QR invalide.");

        String hmacRecu = parts[0];
        UUID sessionId; long ts;
        try { sessionId = UUID.fromString(parts[1]); ts = Long.parseLong(parts[2]); }
        catch (Exception e) { return fail("Token corrompu."); }

        // 1. Vérifier HMAC
        if (!hmac(sessionId + ":" + ts).equals(hmacRecu)) {
            log.warn("HMAC invalide — utilisateur {}", req.utilisateurId());
            return fail("Signature QR invalide.");
        }

        // 2. Vérifier expiration
        QrTokenStore.TokenEntry entry = store.getActiveToken(sessionId);
        if (entry == null || !entry.hmac().equals(hmacRecu) || Instant.now().isAfter(entry.expireAt()))
            return fail("QR Code expiré. Attendez le prochain.");

        // 3. Vérifier usage unique
        if (store.isUsed(hmacRecu)) {
            log.warn("Token déjà utilisé — utilisateur {}", req.utilisateurId());
            return fail("Ce QR a déjà été scanné.");
        }

        // 4. Consommer le token
        store.markUsed(hmacRecu, entry.expireAt());
        log.info("Scan valide — utilisateur {} session {}", req.utilisateurId(), sessionId);
        return new ScanResponse(true, "Présence validée.", UUID.randomUUID(), OffsetDateTime.now(ZoneOffset.UTC));
    }

    private ScanResponse fail(String msg) { return new ScanResponse(false, msg, null, null); }

    private String hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            StringBuilder sb = new StringBuilder();
            for (byte b : mac.doFinal(data.getBytes(StandardCharsets.UTF_8)))
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new QrException("Erreur HMAC"); }
    }

    private String toBase64QR(String payload) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 300, 300,
                    Map.of(EncodeHintType.ERROR_CORRECTION, com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.H,
                           EncodeHintType.MARGIN, 2));
            BufferedImage img = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) { throw new QrException("Erreur génération image QR"); }
    }
}
