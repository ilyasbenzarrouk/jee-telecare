package fr.telecare.utilisateurs;

import jakarta.validation.constraints.*;
import java.time.Instant;

public record UserInput(
    @NotBlank @Size(max=200) String nom,
    @NotBlank @Email @Size(max=200) String email,
    @NotNull @Pattern(regexp="ASSISTANT|COORDINATEUR") String role,
    @NotNull Boolean actif
) {}
