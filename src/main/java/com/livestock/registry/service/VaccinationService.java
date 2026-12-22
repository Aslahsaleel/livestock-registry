package com.livestock.registry.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.VaccinationResponse;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Vaccination;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.exception.BusinessRuleException;
import com.livestock.registry.exception.DuplicateResourceException;
import com.livestock.registry.exception.ResourceNotFoundException;
import com.livestock.registry.mapper.VaccinationMapper;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.VaccinationRepository;

@Service
@Transactional
public class VaccinationService {

    private final VaccinationRepository vaccinationRepository;
    private final AnimalRepository animalRepository;

    public VaccinationService(
            VaccinationRepository vaccinationRepository,
            AnimalRepository animalRepository) {

        this.vaccinationRepository = vaccinationRepository;
        this.animalRepository = animalRepository;
    }

    public VaccinationResponse createVaccination(
            Long animalId, VaccinationRequest request) {

        Animal animal = findAnimal(animalId);

        if (animal.getStatus() != AnimalStatus.ALIVE) {

            throw new BusinessRuleException(
                    "Vaccination can only be recorded for alive animals");
        }

        LocalDate vaccinationDate = request.vaccinationDate();

        if (vaccinationDate.isBefore(animal.getDateOfBirth())) {

            throw new BusinessRuleException(
                    "Vaccination date cannot be before animal's date of birth");
        }

        if (request.nextDueDate() != null
                && !request.nextDueDate().isAfter(vaccinationDate)) {

            throw new BusinessRuleException(
                    "Next due date must be after vaccination date");
        }

        LocalDate startDate = vaccinationDate.minusDays(30);
        LocalDate endDate = vaccinationDate.plusDays(30);

        boolean duplicate = vaccinationRepository
                .existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
                        animalId,
                        request.vaccineName().trim(),
                        startDate,
                        endDate);

        if (duplicate) {

            throw new DuplicateResourceException(
                    "Same vaccine cannot be recorded within 30 days");
        }

        Vaccination vaccination =
                VaccinationMapper.toEntity(request, animal);

        vaccination.setVaccineName(request.vaccineName().trim());

        Vaccination savedVaccination =
                vaccinationRepository.save(vaccination);

        return VaccinationMapper.toResponse(savedVaccination);
    }

    @Transactional(readOnly = true)
    public List<VaccinationResponse> getVaccinationHistory(
            Long animalId) {

        findAnimal(animalId);

        return vaccinationRepository
                .findByAnimalIdOrderByVaccinationDateDescIdDesc(
                        animalId)
                .stream()
                .map(VaccinationMapper::toResponse)
                .toList();
    }

    private Animal findAnimal(Long id) {

        return animalRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Animal not found with ID: " + id));
    }
}