package fr.telecare.beneficiaires;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record BeneficiaryInput(
    @NotBlank @Size(max=200) String nom,
    @NotNull @Min(0) @Max(125) Integer age,
    @NotBlank @Size(max=200) String adresse,
    @NotBlank @Size(max=200) String pathologie,
    @NotBlank @Size(max=200) String telephone
) {}
