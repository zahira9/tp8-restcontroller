package ma.uca.mlia.rest;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record Etudiant(
        Long id,
        @NotBlank String nom,
        @Email String email,
        @Min(17) int age) {
}
