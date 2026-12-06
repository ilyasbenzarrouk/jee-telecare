package fr.telecare.interventions;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/interventions")
class InterventionController {
    private final InterventionService service;
    InterventionController(InterventionService service) { this.service = service; }

    @GetMapping List<Intervention> list() { return service.list(); }
    @GetMapping("/{id}") Intervention get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Intervention create(@Valid @RequestBody InterventionInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Intervention update(@PathVariable long id, @Valid @RequestBody InterventionInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}
