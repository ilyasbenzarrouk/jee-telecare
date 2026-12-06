package fr.telecare.alertes;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record ProtocolInput(
    @NotBlank @Size(max=200) String type,
    @NotBlank @Size(max=200) String etapes,
    @NotNull @Min(1) @Max(5) Integer niveauPriorite
) {}
