
package com.livestock.registry.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.livestock.registry.entity.Farmer;
import com.livestock.registry.enums.FarmerStatus;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long> {

    boolean existsByMobile(String mobile);

    boolean existsByMobileAndIdNot(String mobile, Long id);

    Page<Farmer> findByStatus(
            FarmerStatus status, Pageable pageable);
}
