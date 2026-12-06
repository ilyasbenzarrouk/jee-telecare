package fr.telecare.gateway;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/** Quota partagé du point de recherche des astreintes : 4 GET par fenêtre de 2 s. */
@Component
class QuotaFilter implements GlobalFilter {
    private record Window(long since, int calls) {}
    private final AtomicReference<Window> window = new AtomicReference<>(new Window(0, 0));

    public Mono<Void> filter(org.springframework.web.server.ServerWebExchange exchange, GatewayFilterChain chain) {
        if (!exchange.getRequest().getURI().getPath().equals("/api/shifts/available")) {
            return chain.filter(exchange);
        }
        long now = System.nanoTime();
        Window current = window.updateAndGet(old -> now - old.since() >= Duration.ofSeconds(2).toNanos()
            ? new Window(now, 1) : new Window(old.since(), Math.min(old.calls() + 1, 5)));
        if (current.calls() <= 4) return chain.filter(exchange);
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().set("Retry-After", "2");
        return exchange.getResponse().setComplete();
    }
}
