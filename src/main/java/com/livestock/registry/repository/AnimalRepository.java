
package com.livestock.registry.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.livestock.registry.entity.Animal;
import com.livestock.registry.enums.AnimalStatus;

@Repository
public interface AnimalRepository extends
        JpaRepository<Animal, Long>,
        JpaSpecificationExecutor<Animal> {

    boolean existsByTagNumber(String tagNumber);

    boolean existsByFarmerIdAndStatus(
            Long farmerId, AnimalStatus status);
}
