
package com.livestock.registry.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.enums.Species;
import com.livestock.registry.enums.Gender;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class LivestockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // TEST 1: Get all farmers

    @Test
    void shouldGetAllFarmers() throws Exception {

        mockMvc.perform(get("/api/v1/farmers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    // TEST 2: Get farmer by ID

    @Test
    void shouldGetFarmerById() throws Exception {

        mockMvc.perform(get("/api/v1/farmers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ramesh Kumar"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    // TEST 3: Create farmer

    @Test
    void shouldCreateFarmer() throws Exception {

        FarmerRequest request = new FarmerRequest(
                "Test Farmer",
                "9988776655",
                "Test Village"
        );

        mockMvc.perform(post("/api/v1/farmers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Test Farmer"))
                .andExpect(jsonPath("$.mobile").value("9988776655"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    // TEST 4: Reject duplicate mobile number

    @Test
    void shouldRejectDuplicateMobileNumber() throws Exception {

        FarmerRequest request = new FarmerRequest(
                "Duplicate Farmer",
                "9876543210",
                "Test Village"
        );

        mockMvc.perform(post("/api/v1/farmers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // TEST 5: Reject invalid farmer request

    @Test
    void shouldRejectInvalidFarmerRequest() throws Exception {

        FarmerRequest request = new FarmerRequest(
                "",
                "123",
                ""
        );

        mockMvc.perform(post("/api/v1/farmers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // TEST 6: Farmer not found

    @Test
    void shouldReturnNotFoundForMissingFarmer() throws Exception {

        mockMvc.perform(get("/api/v1/farmers/999"))
                .andExpect(status().isNotFound());
    }

    // TEST 7: Get all animals

    @Test
    void shouldGetAllAnimals() throws Exception {

        mockMvc.perform(get("/api/v1/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(4));
    }

    // TEST 8: Get animal by ID

    @Test
    void shouldGetAnimalById() throws Exception {

        mockMvc.perform(get("/api/v1/animals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.species").value("COW"))
                .andExpect(jsonPath("$.breed").value("Gir"))
                .andExpect(jsonPath("$.farmerId").value(1));
    }

    // TEST 9: Register animal

    @Test
    void shouldRegisterAnimal() throws Exception {

        AnimalRequest request = new AnimalRequest(
                "100000000099",
                Species.COW,
                "Gir",
                Gender.FEMALE,
                LocalDate.now().minusYears(2),
                1L
        );

        mockMvc.perform(post("/api/v1/animals")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.tagNumber")
                        .value("100000000099"))
                .andExpect(jsonPath("$.status").value("ALIVE"));
    }

    // TEST 10: Reject duplicate animal tag

    @Test
    void shouldRejectDuplicateAnimalTag() throws Exception {

        AnimalRequest request = new AnimalRequest(
                "100000000001",
                Species.COW,
                "Gir",
                Gender.FEMALE,
                LocalDate.now().minusYears(2),
                1L
        );

        mockMvc.perform(post("/api/v1/animals")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    // TEST 11: Filter animals by species

    @Test
    void shouldFilterAnimalsBySpecies() throws Exception {

        mockMvc.perform(get("/api/v1/animals")
                .param("species", "COW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].species")
                        .value("COW"));
    }

    // TEST 12: Filter animals by farmer

    @Test
    void shouldFilterAnimalsByFarmer() throws Exception {

        mockMvc.perform(get("/api/v1/animals")
                .param("farmerId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].farmerId")
                        .value(1))
                .andExpect(jsonPath("$.content[1].farmerId")
                        .value(1));
    }

    // TEST 13: Verify pagination

    @Test
    void shouldPaginateAnimals() throws Exception {

        mockMvc.perform(get("/api/v1/animals")
                .param("page", "0")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    // TEST 14: Reject invalid pagination

    @Test
    void shouldRejectInvalidPagination() throws Exception {

        mockMvc.perform(get("/api/v1/animals")
                .param("page", "-1")
                .param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    // TEST 15: Get nonexistent animal

    @Test
    void shouldReturnNotFoundForMissingAnimal() throws Exception {

        mockMvc.perform(get("/api/v1/animals/999"))
                .andExpect(status().isNotFound());
    }

    // TEST 16: Register animal for nonexistent farmer

    @Test
    void shouldRejectAnimalForMissingFarmer() throws Exception {

        AnimalRequest request = new AnimalRequest(
                "100000000099",
                Species.COW,
                "Gir",
                Gender.FEMALE,
                LocalDate.now().minusYears(2),
                999L
        );

        mockMvc.perform(post("/api/v1/animals")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // TEST 17: Record vaccination

    @Test
    void shouldRecordVaccination() throws Exception {

        VaccinationRequest request = new VaccinationRequest(
                "Rabies",
                LocalDate.now().minusDays(2),
                LocalDate.now().plusMonths(6),
                "Dr. Test"
        );

        mockMvc.perform(post("/api/v1/animals/1/vaccinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.animalId").value(1))
                .andExpect(jsonPath("$.vaccineName").value("Rabies"));
    }

    // TEST 18: Reject vaccination before animal birth

    @Test
    void shouldRejectVaccinationBeforeBirth() throws Exception {

        VaccinationRequest request = new VaccinationRequest(
                "Rabies",
                LocalDate.now().minusYears(10),
                null,
                "Dr. Test"
        );

        mockMvc.perform(post("/api/v1/animals/1/vaccinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    // TEST 19: Reject duplicate vaccination

    @Test
    void shouldRejectDuplicateVaccination() throws Exception {

        VaccinationRequest request = new VaccinationRequest(
                "FMD",
                LocalDate.now().minusDays(45),
                LocalDate.now().plusDays(135),
                "Dr. Sharma"
        );

        mockMvc.perform(post("/api/v1/animals/1/vaccinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    // TEST 20: Vaccination for nonexistent animal

    @Test
    void shouldRejectVaccinationForMissingAnimal() throws Exception {

        VaccinationRequest request = new VaccinationRequest(
                "FMD",
                LocalDate.now().minusDays(5),
                LocalDate.now().plusMonths(6),
                "Dr. Test"
        );

        mockMvc.perform(post("/api/v1/animals/999/vaccinations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }
}
