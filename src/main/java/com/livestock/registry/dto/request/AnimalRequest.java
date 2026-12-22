package com.livestock.registry.dto.request;

import java.time.LocalDate;

import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AnimalRequest(

    @Schema(description = "Unique 12-digit animal tag",
            example = "100000000005")
    @NotBlank(message = "Tag number is required")
    @Pattern(regexp = "^[0-9]{12}$",
             message = "Tag number must contain exactly 12 digits")
    String tagNumber,

    @Schema(description = "Animal species",
            example = "COW")
    @NotNull(message = "Species is required")
    Species species,

    @Schema(description = "Breed of the animal",
            example = "Gir")
    @Size(max = 50,
          message = "Breed must not exceed 50 characters")
    String breed,

    @Schema(description = "Gender of the animal",
            example = "FEMALE")
    @NotNull(message = "Gender is required")
    Gender gender,

    @Schema(description = "Date of birth in YYYY-MM-DD format",
            example = "2023-05-10")
    @NotNull(message = "Date of birth is required")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    LocalDate dateOfBirth,

    @Schema(description = "ID of the registered farmer",
            example = "1")
    @NotNull(message = "Farmer ID is required")
    @Positive(message = "Farmer ID must be positive")
    Long farmerId

) {
}