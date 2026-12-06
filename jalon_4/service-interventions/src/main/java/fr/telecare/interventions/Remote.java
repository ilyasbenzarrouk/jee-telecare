package fr.telecare.interventions;

import java.util.function.Supplier;
import feign.FeignException;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
class Remote {
    <T> T read(String target, Supplier<T> call) {
        try {
            return call.get();
        } catch (FeignException e) {
            if (e.status() == 404) throw Errors.invalid("Référence inconnue dans " + target);
            if (e.status() == 409) throw Errors.conflict("Conflit dans " + target);
            if (e.status() >= 400 && e.status() < 500) throw Errors.invalid("Vérification refusée par " + target);
            throw Errors.unavailable(target + " indisponible");
        }
    }
}
