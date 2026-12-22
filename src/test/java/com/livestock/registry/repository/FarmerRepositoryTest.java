
package com.livestock.registry.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.FarmerStatus;

@DataJpaTest
class FarmerRepositoryTest {

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private TestEntityManager entityManager;

    // TEST 1: Save and retrieve farmer

    @Test
    void shouldSaveAndRetrieveFarmer() {

        Farmer farmer = new Farmer();

        farmer.setName("Test Farmer");
        farmer.setMobile("9000000001");
        farmer.setVillage("Test Village");

        Farmer savedFarmer =
                farmerRepository.saveAndFlush(farmer);

        Long farmerId = savedFarmer.getId();

        entityManager.clear();

        Farmer retrievedFarmer = farmerRepository
                .findById(farmerId)
                .orElseThrow();

        assertThat(retrievedFarmer.getId())
                .isNotNull();

        assertThat(retrievedFarmer.getName())
                .isEqualTo("Test Farmer");

        assertThat(retrievedFarmer.getMobile())
                .isEqualTo("9000000001");

        assertThat(retrievedFarmer.getVillage())
                .isEqualTo("Test Village");

        assertThat(retrievedFarmer.getStatus())
                .isEqualTo(FarmerStatus.ACTIVE);

        assertThat(retrievedFarmer.getCreatedAt())
                .isNotNull();
    }

    // TEST 2: Detect existing mobile number

    @Test
    void shouldReturnTrueForExistingMobile() {

        saveFarmer(
                "Test Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        boolean exists = farmerRepository
                .existsByMobile("9000000001");

        assertThat(exists).isTrue();
    }

    // TEST 3: Detect nonexistent mobile number

    @Test
    void shouldReturnFalseForNonexistentMobile() {

        boolean exists = farmerRepository
                .existsByMobile("9000000099");

        assertThat(exists).isFalse();
    }

    // TEST 4: Exclude current farmer during update

    @Test
    void shouldExcludeCurrentFarmerFromMobileCheck() {

        Farmer farmer = saveFarmer(
                "Test Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        boolean exists = farmerRepository
                .existsByMobileAndIdNot(
                        "9000000001",
                        farmer.getId());

        assertThat(exists).isFalse();
    }

    // TEST 5: Detect mobile belonging to another farmer

    @Test
    void shouldDetectMobileBelongingToAnotherFarmer() {

        Farmer firstFarmer = saveFarmer(
                "First Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        saveFarmer(
                "Second Farmer",
                "9000000002",
                FarmerStatus.ACTIVE);

        boolean exists = farmerRepository
                .existsByMobileAndIdNot(
                        "9000000002",
                        firstFarmer.getId());

        assertThat(exists).isTrue();
    }

    // TEST 6: Filter farmers by status

    @Test
    void shouldFindFarmersByStatus() {

        saveFarmer(
                "First Active Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        saveFarmer(
                "Inactive Farmer",
                "9000000002",
                FarmerStatus.INACTIVE);

        saveFarmer(
                "Second Active Farmer",
                "9000000003",
                FarmerStatus.ACTIVE);

        Page<Farmer> activeFarmers =
                farmerRepository.findByStatus(
                        FarmerStatus.ACTIVE,
                        PageRequest.of(0, 10));

        assertThat(activeFarmers.getTotalElements())
                .isEqualTo(2);

        assertThat(activeFarmers.getContent())
                .hasSize(2)
                .allMatch(farmer ->
                        farmer.getStatus()
                                == FarmerStatus.ACTIVE);

        Page<Farmer> inactiveFarmers =
                farmerRepository.findByStatus(
                        FarmerStatus.INACTIVE,
                        PageRequest.of(0, 10));

        assertThat(inactiveFarmers.getTotalElements())
                .isEqualTo(1);

        assertThat(inactiveFarmers.getContent())
                .extracting(Farmer::getMobile)
                .containsExactly("9000000002");
    }

    // TEST 7: Verify database-level pagination

    @Test
    void shouldPaginateFarmersByStatus() {

        saveFarmer(
                "First Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        saveFarmer(
                "Second Farmer",
                "9000000002",
                FarmerStatus.ACTIVE);

        saveFarmer(
                "Third Farmer",
                "9000000003",
                FarmerStatus.ACTIVE);

        saveFarmer(
                "Inactive Farmer",
                "9000000004",
                FarmerStatus.INACTIVE);

        Page<Farmer> firstPage =
                farmerRepository.findByStatus(
                        FarmerStatus.ACTIVE,
                        PageRequest.of(
                                0, 2,
                                Sort.by("id").ascending()));

        assertThat(firstPage.getContent())
                .hasSize(2)
                .extracting(Farmer::getMobile)
                .containsExactly(
                        "9000000001",
                        "9000000002");

        assertThat(firstPage.getTotalElements())
                .isEqualTo(3);

        assertThat(firstPage.getTotalPages())
                .isEqualTo(2);

        assertThat(firstPage.isFirst()).isTrue();
        assertThat(firstPage.isLast()).isFalse();

        Page<Farmer> secondPage =
                farmerRepository.findByStatus(
                        FarmerStatus.ACTIVE,
                        PageRequest.of(
                                1, 2,
                                Sort.by("id").ascending()));

        assertThat(secondPage.getContent())
                .hasSize(1)
                .extracting(Farmer::getMobile)
                .containsExactly("9000000003");

        assertThat(secondPage.isLast()).isTrue();
    }

    // TEST 8: Enforce unique mobile database constraint

    @Test
    void shouldRejectDuplicateMobileAtDatabaseLevel() {

        saveFarmer(
                "First Farmer",
                "9000000001",
                FarmerStatus.ACTIVE);

        Farmer duplicateFarmer = new Farmer();

        duplicateFarmer.setName("Duplicate Farmer");
        duplicateFarmer.setMobile("9000000001");
        duplicateFarmer.setVillage("Test Village");
        duplicateFarmer.setStatus(FarmerStatus.ACTIVE);

        assertThatThrownBy(() ->
                farmerRepository.saveAndFlush(
                        duplicateFarmer))
                .isInstanceOf(
                        DataIntegrityViolationException.class);
    }

    // Helper method for creating independent test data

    private Farmer saveFarmer(
            String name,
            String mobile,
            FarmerStatus status) {

        Farmer farmer = new Farmer();

        farmer.setName(name);
        farmer.setMobile(mobile);
        farmer.setVillage("Test Village");
        farmer.setStatus(status);

        return farmerRepository.saveAndFlush(farmer);
    }
}
