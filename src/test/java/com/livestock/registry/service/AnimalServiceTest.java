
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

import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.response.AnimalResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.DuplicateResourceException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.FarmerRepository;

@ExtendWith(MockitoExtension.class)
public class AnimalServiceTest {

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private FarmerRepository farmerRepository;

    @InjectMocks
    private AnimalService animalService;

    private AnimalRequest createRequest() {

        return new AnimalRequest(
                "100000000005",
                Species.COW,
                "Gir",
                Gender.FEMALE,
                LocalDate.now().minusYears(3),
                1L
        );
    }

    @Test
    void shouldRegisterAnimalSuccessfully() {

        AnimalRequest request = createRequest();

        Farmer farmer = new Farmer();
        farmer.setId(1L);
        farmer.setStatus(FarmerStatus.ACTIVE);

        when(animalRepository.existsByTagNumber(
                request.tagNumber()))
                .thenReturn(false);

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.of(farmer));

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> {

                    Animal animal = invocation.getArgument(0);

                    animal.setId(1L);
                    animal.prePersist();

                    return animal;
                });

        AnimalResponse response =
                animalService.createAnimal(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(request.tagNumber(), response.tagNumber());
        assertEquals(Species.COW, response.species());
        assertEquals(AnimalStatus.ALIVE, response.status());
        assertEquals(1L, response.farmerId());

        verify(animalRepository).save(any(Animal.class));
    }

    @Test
    void shouldRejectDuplicateTagNumber() {

        AnimalRequest request = createRequest();

        when(animalRepository.existsByTagNumber(
                request.tagNumber()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> animalService.createAnimal(request)
        );

        verify(animalRepository, never())
                .save(any(Animal.class));
    }

    @Test
    void shouldRejectAnimalWhenFarmerNotFound() {

        AnimalRequest request = createRequest();

        when(animalRepository.existsByTagNumber(
                request.tagNumber()))
                .thenReturn(false);

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> animalService.createAnimal(request)
        );

        verify(animalRepository, never())
                .save(any(Animal.class));
    }

    @Test
    void shouldRejectAnimalForInactiveFarmer() {

        AnimalRequest request = createRequest();

        Farmer farmer = new Farmer();
        farmer.setId(1L);
        farmer.setStatus(FarmerStatus.INACTIVE);

        when(animalRepository.existsByTagNumber(
                request.tagNumber()))
                .thenReturn(false);

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.of(farmer));

        assertThrows(
                BusinessRuleException.class,
                () -> animalService.createAnimal(request)
        );

        verify(animalRepository, never())
                .save(any(Animal.class));
    }

    @Test
    void shouldThrowExceptionWhenAnimalNotFound() {

        when(animalRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> animalService.getAnimalById(999L)
        );
    }
}
