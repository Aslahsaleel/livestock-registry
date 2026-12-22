package com.livestock.registry.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.FarmerStatusRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.DuplicateResourceException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.mapper.FarmerMapper;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.FarmerRepository;

@Service
@Transactional
public class FarmerService {

    private final FarmerRepository farmerRepository;
    private final AnimalRepository animalRepository;

    public FarmerService(
            FarmerRepository farmerRepository,
            AnimalRepository animalRepository) {

        this.farmerRepository = farmerRepository;
        this.animalRepository = animalRepository;
    }

    public FarmerResponse createFarmer(FarmerRequest request) {

        if (farmerRepository.existsByMobile(request.mobile())) {
            throw new DuplicateResourceException(
                    "Farmer with this mobile number already exists");
        }

        Farmer farmer = FarmerMapper.toEntity(request);

        Farmer savedFarmer = farmerRepository.save(farmer);

        return FarmerMapper.toResponse(savedFarmer);
    }

    @Transactional(readOnly = true)
    public FarmerResponse getFarmerById(Long id) {

        Farmer farmer = findFarmer(id);

        return FarmerMapper.toResponse(farmer);
    }

    @Transactional(readOnly = true)
    public PageResponse<FarmerResponse> getAllFarmers(
            FarmerStatus status, Pageable pageable) {

        Page<Farmer> farmers;

        if (status == null) {
            farmers = farmerRepository.findAll(pageable);
        } else {
            farmers = farmerRepository.findByStatus(
                    status, pageable);
        }

        return PageResponse.from(
                farmers.map(FarmerMapper::toResponse));
    }

    public FarmerResponse updateFarmer(
            Long id, FarmerRequest request) {

        Farmer farmer = findFarmer(id);

        if (farmerRepository.existsByMobileAndIdNot(
                request.mobile(), id)) {

            throw new DuplicateResourceException(
                    "Mobile number already belongs to another farmer");
        }

        FarmerMapper.updateEntity(farmer, request);

        return FarmerMapper.toResponse(
                farmerRepository.save(farmer));
    }

    public FarmerResponse updateFarmerStatus(
            Long id, FarmerStatusRequest request) {

        Farmer farmer = findFarmer(id);

        if (request.status() == FarmerStatus.INACTIVE
                && animalRepository.existsByFarmerIdAndStatus(
                        id, AnimalStatus.ALIVE)) {

            throw new BusinessRuleException(
                    "Farmer cannot be deactivated while owning alive animals");
        }

        farmer.setStatus(request.status());

        return FarmerMapper.toResponse(
                farmerRepository.save(farmer));
    }

    private Farmer findFarmer(Long id) {

        return farmerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farmer not found with ID: " + id));
    }
}