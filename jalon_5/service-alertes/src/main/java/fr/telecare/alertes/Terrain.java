package fr.telecare.alertes;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name="service-interventions")
interface Terrain {
    @GetMapping("/api/interventions") List<InterventionView> forAlert(@RequestParam("alertId") long id);
}
