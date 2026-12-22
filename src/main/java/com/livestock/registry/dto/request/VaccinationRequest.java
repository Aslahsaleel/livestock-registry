
package com.livestock.registry.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record VaccinationRequest(

    @NotBlank(message = "Vaccine name is required")
    @Size(max = 100,
          message = "Vaccine name must not exceed 100 characters")
    String vaccineName,

    @NotNull(message = "Vaccination date is required")
    @PastOrPresent(message = "Vaccination date cannot be in the future")
    LocalDate vaccinationDate,

    LocalDate nextDueDate,

    @NotBlank(message = "Administered by is required")
    String administeredBy

) {
}
