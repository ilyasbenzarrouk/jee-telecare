package fr.telecare.alertes;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.Instant;
@RestController
class AlertController {
    final AlertService service;
    AlertController(AlertService service) { this.service = service; }

    @GetMapping("/api/alerts") List<Alert> list() { return service.list(); }
    @GetMapping("/api/alerts/{id}") Alert get(@PathVariable long id) { return service.get(id); }
    @GetMapping("/api/alerts/{id}/detail") AlertService.Consultation detail(@PathVariable long id) { return service.detail(id); }

    @PostMapping("/api/alerts") @ResponseStatus(HttpStatus.CREATED)
    synchronized Alert create(@RequestHeader("Idempotency-Key") String key, @RequestBody @Valid AlertInput input) {
        return service.create(key, input);
    }
    @PutMapping("/api/alerts/{id}") synchronized Alert update(@PathVariable long id, @RequestBody @Valid AlertInput input) {
        return service.update(id, input);
    }
    @DeleteMapping("/api/alerts/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    synchronized void delete(@PathVariable long id) { service.delete(id); }

    @PostMapping("/api/alerts/{id}/resolve")
    synchronized Alert resolve(@PathVariable long id) { return service.synchronize(id, true); }

    @PostMapping("/internal/alerts/{id}/sync")
    synchronized void sync(@PathVariable long id) { service.synchronize(id, false); }
}
