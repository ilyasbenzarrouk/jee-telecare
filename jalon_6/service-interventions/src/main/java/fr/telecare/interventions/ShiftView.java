package fr.telecare.interventions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
record ShiftView(Long id, Long assistantId, Instant debut, Instant fin) {}
