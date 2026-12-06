package fr.telecare.astreintes;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record ShiftInput(
    @NotNull @Positive Long assistantId,
    @NotNull Instant debut,
    @NotNull Instant fin
) {}
