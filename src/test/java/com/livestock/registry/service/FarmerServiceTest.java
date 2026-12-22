
package com.livestock.registry.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.FarmerStatusRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.DuplicateResourceException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.FarmerRepository;

@ExtendWith(MockitoExtension.class)
public class FarmerServiceTest {

    @Mock
    private FarmerRepository farmerRepository;

    @Mock
    private AnimalRepository animalRepository;

    @InjectMocks
    private FarmerService farmerService;

    @Test
    void shouldCreateFarmerSuccessfully() {

        FarmerRequest request = new FarmerRequest(
                "Ramesh Kumar",
                "9876543210",
                "Rampur"
        );

        when(farmerRepository.existsByMobile(request.mobile()))
                .thenReturn(false);

        when(farmerRepository.save(any(Farmer.class)))
                .thenAnswer(invocation -> {

                    Farmer farmer = invocation.getArgument(0);

                    farmer.setId(1L);
                    farmer.prePersist();

                    return farmer;
                });

        FarmerResponse response =
                farmerService.createFarmer(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Ramesh Kumar", response.name());
        assertEquals("9876543210", response.mobile());
        assertEquals(FarmerStatus.ACTIVE, response.status());

        verify(farmerRepository).save(any(Farmer.class));
    }

    @Test
    void shouldRejectDuplicateMobileNumber() {

        FarmerRequest request = new FarmerRequest(
                "Ramesh Kumar",
                "9876543210",
                "Rampur"
        );

        when(farmerRepository.existsByMobile(request.mobile()))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> farmerService.createFarmer(request)
        );

        verify(farmerRepository, never())
                .save(any(Farmer.class));
    }

    @Test
    void shouldThrowExceptionWhenFarmerNotFound() {

        when(farmerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> farmerService.getFarmerById(999L)
        );
    }

    @Test
    void shouldRejectMobileBelongingToAnotherFarmer() {

        Farmer farmer = new Farmer();
        farmer.setId(1L);

        FarmerRequest request = new FarmerRequest(
                "Updated Farmer",
                "9876543210",
                "Rampur"
        );

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.of(farmer));

        when(farmerRepository.existsByMobileAndIdNot(
                request.mobile(), 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> farmerService.updateFarmer(1L, request)
        );

        verify(farmerRepository, never())
                .save(any(Farmer.class));
    }

    @Test
    void shouldRejectDeactivationWhenFarmerOwnsAliveAnimals() {

        Farmer farmer = new Farmer();
        farmer.setId(1L);
        farmer.setStatus(FarmerStatus.ACTIVE);

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.of(farmer));

        when(animalRepository.existsByFarmerIdAndStatus(
                1L, AnimalStatus.ALIVE))
                .thenReturn(true);

        FarmerStatusRequest request =
                new FarmerStatusRequest(FarmerStatus.INACTIVE);

        assertThrows(
                BusinessRuleException.class,
                () -> farmerService.updateFarmerStatus(1L, request)
        );

        assertEquals(FarmerStatus.ACTIVE, farmer.getStatus());

        verify(farmerRepository, never())
                .save(any(Farmer.class));
    }

    @Test
    void shouldDeactivateFarmerWithoutAliveAnimals() {

        Farmer farmer = new Farmer();
        farmer.setId(1L);
        farmer.setStatus(FarmerStatus.ACTIVE);

        when(farmerRepository.findById(1L))
                .thenReturn(Optional.of(farmer));

        when(animalRepository.existsByFarmerIdAndStatus(
                1L, AnimalStatus.ALIVE))
                .thenReturn(false);

        when(farmerRepository.save(farmer))
                .thenReturn(farmer);

        FarmerStatusRequest request =
                new FarmerStatusRequest(FarmerStatus.INACTIVE);

        FarmerResponse response =
                farmerService.updateFarmerStatus(1L, request);

        assertEquals(FarmerStatus.INACTIVE, response.status());

        verify(farmerRepository).save(farmer);
    }
}
