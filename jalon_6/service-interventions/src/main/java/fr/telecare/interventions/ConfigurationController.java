package fr.telecare.interventions;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
class ConfigurationController {
    @GetMapping("/preuve/config")
    Map<String,String> configuration(@Value("${telecare.site}") String site,
                                     @Value("${telecare.mission}") String mission) {
        return Map.of("site", site, "mission", mission);
    }
}
