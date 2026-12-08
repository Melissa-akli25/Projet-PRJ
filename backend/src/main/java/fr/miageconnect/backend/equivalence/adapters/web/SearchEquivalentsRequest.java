package fr.miageconnect.backend.equivalence.adapters.web;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SearchEquivalentsRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 10000) String content,
        @NotNull @Positive Long sourceUniversityId,
        @DecimalMin("0.0") @DecimalMax("1.0") Double minScore,
        @Min(1) @Max(100) Integer limit) {
}
