package fr.telecare.alertes;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name="service-beneficiaires")
interface Dossiers {
    @GetMapping("/api/beneficiaries/{id}") BeneficiaryView get(@PathVariable("id") long id);
    @GetMapping("/api/contacts") List<ContactView> contacts(@RequestParam("beneficiaryId") long id);
}
