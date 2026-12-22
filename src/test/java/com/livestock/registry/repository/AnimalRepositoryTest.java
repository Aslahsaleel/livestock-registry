
package com.livestock.registry.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;

@DataJpaTest
class AnimalRepositoryTest {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private TestEntityManager entityManager;

    // TEST 1: Save and retrieve animal

    @Test
    void shouldSaveAndRetrieveAnimal() {

        Farmer farmer = saveFarmer("9000000001");

        Animal animal = new Animal();

        animal.setTagNumber("200000000001");
        animal.setSpecies(Species.COW);
        animal.setBreed("Gir");
        animal.setGender(Gender.FEMALE);
        animal.setDateOfBirth(LocalDate.now().minusYears(2));
        animal.setFarmer(farmer);

        Animal savedAnimal =
                animalRepository.saveAndFlush(animal);

        Long animalId = savedAnimal.getId();
        Long farmerId = farmer.getId();

        entityManager.clear();

        Animal retrievedAnimal = animalRepository
                .findById(animalId)
                .orElseThrow();

        assertThat(retrievedAnimal.getId())
                .isNotNull();

        assertThat(retrievedAnimal.getTagNumber())
                .isEqualTo("200000000001");

        assertThat(retrievedAnimal.getSpecies())
                .isEqualTo(Species.COW);

        assertThat(retrievedAnimal.getBreed())
                .isEqualTo("Gir");

        assertThat(retrievedAnimal.getGender())
                .isEqualTo(Gender.FEMALE);

        assertThat(retrievedAnimal.getStatus())
                .isEqualTo(AnimalStatus.ALIVE);

        assertThat(retrievedAnimal.getFarmer().getId())
                .isEqualTo(farmerId);

        assertThat(retrievedAnimal.getCreatedAt())
                .isNotNull();
    }

    // TEST 2: Detect existing tag number

    @Test
    void shouldReturnTrueForExistingTagNumber() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        assertThat(animalRepository
                .existsByTagNumber("200000000001"))
                .isTrue();
    }

    // TEST 3: Detect nonexistent tag number

    @Test
    void shouldReturnFalseForNonexistentTagNumber() {

        assertThat(animalRepository
                .existsByTagNumber("200000000099"))
                .isFalse();
    }

    // TEST 4: Detect ALIVE animals belonging to farmer

    @Test
    void shouldDetectAliveAnimalsForFarmer() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        boolean exists = animalRepository
                .existsByFarmerIdAndStatus(
                        farmer.getId(),
                        AnimalStatus.ALIVE);

        assertThat(exists).isTrue();
    }

    // TEST 5: Exclude DECEASED animals from ALIVE check

    @Test
    void shouldNotDetectDeceasedAnimalAsAlive() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.DECEASED,
                farmer);

        assertThat(animalRepository
                .existsByFarmerIdAndStatus(
                        farmer.getId(),
                        AnimalStatus.ALIVE))
                .isFalse();

        assertThat(animalRepository
                .existsByFarmerIdAndStatus(
                        farmer.getId(),
                        AnimalStatus.DECEASED))
                .isTrue();
    }

    // TEST 6: Verify farmer ownership filtering

    @Test
    void shouldNotDetectAnimalsBelongingToAnotherFarmer() {

        Farmer firstFarmer =
                saveFarmer("9000000001");

        Farmer secondFarmer =
                saveFarmer("9000000002");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                secondFarmer);

        assertThat(animalRepository
                .existsByFarmerIdAndStatus(
                        firstFarmer.getId(),
                        AnimalStatus.ALIVE))
                .isFalse();

        assertThat(animalRepository
                .existsByFarmerIdAndStatus(
                        secondFarmer.getId(),
                        AnimalStatus.ALIVE))
                .isTrue();
    }

    // TEST 7: Filter animals by species

    @Test
    void shouldFilterAnimalsBySpecies() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        saveAnimal(
                "200000000002",
                Species.GOAT,
                AnimalStatus.ALIVE,
                farmer);

        saveAnimal(
                "200000000003",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        Specification<Animal> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(
                                root.get("species"),
                                Species.COW);

        List<Animal> animals =
                animalRepository.findAll(specification);

        assertThat(animals)
                .hasSize(2)
                .extracting(Animal::getTagNumber)
                .containsExactlyInAnyOrder(
                        "200000000001",
                        "200000000003");
    }

    // TEST 8: Combine farmer, species and status filters

    @Test
    void shouldFilterAnimalsByFarmerSpeciesAndStatus() {

        Farmer firstFarmer =
                saveFarmer("9000000001");

        Farmer secondFarmer =
                saveFarmer("9000000002");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                firstFarmer);

        saveAnimal(
                "200000000002",
                Species.COW,
                AnimalStatus.DECEASED,
                firstFarmer);

        saveAnimal(
                "200000000003",
                Species.GOAT,
                AnimalStatus.ALIVE,
                firstFarmer);

        saveAnimal(
                "200000000004",
                Species.COW,
                AnimalStatus.ALIVE,
                secondFarmer);

        Specification<Animal> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.and(

                                criteriaBuilder.equal(
                                        root.get("farmer").get("id"),
                                        firstFarmer.getId()),

                                criteriaBuilder.equal(
                                        root.get("species"),
                                        Species.COW),

                                criteriaBuilder.equal(
                                        root.get("status"),
                                        AnimalStatus.ALIVE)
                        );

        List<Animal> animals =
                animalRepository.findAll(specification);

        assertThat(animals)
                .hasSize(1)
                .extracting(Animal::getTagNumber)
                .containsExactly("200000000001");
    }

    // TEST 9: Verify pagination with specifications

    @Test
    void shouldPaginateFilteredAnimals() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        saveAnimal(
                "200000000002",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        saveAnimal(
                "200000000003",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        saveAnimal(
                "200000000004",
                Species.GOAT,
                AnimalStatus.ALIVE,
                farmer);

        Specification<Animal> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.equal(
                                root.get("species"),
                                Species.COW);

        Page<Animal> firstPage =
                animalRepository.findAll(
                        specification,
                        PageRequest.of(
                                0, 2,
                                Sort.by("id").ascending()));

        assertThat(firstPage.getContent())
                .hasSize(2)
                .extracting(Animal::getTagNumber)
                .containsExactly(
                        "200000000001",
                        "200000000002");

        assertThat(firstPage.getTotalElements())
                .isEqualTo(3);

        assertThat(firstPage.getTotalPages())
                .isEqualTo(2);

        assertThat(firstPage.isFirst()).isTrue();
        assertThat(firstPage.isLast()).isFalse();

        Page<Animal> secondPage =
                animalRepository.findAll(
                        specification,
                        PageRequest.of(
                                1, 2,
                                Sort.by("id").ascending()));

        assertThat(secondPage.getContent())
                .hasSize(1)
                .extracting(Animal::getTagNumber)
                .containsExactly("200000000003");

        assertThat(secondPage.isLast()).isTrue();
    }

    // TEST 10: Enforce unique tag database constraint

    @Test
    void shouldRejectDuplicateTagAtDatabaseLevel() {

        Farmer farmer = saveFarmer("9000000001");

        saveAnimal(
                "200000000001",
                Species.COW,
                AnimalStatus.ALIVE,
                farmer);

        Animal duplicateAnimal = new Animal();

        duplicateAnimal.setTagNumber("200000000001");
        duplicateAnimal.setSpecies(Species.GOAT);
        duplicateAnimal.setBreed("Test Breed");
        duplicateAnimal.setGender(Gender.FEMALE);
        duplicateAnimal.setDateOfBirth(
                LocalDate.now().minusYears(2));
        duplicateAnimal.setStatus(AnimalStatus.ALIVE);
        duplicateAnimal.setFarmer(farmer);

        assertThatThrownBy(() ->
                animalRepository.saveAndFlush(
                        duplicateAnimal))
                .isInstanceOf(
                        DataIntegrityViolationException.class);
    }

    // Helper method: Create farmer

    private Farmer saveFarmer(String mobile) {

        Farmer farmer = new Farmer();

        farmer.setName("Test Farmer");
        farmer.setMobile(mobile);
        farmer.setVillage("Test Village");
        farmer.setStatus(FarmerStatus.ACTIVE);

        return farmerRepository.saveAndFlush(farmer);
    }

    // Helper method: Create animal

    private Animal saveAnimal(
            String tagNumber,
            Species species,
            AnimalStatus status,
            Farmer farmer) {

        Animal animal = new Animal();

        animal.setTagNumber(tagNumber);
        animal.setSpecies(species);
        animal.setBreed("Test Breed");
        animal.setGender(Gender.FEMALE);
        animal.setDateOfBirth(
                LocalDate.now().minusYears(2));
        animal.setStatus(status);
        animal.setFarmer(farmer);

        return animalRepository.saveAndFlush(animal);
    }
}
