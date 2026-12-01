package fr.miageconnect.backend.equivalence.adapters.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateSubjectRequest(@NotBlank @Size(max = 150) String title, @NotBlank @Size(max = 10000) String content, @NotNull @Positive Integer ects, @NotNull Long universityId) {
}