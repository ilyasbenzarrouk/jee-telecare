package fr.telecare.beneficiaires;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record ContactInput(
    @NotNull @Positive Long beneficiaryId,
    @NotBlank @Size(max=200) String nom,
    @NotBlank @Size(max=200) String lien,
    @NotBlank @Size(max=200) String telephone,
    @NotBlank @Email @Size(max=200) String email,
    @NotNull Boolean confiance
) {}
