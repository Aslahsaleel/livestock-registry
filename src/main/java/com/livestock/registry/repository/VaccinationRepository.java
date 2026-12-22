
package com.livestock.registry.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.livestock.registry.entity.Vaccination;

@Repository
public interface VaccinationRepository
        extends JpaRepository<Vaccination, Long> {

    List<Vaccination> findByAnimalIdOrderByVaccinationDateDescIdDesc(
            Long animalId);

    boolean existsByAnimalIdAndVaccineNameIgnoreCaseAndVaccinationDateBetween(
            Long animalId,
            String vaccineName,
            LocalDate startDate,
            LocalDate endDate);
}
