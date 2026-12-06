package fr.telecare.interventions;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name="service-astreintes")
interface Planning {
    @GetMapping("/api/shifts/available") List<ShiftView> available(@RequestParam("at") String at);
}
