package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.domain.request.UpdateAppStatusRequest;
import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import com.beaconfire.applicationservice.repository.ApplicationRepository;
import com.beaconfire.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    public ApplicationWorkflow saveOnboardingApplication(String employeeId) {
        ApplicationWorkflow application = new ApplicationWorkflow();
        application.setEmployeeId(employeeId);
        application.setApplicationType("ONBOARDING");
        application.setStatus("OPEN");
        return applicationRepository.save(application);
    }

    public ApplicationWorkflow saveOptApplication(String employeeId) {
        ApplicationWorkflow application = new ApplicationWorkflow();
        application.setEmployeeId(employeeId);
        application.setApplicationType("OPT_STEM");
        application.setStatus("OPEN");
        return applicationRepository.save(application);
    }

    public ApplicationWorkflow getApplication(Long id) {
        return applicationRepository.findById(id).orElse(null);
    }

    public ApplicationWorkflow getApplicationByEmployeeId(String employeeId, String type) {
        return applicationRepository.findByEmployeeIdAndApplicationType(employeeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("No " + type + " application found for employee ID: " + employeeId));
    }

    public List<ApplicationWorkflow> getAllApplications() {
        return applicationRepository.findAll();
    }

    public ApplicationWorkflow updateApplication(Long id) {
        return applicationRepository.findById(id).map(application -> {
            application.setLastModificationDate(LocalDateTime.now());
            application.setStatus("PENDING");
            return applicationRepository.save(application);
        }).orElse(null);
    }

    public ApplicationWorkflow updateStatus(Long id, UpdateAppStatusRequest updateAppStatusRequest) {
        ApplicationWorkflow application = applicationRepository.findById(id).orElse(null);
        if (application == null) {
            throw new ResourceNotFoundException("No application found for ID: " + id);
        }
        application.setStatus(updateAppStatusRequest.getStatus());
        application.setComment(updateAppStatusRequest.getComment());
        application.setLastModificationDate(LocalDateTime.now());
        return applicationRepository.save(application);
    }
}
