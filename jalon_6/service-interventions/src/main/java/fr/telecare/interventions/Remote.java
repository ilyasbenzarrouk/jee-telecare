package fr.telecare.interventions;

import java.util.function.Supplier;
import feign.FeignException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import io.github.resilience4j.retry.*;
import io.github.resilience4j.circuitbreaker.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.ConcurrentHashMap;

@Component
class Remote {
    private final Retry retry = Retry.of("lectures", RetryConfig.custom()
        .maxAttempts(2).waitDuration(Duration.ofMillis(120))
        .retryOnException(this::temporary).build());
    private final CircuitBreakerRegistry circuits = CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
        .slidingWindowSize(3).minimumNumberOfCalls(3).failureRateThreshold(60)
        .waitDurationInOpenState(Duration.ofSeconds(6)).permittedNumberOfCallsInHalfOpenState(1)
        .ignoreException(e -> e instanceof FeignException f && f.status() >= 400 && f.status() < 500)
        .build());
    private final Map<String, LongAdder> attempts = new ConcurrentHashMap<>();
    private boolean temporary(Throwable e) {
        return e instanceof FeignException f && (f.status() < 0 || f.status() >= 500);
    }
    Map<String, Object> states() {
        Map<String, Object> result = new TreeMap<>();
        circuits.getAllCircuitBreakers().forEach(c -> result.put(c.getName(), Map.of(
            "state", c.getState(), "attempts", attempts.getOrDefault(c.getName(), new LongAdder()).sum())));
        return result;
    }
    <T> T read(String target, Supplier<T> call) {
        try {
            return circuits.circuitBreaker(target).executeSupplier(() -> retry.executeSupplier(() -> {
                attempts.computeIfAbsent(target, key -> new LongAdder()).increment();
                return call.get();
            }));
        } catch (FeignException e) {
            if (e.status() == 404) throw Errors.invalid("Référence inconnue dans " + target);
            if (e.status() == 409) throw Errors.conflict("Conflit dans " + target);
            if (e.status() >= 400 && e.status() < 500) throw Errors.invalid("Vérification refusée par " + target);
            throw Errors.unavailable(target + " indisponible");
        } catch (CallNotPermittedException open) {
            throw Errors.unavailable("Circuit ouvert : " + target);
        }
    }
}
