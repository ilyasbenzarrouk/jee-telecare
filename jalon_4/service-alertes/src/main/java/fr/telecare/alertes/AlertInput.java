package fr.telecare.alertes;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record AlertInput(
    @NotNull @Positive Long beneficiaryId,
    @NotNull @Positive Long protocolId,
    @NotBlank @Size(max=200) String type,
    @NotNull @Min(1) @Max(5) Integer gravite,
    @NotNull Instant dateDeclenchement
) {}
