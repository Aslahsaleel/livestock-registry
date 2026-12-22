
package com.livestock.registry.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;

public record AnimalResponse(

    Long id,
    String tagNumber,
    Species species,
    String breed,
    Gender gender,
    LocalDate dateOfBirth,
    AnimalStatus status,
    Long farmerId,
    LocalDateTime createdAt

) {
}
