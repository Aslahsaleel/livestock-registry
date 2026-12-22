
package com.livestock.registry.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.entity.Animal;
import com.livestock.registry.entity.Farmer;
import com.livestock.registry.entity.Vaccination;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.enums.Gender;
import com.livestock.registry.enums.Species;
import com.livestock.registry.repository.AnimalRepository;
import com.livestock.registry.repository.FarmerRepository;
import com.livestock.registry.repository.VaccinationRepository;

@SpringBootTest(
        webEnvironment =
                SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:livestock-integration-test"
        }
)
class LivestockIntegrationTest {

    private static final String FARMERS =
            "/api/v1/farmers";

    private static final String ANIMALS =
            "/api/v1/animals";

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private VaccinationRepository vaccinationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // Clean the isolated database before every test

    @BeforeEach
    void cleanDatabase() {

        vaccinationRepository.deleteAllInBatch();
        animalRepository.deleteAllInBatch();
        farmerRepository.deleteAllInBatch();
    }

    // TEST 1: Register farmer and verify database

    @Test
    void shouldRegisterFarmerAndPersistToDatabase() {

        Long farmerId = createFarmer("9000000001");

        Farmer farmer = farmerRepository
                .findById(farmerId)
                .orElseThrow();

        assertThat(farmer.getName())
                .isEqualTo("Integration Farmer");

        assertThat(farmer.getMobile())
                .isEqualTo("9000000001");

        assertThat(farmer.getVillage())
                .isEqualTo("Test Village");

        assertThat(farmer.getStatus())
                .isEqualTo(FarmerStatus.ACTIVE);

        assertThat(farmer.getCreatedAt())
                .isNotNull();

        assertThat(farmerRepository.count())
                .isEqualTo(1);
    }

    // TEST 2: Update farmer and verify persistence

    @Test
    void shouldUpdateFarmerAndPersistChanges() {

        Long farmerId = createFarmer("9000000001");

        FarmerRequest request = new FarmerRequest(
                "Updated Farmer",
                "9000000002",
                "Updated Village");

        ResponseEntity<JsonNode> response =
                restTemplate.exchange(
                        FARMERS + "/" + farmerId,
                        HttpMethod.PUT,
                        jsonEntity(request),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        Farmer updatedFarmer = farmerRepository
                .findById(farmerId)
                .orElseThrow();

        assertThat(updatedFarmer.getName())
                .isEqualTo("Updated Farmer");

        assertThat(updatedFarmer.getMobile())
                .isEqualTo("9000000002");

        assertThat(updatedFarmer.getVillage())
                .isEqualTo("Updated Village");

        assertThat(farmerRepository
                .existsByMobile("9000000001"))
                .isFalse();

        assertThat(farmerRepository.count())
                .isEqualTo(1);
    }

    // TEST 3: Reject duplicate farmer mobile

    @Test
    void shouldRejectDuplicateFarmerWithoutExtraRecord() {

        createFarmer("9000000001");

        FarmerRequest request = new FarmerRequest(
                "Duplicate Farmer",
                "9000000001",
                "Test Village");

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        FARMERS,
                        jsonEntity(request),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(response.getBody()).isNotNull();

        assertThat(response.getBody()
                .path("status").asInt())
                .isEqualTo(409);

        assertThat(farmerRepository.count())
                .isEqualTo(1);
    }

    // TEST 4: Register animal and verify relationship

    @Test
    void shouldRegisterAnimalWithCorrectFarmer() {

        Long farmerId = createFarmer("9000000001");

        Long animalId = createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        Animal animal = animalRepository
                .findById(animalId)
                .orElseThrow();

        assertThat(animal.getTagNumber())
                .isEqualTo("400000000001");

        assertThat(animal.getSpecies())
                .isEqualTo(Species.COW);

        assertThat(animal.getStatus())
                .isEqualTo(AnimalStatus.ALIVE);

        Long storedFarmerId = jdbcTemplate.queryForObject(
                "SELECT farmer_id FROM animals WHERE id = ?",
                Long.class,
                animalId);

        assertThat(storedFarmerId)
                .isEqualTo(farmerId);

        assertThat(animalRepository.count())
                .isEqualTo(1);
    }

    // TEST 5: Reject animal for inactive farmer

    @Test
    void shouldRejectAnimalRegistrationForInactiveFarmer() {

        Long farmerId = createFarmer("9000000001");

        ResponseEntity<JsonNode> statusResponse =
                changeFarmerStatus(
                        farmerId,
                        FarmerStatus.INACTIVE);

        assertThat(statusResponse.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        AnimalRequest request = animalRequest(
                farmerId,
                "400000000001",
                Species.COW);

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        ANIMALS,
                        jsonEntity(request),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        assertThat(animalRepository.count())
                .isZero();
    }

    // TEST 6: Prevent deactivation with ALIVE animals

    @Test
    void shouldRejectDeactivationWhenFarmerOwnsAliveAnimals() {

        Long farmerId = createFarmer("9000000001");

        createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        ResponseEntity<JsonNode> response =
                changeFarmerStatus(
                        farmerId,
                        FarmerStatus.INACTIVE);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        Farmer farmer = farmerRepository
                .findById(farmerId)
                .orElseThrow();

        assertThat(farmer.getStatus())
                .isEqualTo(FarmerStatus.ACTIVE);

        assertThat(animalRepository.count())
                .isEqualTo(1);
    }

    // TEST 7: Deactivate farmer without ALIVE animals

    @Test
    void shouldDeactivateFarmerWithoutAliveAnimals() {

        Long farmerId = createFarmer("9000000001");

        ResponseEntity<JsonNode> response =
                changeFarmerStatus(
                        farmerId,
                        FarmerStatus.INACTIVE);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        Farmer farmer = farmerRepository
                .findById(farmerId)
                .orElseThrow();

        assertThat(farmer.getStatus())
                .isEqualTo(FarmerStatus.INACTIVE);
    }

    // TEST 8: Record vaccination and verify persistence

    @Test
    void shouldRecordVaccinationAndPersistToDatabase() {

        Long farmerId = createFarmer("9000000001");

        Long animalId = createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        LocalDate date = LocalDate.now().minusDays(10);

        Long vaccinationId = createVaccination(
                animalId,
                "FMD",
                date);

        Vaccination vaccination = vaccinationRepository
                .findById(vaccinationId)
                .orElseThrow();

        assertThat(vaccination.getVaccineName())
                .isEqualTo("FMD");

        assertThat(vaccination.getVaccinationDate())
                .isEqualTo(date);

        assertThat(vaccination.getNextDueDate())
                .isEqualTo(date.plusMonths(6));

        assertThat(vaccination.getAdministeredBy())
                .isEqualTo("Dr. Integration");

        Long storedAnimalId = jdbcTemplate.queryForObject(
                "SELECT animal_id FROM vaccinations WHERE id = ?",
                Long.class,
                vaccinationId);

        assertThat(storedAnimalId)
                .isEqualTo(animalId);

        assertThat(vaccinationRepository.count())
                .isEqualTo(1);
    }

    // TEST 9: Verify vaccination history ordering

    @Test
    void shouldReturnVaccinationHistoryNewestFirst() {

        Long farmerId = createFarmer("9000000001");

        Long animalId = createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        LocalDate today = LocalDate.now();

        createVaccination(
                animalId,
                "FMD",
                today.minusDays(90));

        createVaccination(
                animalId,
                "Rabies",
                today.minusDays(10));

        createVaccination(
                animalId,
                "HS",
                today.minusDays(45));

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        vaccinationPath(animalId),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.isArray()).isTrue();
        assertThat(body.size()).isEqualTo(3);

        assertThat(body.get(0)
                .path("vaccineName").asText())
                .isEqualTo("Rabies");

        assertThat(body.get(1)
                .path("vaccineName").asText())
                .isEqualTo("HS");

        assertThat(body.get(2)
                .path("vaccineName").asText())
                .isEqualTo("FMD");
    }

    // TEST 10: Reject duplicate vaccination at 30 days

    @Test
    void shouldRejectDuplicateVaccinationWithinThirtyDays() {

        Long farmerId = createFarmer("9000000001");

        Long animalId = createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        LocalDate firstDate =
                LocalDate.now().minusDays(60);

        createVaccination(
                animalId,
                "FMD",
                firstDate);

        VaccinationRequest request =
                vaccinationRequest(
                        "fmd",
                        firstDate.plusDays(30));

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        vaccinationPath(animalId),
                        jsonEntity(request),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        assertThat(vaccinationRepository.count())
                .isEqualTo(1);

        // A vaccination 31 days later is permitted

        createVaccination(
                animalId,
                "FMD",
                firstDate.plusDays(31));

        assertThat(vaccinationRepository.count())
                .isEqualTo(2);
    }

    // TEST 11: Reject vaccination for deceased animal

    @Test
    void shouldRejectVaccinationForDeceasedAnimal() {

        Long farmerId = createFarmer("9000000001");

        Long animalId = createAnimal(
                farmerId,
                "400000000001",
                Species.COW);

        Animal animal = animalRepository
                .findById(animalId)
                .orElseThrow();

        // Prepare a deceased animal directly in database.
        // No Tier 2 endpoint is required.

        animal.setStatus(AnimalStatus.DECEASED);

        animalRepository.saveAndFlush(animal);

        VaccinationRequest request =
                vaccinationRequest(
                        "FMD",
                        LocalDate.now().minusDays(10));

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        vaccinationPath(animalId),
                        jsonEntity(request),
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        assertThat(vaccinationRepository.count())
                .isZero();
    }

    // TEST 12: Combined filters and pagination

    @Test
    void shouldApplyCombinedAnimalFiltersAndPagination() {

        Long firstFarmerId =
                createFarmer("9000000001");

        Long secondFarmerId =
                createFarmer("9000000002");

        Long firstAnimalId = createAnimal(
                firstFarmerId,
                "400000000001",
                Species.COW);

        Long secondAnimalId = createAnimal(
                firstFarmerId,
                "400000000002",
                Species.COW);

        createAnimal(
                firstFarmerId,
                "400000000003",
                Species.GOAT);

        createAnimal(
                secondFarmerId,
                "400000000004",
                Species.COW);

        Long deceasedAnimalId = createAnimal(
                firstFarmerId,
                "400000000005",
                Species.COW);

        Animal deceasedAnimal = animalRepository
                .findById(deceasedAnimalId)
                .orElseThrow();

        deceasedAnimal.setStatus(AnimalStatus.DECEASED);

        animalRepository.saveAndFlush(deceasedAnimal);

        String url = ANIMALS
                + "?farmerId=" + firstFarmerId
                + "&species=COW"
                + "&status=ALIVE"
                + "&size=1";

        ResponseEntity<JsonNode> firstPage =
                restTemplate.getForEntity(
                        url + "&page=0",
                        JsonNode.class);

        assertThat(firstPage.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = firstPage.getBody();

        assertThat(body).isNotNull();

        assertThat(body.path("totalElements").asLong())
                .isEqualTo(2);

        assertThat(body.path("totalPages").asInt())
                .isEqualTo(2);

        assertThat(body.path("content").size())
                .isEqualTo(1);

        assertThat(body.path("content").get(0)
                .path("id").asLong())
                .isEqualTo(firstAnimalId);

        ResponseEntity<JsonNode> secondPage =
                restTemplate.getForEntity(
                        url + "&page=1",
                        JsonNode.class);

        assertThat(secondPage.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        assertThat(secondPage.getBody()).isNotNull();

        assertThat(secondPage.getBody()
                .path("content").get(0)
                .path("id").asLong())
                .isEqualTo(secondAnimalId);
    }

    // TEST 13: Declarative pagination validation

    @Test
    void shouldReturnFieldErrorsForInvalidPagination() {

        assertPaginationError(
                FARMERS + "?page=-1",
                "page");

        assertPaginationError(
                FARMERS + "?size=0",
                "size");

        assertPaginationError(
                FARMERS + "?size=101",
                "size");

        assertPaginationError(
                ANIMALS + "?page=-1",
                "page");

        assertPaginationError(
                ANIMALS + "?size=0",
                "size");

        assertPaginationError(
                ANIMALS + "?size=101",
                "size");
    }

    // TEST 14: HTTP 405 response and Allow header

    @Test
    void shouldReturnSupportedMethodsForInvalidHttpMethod() {

        ResponseEntity<JsonNode> response =
                restTemplate.exchange(
                        FARMERS,
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);

        assertThat(response.getHeaders().getAllow())
                .contains(HttpMethod.GET, HttpMethod.POST);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.path("status").asInt())
                .isEqualTo(405);

        assertThat(body.path("error").asText())
                .isEqualTo("Method Not Allowed");

        assertThat(body.path("message").asText())
                .contains("DELETE")
                .contains("Supported methods")
                .contains("GET")
                .contains("POST");

        assertThat(body.path("path").asText())
                .isEqualTo(FARMERS);

        assertThat(body.hasNonNull("timestamp"))
                .isTrue();

        assertThat(body.has("fieldErrors"))
                .isFalse();

        assertThat(body.has("trace"))
                .isFalse();
    }

    // TEST 15: Unsupported content type

    @Test
    void shouldRejectUnsupportedContentType() {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.TEXT_PLAIN);

        HttpEntity<String> request =
                new HttpEntity<>(
                        "Invalid request body",
                        headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        FARMERS,
                        request,
                        String.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);

        assertThat(farmerRepository.count())
                .isZero();
    }

    // TEST 16: Unsupported Accept header

    @Test
    void shouldRejectUnsupportedAcceptHeader() {

        HttpHeaders headers = new HttpHeaders();

        headers.setAccept(
                java.util.List.of(
                        MediaType.APPLICATION_XML));

        ResponseEntity<String> response =
                restTemplate.exchange(
                        FARMERS,
                        HttpMethod.GET,
                        new HttpEntity<Void>(headers),
                        String.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_ACCEPTABLE);
    }

    // Helper: Create farmer using real HTTP request

    private Long createFarmer(String mobile) {

        FarmerRequest request = new FarmerRequest(
                "Integration Farmer",
                mobile,
                "Test Village");

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        FARMERS,
                        jsonEntity(request),
                        JsonNode.class);

        return extractCreatedId(response);
    }

    // Helper: Create animal using real HTTP request

    private Long createAnimal(
            Long farmerId,
            String tagNumber,
            Species species) {

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        ANIMALS,
                        jsonEntity(animalRequest(
                                farmerId,
                                tagNumber,
                                species)),
                        JsonNode.class);

        return extractCreatedId(response);
    }

    // Helper: Build animal request

    private AnimalRequest animalRequest(
            Long farmerId,
            String tagNumber,
            Species species) {

        return new AnimalRequest(
                tagNumber,
                species,
                "Test Breed",
                Gender.FEMALE,
                LocalDate.now().minusYears(3),
                farmerId);
    }

    // Helper: Create vaccination using HTTP

    private Long createVaccination(
            Long animalId,
            String vaccineName,
            LocalDate date) {

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        vaccinationPath(animalId),
                        jsonEntity(vaccinationRequest(
                                vaccineName,
                                date)),
                        JsonNode.class);

        return extractCreatedId(response);
    }

    // Helper: Build vaccination request

    private VaccinationRequest vaccinationRequest(
            String vaccineName,
            LocalDate date) {

        return new VaccinationRequest(
                vaccineName,
                date,
                date.plusMonths(6),
                "Dr. Integration");
    }

    // Helper: Change farmer status using PATCH

    private ResponseEntity<JsonNode> changeFarmerStatus(
            Long farmerId,
            FarmerStatus status) {

        return restTemplate.exchange(
                FARMERS + "/" + farmerId + "/status",
                HttpMethod.PATCH,
                jsonEntity(Map.of("status", status.name())),
                JsonNode.class);
    }

    // Helper: Verify pagination error structure

    private void assertPaginationError(
            String url,
            String expectedField) {

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        url,
                        JsonNode.class);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.path("status").asInt())
                .isEqualTo(400);

        assertThat(body.path("message").asText())
                .isEqualTo("Validation failed");

        assertThat(body.hasNonNull("timestamp"))
                .isTrue();

        JsonNode fieldErrors = body.path("fieldErrors");

        assertThat(fieldErrors.isArray()).isTrue();
        assertThat(fieldErrors.size()).isEqualTo(1);

        assertThat(fieldErrors.get(0)
                .path("field").asText())
                .isEqualTo(expectedField);

        assertThat(fieldErrors.get(0)
                .path("message").asText())
                .isNotBlank();

        assertThat(body.has("trace")).isFalse();
    }

    // Helper: Extract ID from HTTP 201 response

    private Long extractCreatedId(
            ResponseEntity<JsonNode> response) {

        assertThat(response.getStatusCode())
                .as("Response body: %s", response.getBody())
                .isEqualTo(HttpStatus.CREATED);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.path("id").isIntegralNumber())
                .isTrue();

        return body.path("id").asLong();
    }

    // Helper: Build JSON HTTP request

    private <T> HttpEntity<T> jsonEntity(T body) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON);

        return new HttpEntity<>(body, headers);
    }

    // Helper: Build vaccination endpoint path

    private String vaccinationPath(Long animalId) {

        return ANIMALS + "/" + animalId + "/vaccinations";
    }
}
