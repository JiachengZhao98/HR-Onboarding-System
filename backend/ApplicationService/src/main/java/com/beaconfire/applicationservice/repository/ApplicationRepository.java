package com.beaconfire.applicationservice.repository;

import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<ApplicationWorkflow, Long> {
    Optional<ApplicationWorkflow> findByEmployeeIdAndApplicationType(String employeeId, String applicationType);
}
