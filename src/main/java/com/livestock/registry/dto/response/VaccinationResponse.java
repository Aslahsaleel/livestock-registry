
package com.livestock.registry.dto.response;

import java.time.LocalDate;

public record VaccinationResponse(

    Long id,
    Long animalId,
    String vaccineName,
    LocalDate vaccinationDate,
    LocalDate nextDueDate,
    String administeredBy

) {
}
