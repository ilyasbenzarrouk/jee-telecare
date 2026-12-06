package fr.telecare.alertes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/protocols")
class ProtocolController {
    private final ProtocolService service;
    ProtocolController(ProtocolService service) { this.service = service; }

    @GetMapping List<Protocol> list() { return service.list(); }
    @GetMapping("/{id}") Protocol get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Protocol create(@Valid @RequestBody ProtocolInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Protocol update(@PathVariable long id, @Valid @RequestBody ProtocolInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}
