package be.centrelinguistique.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;

@Component @Slf4j
public class AuthFilter extends AbstractGatewayFilterFactory<AuthFilter.Config> {

    private final WebClient webClient;

    private static final List<String> PUBLIC_PATHS = List.of(
        "/api/auth/login", "/api/auth/register", "/api/auth/refresh", "/health");

    public AuthFilter(@Value("${auth-service.url}") String authUrl) {
        super(Config.class);
        this.webClient = WebClient.builder().baseUrl(authUrl).build();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String path = exchange.getRequest().getPath().value();
            if (PUBLIC_PATHS.stream().anyMatch(path::startsWith))
                return chain.filter(exchange);

            String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (header == null || !header.startsWith("Bearer "))
                return unauthorized(exchange);

            String token = header.substring(7);
            return webClient.post()
                .uri("/api/auth/validate")
                .bodyValue(Map.of("token", token))
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(resp -> {
                    if (!Boolean.TRUE.equals(resp.get("valid"))) return unauthorized(exchange);
                    ServerWebExchange mutated = exchange.mutate()
                        .request(r -> r.headers(h -> {
                            h.set("X-User-Id",   String.valueOf(resp.get("userId")));
                            h.set("X-User-Role", String.valueOf(resp.get("role")));
                        })).build();
                    return chain.filter(mutated);
                })
                .onErrorResume(e -> { log.error("Auth error: {}", e.getMessage()); return unauthorized(exchange); });
        };
    }

    private Mono<Void> unauthorized(ServerWebExchange ex) {
        ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return ex.getResponse().setComplete();
    }
    public static class Config {}
}
