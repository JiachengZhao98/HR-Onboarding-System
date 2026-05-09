package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.domain.request.UpdateAppStatusRequest;
import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import com.beaconfire.applicationservice.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
@Tag(name = "Application Management", description = "Endpoints for managing application statuses")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @PostMapping("/onboarding/{employeeId}")
    @Operation(summary = "Submit onboarding application", description = "Submits application of type ONBOARDING")
    public ApplicationWorkflow submitOnboarding(@PathVariable String employeeId) {
        return applicationService.saveOnboardingApplication(employeeId);
    }

    @PostMapping("/opt/{employeeId}")
    @Operation(summary = "Submit opt application", description = "Submits application of type OPT_STEM")
    public ApplicationWorkflow submitOpt(@PathVariable String employeeId) {
        return applicationService.saveOptApplication(employeeId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID", description = "Gets application details by its ID")
    public ApplicationWorkflow getApplication(@PathVariable Long id) {
        return applicationService.getApplication(id);
    }

    @GetMapping("/onboarding/{employeeId}")
    @Operation(summary = "Get onboarding application by employee ID", description = "Get application type of ONBOARDING with employee ID")
    public ResponseEntity<ApplicationWorkflow> getOnboardingApplication(@PathVariable String employeeId) {
        ApplicationWorkflow application = applicationService.getApplicationByEmployeeId(employeeId, "ONBOARDING");
        return ResponseEntity.ok(application);
    }

    @GetMapping("/opt/{employeeId}")
    @Operation(summary = "Get opt application by employee ID", description = "Get application type of OPT with employee ID")
    public ResponseEntity<ApplicationWorkflow> getOptApplication(@PathVariable String employeeId) {
        ApplicationWorkflow application = applicationService.getApplicationByEmployeeId(employeeId, "OPT_STEM");
        return ResponseEntity.ok(application);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('HR')")
    @Operation(summary = "Get all applications (HR Only)", description = "Gets all applications' details")
    public List<ApplicationWorkflow> getAllApplications() {
        return applicationService.getAllApplications();
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update application by ID to pending", description = "Resubmit application by ID and change status to PENDING")
    public ApplicationWorkflow updateApplicationToPending(@PathVariable Long id) {
        return applicationService.updateApplication(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('HR')")
    @Operation(summary = "Update application status by ID (HR Only)", description = "Updates application status by ID, with optional comment")
    public ResponseEntity<ApplicationWorkflow> updateApplicationStatus(@PathVariable Long id, @RequestBody UpdateAppStatusRequest updateAppStatusRequest) {
        ApplicationWorkflow updatedApp = applicationService.updateStatus(id, updateAppStatusRequest);
        return ResponseEntity.ok(updatedApp);
    }
}
