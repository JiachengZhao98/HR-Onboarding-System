package com.beaconfire.emailservice.model.applicationService;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationWorkflow {
    private Long id;
    private String employeeId; // MongoDB ObjectId is a String reference
    private LocalDateTime createDate = LocalDateTime.now();
    private LocalDateTime lastModificationDate;
    private String status; // PENDING, APPROVED, REJECTED
    private String comment;
    private String applicationType; // ONBOARDING, OPT_STEM
}
