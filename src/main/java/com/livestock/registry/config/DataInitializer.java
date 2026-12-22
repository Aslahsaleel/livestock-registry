
package com.livestock.registry.config;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.AnimalResponse;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;
import com.livestock.registry.repository.FarmerRepository;
import com.livestock.registry.service.AnimalService;
import com.livestock.registry.service.FarmerService;
import com.livestock.registry.service.VaccinationService;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(DataInitializer.class);

    private final FarmerService farmerService;
    private final AnimalService animalService;
    private final VaccinationService vaccinationService;
    private final FarmerRepository farmerRepository;

    public DataInitializer(
            FarmerService farmerService,
            AnimalService animalService,
            VaccinationService vaccinationService,
            FarmerRepository farmerRepository) {

        this.farmerService = farmerService;
        this.animalService = animalService;
        this.vaccinationService = vaccinationService;
        this.farmerRepository = farmerRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (farmerRepository.count() > 0) {
            logger.info("Seed data skipped: database already contains farmers");
            return;
        }

        LocalDate today = LocalDate.now();

        // Create farmers

        FarmerResponse farmer1 = farmerService.createFarmer(
                new FarmerRequest(
                        "Ramesh Kumar",
                        "9876543210",
                        "Rampur"
                )
        );

        FarmerResponse farmer2 = farmerService.createFarmer(
                new FarmerRequest(
                        "Suresh Patel",
                        "9123456789",
                        "Shivapur"
                )
        );

        // Create animals

        AnimalResponse animal1 = animalService.createAnimal(
                new AnimalRequest(
                        "100000000001",
                        Species.COW,
                        "Gir",
                        Gender.FEMALE,
                        today.minusYears(3),
                        farmer1.id()
                )
        );

        AnimalResponse animal2 = animalService.createAnimal(
                new AnimalRequest(
                        "100000000002",
                        Species.BUFFALO,
                        "Murrah",
                        Gender.FEMALE,
                        today.minusYears(4),
                        farmer1.id()
                )
        );

        AnimalResponse animal3 = animalService.createAnimal(
                new AnimalRequest(
                        "100000000003",
                        Species.GOAT,
                        "Jamunapari",
                        Gender.MALE,
                        today.minusYears(2),
                        farmer2.id()
                )
        );

        AnimalResponse animal4 = animalService.createAnimal(
                new AnimalRequest(
                        "100000000004",
                        Species.SHEEP,
                        "Deccani",
                        Gender.FEMALE,
                        today.minusYears(2),
                        farmer2.id()
                )
        );

        // Create vaccination records

        vaccinationService.createVaccination(
                animal1.id(),
                new VaccinationRequest(
                        "FMD",
                        today.minusDays(90),
                        today.plusDays(90),
                        "Dr. Sharma"
                )
        );

        vaccinationService.createVaccination(
                animal1.id(),
                new VaccinationRequest(
                        "FMD",
                        today.minusDays(45),
                        today.plusDays(135),
                        "Dr. Sharma"
                )
        );

        vaccinationService.createVaccination(
                animal2.id(),
                new VaccinationRequest(
                        "HS",
                        today.minusDays(30),
                        today.plusDays(335),
                        "Dr. Mehta"
                )
        );

        vaccinationService.createVaccination(
                animal3.id(),
                new VaccinationRequest(
                        "PPR",
                        today.minusDays(20),
                        today.plusDays(345),
                        "Dr. Sharma"
                )
        );

        vaccinationService.createVaccination(
                animal4.id(),
                new VaccinationRequest(
                        "Enterotoxemia",
                        today.minusDays(15),
                        today.plusDays(350),
                        "Dr. Mehta"
                )
        );

        logger.info(
                "Seed data initialized successfully: "
                + "2 farmers, 4 animals and 5 vaccinations"
        );
    }
}
