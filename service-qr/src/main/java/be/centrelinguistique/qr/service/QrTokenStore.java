package be.centrelinguistique.qr.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class QrTokenStore {
    private final Map<UUID, TokenEntry> activeTokens = new ConcurrentHashMap<>();
    private final Map<String, Instant> usedTokens    = new ConcurrentHashMap<>();

    public void storeToken(UUID sessionId, String hmac, Instant expireAt) {
        activeTokens.put(sessionId, new TokenEntry(hmac, expireAt));
    }
    public TokenEntry getActiveToken(UUID sessionId) { return activeTokens.get(sessionId); }
    public boolean isUsed(String hmac) { return usedTokens.containsKey(hmac); }
    public void markUsed(String hmac, Instant expireAt) {
        usedTokens.put(hmac, expireAt);
        activeTokens.values().removeIf(e -> e.hmac().equals(hmac));
    }

    @Scheduled(fixedDelay = 60_000)
    public void purgeExpired() {
        Instant now = Instant.now();
        activeTokens.entrySet().removeIf(e -> e.getValue().expireAt().isBefore(now));
        usedTokens.entrySet().removeIf(e -> e.getValue().isBefore(now));
    }

    public record TokenEntry(String hmac, Instant expireAt) {}
}
