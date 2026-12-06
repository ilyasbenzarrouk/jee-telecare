package fr.telecare.alertes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/alerts")
class AlertController {
    private final AlertService service;
    AlertController(AlertService service) { this.service = service; }

    @GetMapping List<Alert> list() { return service.list(); }
    @GetMapping("/{id}") Alert get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Alert create(@Valid @RequestBody AlertInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Alert update(@PathVariable long id, @Valid @RequestBody AlertInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}
