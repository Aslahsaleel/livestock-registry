
package com.livestock.registry.mapper;

import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.response.AnimalResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;

public final class AnimalMapper {

    private AnimalMapper() {
    }

    public static Animal toEntity(
            AnimalRequest request, Farmer farmer) {

        Animal animal = new Animal();

        animal.setTagNumber(request.tagNumber());
        animal.setSpecies(request.species());
        animal.setBreed(request.breed());
        animal.setGender(request.gender());
        animal.setDateOfBirth(request.dateOfBirth());
        animal.setFarmer(farmer);

        return animal;
    }

    public static AnimalResponse toResponse(Animal animal) {

        return new AnimalResponse(
            animal.getId(),
            animal.getTagNumber(),
            animal.getSpecies(),
            animal.getBreed(),
            animal.getGender(),
            animal.getDateOfBirth(),
            animal.getStatus(),
            animal.getFarmer().getId(),
            animal.getCreatedAt()
        );
    }
}
