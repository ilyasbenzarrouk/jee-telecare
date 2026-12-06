package fr.telecare.beneficiaires;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/contacts")
class ContactController {
    private final ContactService service;
    ContactController(ContactService service) { this.service = service; }

    @GetMapping List<Contact> list() { return service.list(); }
    @GetMapping("/{id}") Contact get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Contact create(@Valid @RequestBody ContactInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Contact update(@PathVariable long id, @Valid @RequestBody ContactInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
    @GetMapping(params="beneficiaryId") List<Contact> contacts(@RequestParam long beneficiaryId) { return service.forBeneficiary(beneficiaryId); }
}
