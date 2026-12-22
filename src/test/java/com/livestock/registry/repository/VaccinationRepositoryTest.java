
package com.livestock.registry.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.entity.Vaccination;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;

@DataJpaTest
class VaccinationRepositoryTest {

    @Autowired
    private VaccinationRepository vaccinationRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private TestEntityManager entityManager;

    // TEST 1: Save and retrieve vaccination

    @Test
    void shouldSaveAndRetrieveVaccination() {

        Animal animal = createAnimal("300000000001");

        LocalDate vaccinationDate =
                LocalDate.now().minusDays(10);

        Vaccination savedVaccination = saveVaccination(
                animal,
                "FMD",
                vaccinationDate);

        Long vaccinationId = savedVaccination.getId();
        Long animalId = animal.getId();

        entityManager.clear();

        Vaccination retrievedVaccination =
                vaccinationRepository.findById(vaccinationId)
                        .orElseThrow();

        assertThat(retrievedVaccination.getId())
                .isNotNull();

        assertThat(retrievedVaccination.getAnimal().getId())
                .isEqualTo(animalId);

        assertThat(retrievedVaccination.getVaccineName())
                .isEqualTo("FMD");

        assertThat(retrievedVaccination.getVaccinationDate())
                .isEqualTo(vaccinationDate);

        assertThat(retrievedVaccination.getNextDueDate())
                .isEqualTo(vaccinationDate.plusMonths(6));

        assertThat(retrievedVaccination.getAdministeredBy())
                .isEqualTo("Dr. Test");
    }

    // TEST 2: Retrieve vaccination history newest first

    @Test
    void shouldReturnVaccinationHistoryNewestFirst() {

        Animal animal = createAnimal("300000000001");

        LocalDate today = LocalDate.now();

        saveVaccination(
                animal, "FMD", today.minusDays(90));

        saveVaccination(
                animal, "Rabies", today.minusDays(10));

        saveVaccination(
                animal, "HS", today.minusDays(45));

        List<Vaccination> history =
                vaccinationRepository
                        .findByAnimalIdOrderByVaccinationDateDescIdDesc(
                                animal.getId());

        assertThat(history)
                .hasSize(3)
                .extracting(Vaccination::getVaccineName)
                .containsExactly("Rabies", "HS", "FMD");
    }

    // TEST 3: Order same-date vaccinations by ID

    @Test
    void shouldOrderSameDateVaccinationsByIdDescending() {

        Animal animal = createAnimal("300000000001");

        LocalDate date = LocalDate.now().minusDays(10);

        Vaccination first = saveVaccination(
                animal, "FMD", date);

        Vaccination second = saveVaccination(
                animal, "Rabies", date);

        List<Vaccination> history =
                vaccinationRepository
                        .findByAnimalIdOrderByVaccinationDateDescIdDesc(
                                animal.getId());

        assertThat(history)
                .extracting(Vaccination::getId)
                .containsExactly(
                        second.getId(),
                        first.getId());
    }

    // TEST 4: Retrieve history only for requested animal

    @Test
    void shouldReturnHistoryOnlyForRequestedAnimal() {

        Animal firstAnimal =
                createAnimal("300000000001");

        Animal secondAnimal =
                createAnimal("300000000002");

        LocalDate date = LocalDate.now().minusDays(10);

        saveVaccination(firstAnimal, "FMD", date);

        saveVaccination(secondAnimal, "Rabies", date);

        List<Vaccination> history =
                vaccinationRepository
                        .findByAnimalIdOrderByVaccinationDateDescIdDesc(
                                firstAnimal.getId());

        assertThat(history)
                .hasSize(1)
                .extracting(Vaccination::getVaccineName)
                .containsExactly("FMD");
    }

    // TEST 5: Return empty vaccination history

    @Test
    void shouldReturnEmptyHistoryWhenNoVaccinationsExist() {

        Animal animal = createAnimal("300000000001");

        List<Vaccination> history =
                vaccinationRepository
                        .findByAnimalIdOrderByVaccinationDateDescIdDesc(
                                animal.getId());

        assertThat(history).isEmpty();
    }

    // TEST 6: Detect same vaccine within date range

    @Test
    void shouldDetectSameVaccineWithinDateRange() {

        Animal animal = createAnimal("300000000001");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                animal,
                "FMD",
                referenceDate.minusDays(15));

        assertThat(vaccinationExists(
                animal.getId(),
                "FMD",
                referenceDate))
                .isTrue();
    }

    // TEST 7: Verify case-insensitive vaccine matching

    @Test
    void shouldMatchVaccineNameIgnoringCase() {

        Animal animal = createAnimal("300000000001");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                animal,
                "FMD",
                referenceDate);

        assertThat(vaccinationExists(
                animal.getId(),
                "fmd",
                referenceDate))
                .isTrue();

        assertThat(vaccinationExists(
                animal.getId(),
                "FmD",
                referenceDate))
                .isTrue();
    }

    // TEST 8: Include exact 30-day boundaries

    @Test
    void shouldIncludeBothThirtyDayBoundaries() {

        Animal animal = createAnimal("300000000001");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                animal,
                "FMD",
                referenceDate.minusDays(30));

        saveVaccination(
                animal,
                "Rabies",
                referenceDate.plusDays(30));

        assertThat(vaccinationExists(
                animal.getId(),
                "FMD",
                referenceDate))
                .isTrue();

        assertThat(vaccinationExists(
                animal.getId(),
                "Rabies",
                referenceDate))
                .isTrue();
    }

    // TEST 9: Exclude dates outside 30-day boundaries

    @Test
    void shouldExcludeVaccinationsOutsideThirtyDayRange() {

        Animal animal = createAnimal("300000000001");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                animal,
                "FMD",
                referenceDate.minusDays(31));

        saveVaccination(
                animal,
                "FMD",
                referenceDate.plusDays(31));

        assertThat(vaccinationExists(
                animal.getId(),
                "FMD",
                referenceDate))
                .isFalse();
    }

    // TEST 10: Exclude different vaccine names

    @Test
    void shouldNotMatchDifferentVaccineName() {

        Animal animal = createAnimal("300000000001");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                animal,
                "FMD",
                referenceDate);

        assertThat(vaccinationExists(
                animal.getId(),
                "Rabies",
                referenceDate))
                .isFalse();
    }

    // TEST 11: Exclude vaccinations of another animal

    @Test
    void shouldNotMatchVaccinationBelongingToAnotherAnimal() {

        Animal firstAnimal =
                createAnimal("300000000001");

        Animal secondAnimal =
                createAnimal("300000000002");

        LocalDate referenceDate =
                LocalDate.now().minusDays(60);

        saveVaccination(
                secondAnimal,
                "FMD",
                referenceDate);

        assertThat(vaccinationExists(
                firstAnimal.getId(),
                "FMD",
                referenceDate))
                .isFalse();

        assertThat(vaccinationExists(
                secondAnimal.getId(),
                "FMD",
                referenceDate))
                .isTrue();
    }

    // Helper method: Check vaccination date range

    private boolean vaccinationExists(
            Long animalId,
            String vaccineName,
            LocalDate referenceDate) {

        return vaccinationRepository
                .existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
                        animalId,
                        vaccineName,
                        referenceDate.minusDays(30),
                        referenceDate.plusDays(30));
    }

    // Helper method: Create farmer and animal

    private Animal createAnimal(String tagNumber) {

        Farmer farmer = new Farmer();

        farmer.setName("Test Farmer");
        farmer.setMobile("9" + tagNumber.substring(3));
        farmer.setVillage("Test Village");
        farmer.setStatus(FarmerStatus.ACTIVE);

        Farmer savedFarmer =
                farmerRepository.saveAndFlush(farmer);

        Animal animal = new Animal();

        animal.setTagNumber(tagNumber);
        animal.setSpecies(Species.COW);
        animal.setBreed("Gir");
        animal.setGender(Gender.FEMALE);
        animal.setDateOfBirth(
                LocalDate.now().minusYears(3));
        animal.setStatus(AnimalStatus.ALIVE);
        animal.setFarmer(savedFarmer);

        return animalRepository.saveAndFlush(animal);
    }

    // Helper method: Create vaccination

    private Vaccination saveVaccination(
            Animal animal,
            String vaccineName,
            LocalDate vaccinationDate) {

        Vaccination vaccination = new Vaccination();

        vaccination.setAnimal(animal);
        vaccination.setVaccineName(vaccineName);
        vaccination.setVaccinationDate(vaccinationDate);
        vaccination.setNextDueDate(
                vaccinationDate.plusMonths(6));
        vaccination.setAdministeredBy("Dr. Test");

        return vaccinationRepository
                .saveAndFlush(vaccination);
    }
}
