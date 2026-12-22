
package com.livestock.registry.mapper;

import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.VaccinationResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Vaccination;

public final class VaccinationMapper {

    private VaccinationMapper() {
    }

    public static Vaccination toEntity(
            VaccinationRequest request, Animal animal) {

        Vaccination vaccination = new Vaccination();

        vaccination.setAnimal(animal);
        vaccination.setVaccineName(request.vaccineName());
        vaccination.setVaccinationDate(request.vaccinationDate());
        vaccination.setNextDueDate(request.nextDueDate());
        vaccination.setAdministeredBy(request.administeredBy());

        return vaccination;
    }

    public static VaccinationResponse toResponse(
            Vaccination vaccination) {

        return new VaccinationResponse(
            vaccination.getId(),
            vaccination.getAnimal().getId(),
            vaccination.getVaccineName(),
            vaccination.getVaccinationDate(),
            vaccination.getNextDueDate(),
            vaccination.getAdministeredBy()
        );
    }
}
