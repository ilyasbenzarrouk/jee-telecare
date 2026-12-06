package fr.telecare.interventions;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name="service-utilisateurs")
interface Assistants {
    @GetMapping("/api/users/{id}") UserView get(@PathVariable("id") long id);
}
