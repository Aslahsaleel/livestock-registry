package com.livestock.registry.dto.request;

import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record VaccinationRequest(

    @Schema(description = "Name of the vaccine",
            example = "FMD")
    @NotBlank(message = "Vaccine name is required")
    @Size(max = 100,
          message = "Vaccine name must not exceed 100 characters")
    String vaccineName,

    @Schema(description = "Date of vaccination",
            example = "2026-12-01")
    @NotNull(message = "Vaccination date is required")
    @PastOrPresent(message = "Vaccination date cannot be in the future")
    LocalDate vaccinationDate,

    @Schema(description = "Optional next vaccination due date",
            example = "2027-06-01")
    LocalDate nextDueDate,

    @Schema(description = "Person who administered the vaccine",
            example = "Dr. Sharma")
    @NotBlank(message = "Administered by is required")
    String administeredBy

) {
}