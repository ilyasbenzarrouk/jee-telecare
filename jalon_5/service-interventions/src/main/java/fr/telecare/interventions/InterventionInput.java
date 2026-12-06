package fr.telecare.interventions;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record InterventionInput(
    @NotNull @Positive Long alertId,
    @NotNull @Positive Long assistantId
) {}
