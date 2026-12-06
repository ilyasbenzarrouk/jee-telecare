package fr.telecare.interventions;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.time.Instant;
@RestController
class CircuitsController {
    private final Remote remote;
    CircuitsController(Remote remote) { this.remote = remote; }
    @GetMapping("/preuve/circuits") Map<String,Object> states() { return remote.states(); }
}
