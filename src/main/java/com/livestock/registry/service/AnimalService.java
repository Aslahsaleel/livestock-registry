package com.livestock.registry.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.response.AnimalResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.enums.Species;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.DuplicateResourceException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.mapper.AnimalMapper;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.FarmerRepository;

@Service
@Transactional
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final FarmerRepository farmerRepository;

    public AnimalService(
            AnimalRepository animalRepository,
            FarmerRepository farmerRepository) {

        this.animalRepository = animalRepository;
        this.farmerRepository = farmerRepository;
    }

    public AnimalResponse createAnimal(AnimalRequest request) {

        if (animalRepository.existsByTagNumber(
                request.tagNumber())) {

            throw new DuplicateResourceException(
                    "Animal with this tag number already exists");
        }

        Farmer farmer = farmerRepository
                .findById(request.farmerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Farmer not found with ID: "
                                        + request.farmerId()));

        if (farmer.getStatus() != FarmerStatus.ACTIVE) {

            throw new BusinessRuleException(
                    "Animals can only be registered to active farmers");
        }

        Animal animal = AnimalMapper.toEntity(request, farmer);

        Animal savedAnimal = animalRepository.save(animal);

        return AnimalMapper.toResponse(savedAnimal);
    }

    @Transactional(readOnly = true)
    public AnimalResponse getAnimalById(Long id) {

        return AnimalMapper.toResponse(findAnimal(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<AnimalResponse> getAllAnimals(
            Long farmerId,
            Species species,
            AnimalStatus status,
            Pageable pageable) {

        Specification<Animal> specification =
                (root, query, cb) -> cb.conjunction();

        if (farmerId != null) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("farmer").get("id"),
                                    farmerId));
        }

        if (species != null) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("species"), species));
        }

        if (status != null) {

            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("status"), status));
        }

        Page<Animal> animals = animalRepository.findAll(
                specification, pageable);

        return PageResponse.from(
                animals.map(AnimalMapper::toResponse));
    }

    private Animal findAnimal(Long id) {

        return animalRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Animal not found with ID: " + id));
    }
}