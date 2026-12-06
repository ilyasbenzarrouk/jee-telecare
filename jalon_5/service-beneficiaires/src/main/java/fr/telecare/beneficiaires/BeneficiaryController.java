package fr.telecare.beneficiaires;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/beneficiaries")
class BeneficiaryController {
    private final BeneficiaryService service;
    BeneficiaryController(BeneficiaryService service) { this.service = service; }

    @GetMapping List<Beneficiary> list() { return service.list(); }
    @GetMapping("/{id}") Beneficiary get(@PathVariable long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    synchronized Beneficiary create(@Valid @RequestBody BeneficiaryInput input) { return service.save(null, input); }
    @PutMapping("/{id}")
    synchronized Beneficiary update(@PathVariable long id, @Valid @RequestBody BeneficiaryInput input) { return service.save(id, input); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) { service.delete(id); }
}
