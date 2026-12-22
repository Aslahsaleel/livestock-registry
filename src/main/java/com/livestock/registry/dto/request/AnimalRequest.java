
package com.livestock.registry.dto.request;

import java.time.LocalDate;

import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AnimalRequest(

    @NotBlank(message = "Tag number is required")
    @Pattern(regexp = "^[0-9]{12}$",
             message = "Tag number must contain exactly 12 digits")
    String tagNumber,

    @NotNull(message = "Species is required")
    Species species,

    @Size(max = 50,
          message = "Breed must not exceed 50 characters")
    String breed,

    @NotNull(message = "Gender is required")
    Gender gender,

    @NotNull(message = "Date of birth is required")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    LocalDate dateOfBirth,

    @NotNull(message = "Farmer ID is required")
    @Positive(message = "Farmer ID must be positive")
    Long farmerId

) {
}
