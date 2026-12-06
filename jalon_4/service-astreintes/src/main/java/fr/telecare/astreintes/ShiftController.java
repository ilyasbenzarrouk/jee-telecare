package fr.telecare.astreintes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/shifts")
class ShiftController {
    private final ShiftService service;
    ShiftController(ShiftService service) { this.service = service; }

    @GetMapping List<Shift> list() { return service.list(); }
    @GetMapping("/{id}") Shift get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Shift create(@Valid @RequestBody ShiftInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Shift update(@PathVariable long id, @Valid @RequestBody ShiftInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
    @GetMapping("/available") List<Shift> available(@RequestParam Instant at) { return service.available(at); }
}
