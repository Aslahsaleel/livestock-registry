
package com.livestock.registry.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.VaccinationResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Vaccination;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.VaccinationRepository;

@ExtendWith(MockitoExtension.class)
public class VaccinationServiceTest {

    @Mock
    private VaccinationRepository vaccinationRepository;

    @Mock
    private AnimalRepository animalRepository;

    @InjectMocks
    private VaccinationService vaccinationService;

    private Animal createAnimal() {

        Animal animal = new Animal();

        animal.setId(1L);
        animal.setStatus(AnimalStatus.ALIVE);
        animal.setDateOfBirth(
                LocalDate.now().minusYears(3));

        return animal;
    }

    private VaccinationRequest createRequest() {

        return new VaccinationRequest(
                "FMD",
                LocalDate.now().minusDays(5),
                LocalDate.now().plusMonths(6),
                "Dr. Sharma"
        );
    }

    @Test
    void shouldRecordVaccinationSuccessfully() {

        Animal animal = createAnimal();

        VaccinationRequest request = createRequest();

        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(animal));

        when(vaccinationRepository
                .existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
                        1L,
                        request.vaccineName(),
                        request.vaccinationDate().minusDays(30),
                        request.vaccinationDate().plusDays(30)))
                .thenReturn(false);

        when(vaccinationRepository.save(any(Vaccination.class)))
                .thenAnswer(invocation -> {

                    Vaccination vaccination =
                            invocation.getArgument(0);

                    vaccination.setId(1L);

                    return vaccination;
                });

        VaccinationResponse response =
                vaccinationService.createVaccination(1L, request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(1L, response.animalId());
        assertEquals("FMD", response.vaccineName());
        assertEquals(request.vaccinationDate(),
                response.vaccinationDate());

        verify(vaccinationRepository)
                .save(any(Vaccination.class));
    }

    @Test
    void shouldRejectDuplicateVaccinationWithin30Days() {

        Animal animal = createAnimal();

        VaccinationRequest request = createRequest();

        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(animal));

        when(vaccinationRepository
                .existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
                        1L,
                        request.vaccineName(),
                        request.vaccinationDate().minusDays(30),
                        request.vaccinationDate().plusDays(30)))
                .thenReturn(true);

        assertThrows(
                BusinessRuleException.class,
                () -> vaccinationService.createVaccination(
                        1L, request)
        );

        verify(vaccinationRepository, never())
                .save(any(Vaccination.class));
    }

    @Test
    void shouldRejectVaccinationForNonexistentAnimal() {

        VaccinationRequest request = createRequest();

        when(animalRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vaccinationService.createVaccination(
                        999L, request)
        );
    }

    @Test
    void shouldRejectVaccinationBeforeAnimalBirth() {

        Animal animal = createAnimal();

        VaccinationRequest request =
                new VaccinationRequest(
                        "FMD",
                        animal.getDateOfBirth().minusDays(1),
                        null,
                        "Dr. Sharma"
                );

        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(animal));

        assertThrows(
                BusinessRuleException.class,
                () -> vaccinationService.createVaccination(
                        1L, request)
        );

        verify(vaccinationRepository, never())
                .save(any(Vaccination.class));
    }

    @Test
    void shouldRejectInvalidNextDueDate() {

        Animal animal = createAnimal();

        LocalDate vaccinationDate =
                LocalDate.now().minusDays(5);

        VaccinationRequest request =
                new VaccinationRequest(
                        "FMD",
                        vaccinationDate,
                        vaccinationDate.minusDays(1),
                        "Dr. Sharma"
                );

        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(animal));

        assertThrows(
                BusinessRuleException.class,
                () -> vaccinationService.createVaccination(
                        1L, request)
        );

        verify(vaccinationRepository, never())
                .save(any(Vaccination.class));
    }
}
