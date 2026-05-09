package com.beaconfire.applicationservice.repository;

import com.beaconfire.applicationservice.entity.DigitalDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<DigitalDocument, Long> {
    List<DigitalDocument> findByType(String type);
}
