package fr.telecare.interventions;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.Instant;
@RestController
@RequestMapping("/api/interventions")
class InterventionController {
    final InterventionService service;
    final AlertSynchronization sync;
    InterventionController(InterventionService service, AlertSynchronization sync) {
        this.service = service;
        this.sync = sync;
    }
    record Arrival(@NotNull Instant heureArrivee) {}
    record Closure(@NotBlank @Size(max=250) String compteRendu) {}
    @GetMapping List<Intervention> list() { return service.list(); }
    @GetMapping(params="alertId") List<Intervention> forAlert(@RequestParam long alertId) { return service.forAlert(alertId); }
    @GetMapping("/{id}") Intervention get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Intervention create(@RequestHeader("Idempotency-Key") String key, @RequestBody @Valid InterventionInput input) {
        return sync.deliver(service.create(key, input, false));
    }
    @PostMapping("/drafts") @ResponseStatus(HttpStatus.CREATED)
    synchronized Intervention draft(@RequestHeader("Idempotency-Key") String key, @RequestBody @Valid InterventionInput input) {
        return service.create(key, input, true);
    }
    @PutMapping("/{id}") synchronized Intervention update(@PathVariable long id, @RequestBody @Valid InterventionInput input) {
        return service.update(id, input);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    synchronized void delete(@PathVariable long id) { service.delete(id); }
    @PostMapping("/{id}/assign") synchronized Intervention assign(@PathVariable long id) { return sync.deliver(service.assign(id)); }
    @PostMapping("/{id}/arrive") synchronized Intervention arrive(@PathVariable long id, @Valid @RequestBody Arrival input) {
        return service.arrive(id, input.heureArrivee());
    }
    @PostMapping("/{id}/close") synchronized Intervention close(@PathVariable long id, @Valid @RequestBody Closure input) {
        return sync.deliver(service.close(id, input.compteRendu()));
    }
}
