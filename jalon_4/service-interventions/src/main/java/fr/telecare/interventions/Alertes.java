package fr.telecare.interventions;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name="service-alertes")
interface Alertes {
    @GetMapping("/api/alerts/{id}") AlertView get(@PathVariable("id") long id);
    @GetMapping("/api/protocols/{id}") ProtocolView protocol(@PathVariable("id") long id);
    @PostMapping("/internal/alerts/{id}/sync") void sync(@PathVariable("id") long id);
}
