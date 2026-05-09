package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.domain.request.UpdateAppStatusRequest;
import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import com.beaconfire.applicationservice.repository.ApplicationRepository;
import com.beaconfire.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @InjectMocks
    private ApplicationService applicationService;

    private ApplicationWorkflow application;

    @BeforeEach
    void setUp() {
        application = new ApplicationWorkflow();
        application.setId(1L);
        application.setEmployeeId("emp123");
        application.setApplicationType("ONBOARDING");
        application.setStatus("OPEN");
    }

    @Test
    void testSaveOnboardingApplication() {
        when(applicationRepository.save(any(ApplicationWorkflow.class))).thenReturn(application);

        ApplicationWorkflow result = applicationService.saveOnboardingApplication("emp123");

        assertNotNull(result);
        assertEquals("emp123", result.getEmployeeId());
        assertEquals("ONBOARDING", result.getApplicationType());
        assertEquals("OPEN", result.getStatus());
        verify(applicationRepository, times(1)).save(any(ApplicationWorkflow.class));
    }

    @Test
    void testSaveOptApplication() {
        application.setApplicationType("OPT_STEM");
        when(applicationRepository.save(any(ApplicationWorkflow.class))).thenReturn(application);

        ApplicationWorkflow result = applicationService.saveOptApplication("emp123");

        assertNotNull(result);
        assertEquals("emp123", result.getEmployeeId());
        assertEquals("OPT_STEM", result.getApplicationType());
        assertEquals("OPEN", result.getStatus());
        verify(applicationRepository, times(1)).save(any(ApplicationWorkflow.class));
    }

    @Test
    void testGetApplication() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

        ApplicationWorkflow result = applicationService.getApplication(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(applicationRepository, times(1)).findById(1L);
    }

    @Test
    void testGetApplicationByEmployeeId() {
        when(applicationRepository.findByEmployeeIdAndApplicationType("emp123", "ONBOARDING"))
                .thenReturn(Optional.of(application));

        ApplicationWorkflow result = applicationService.getApplicationByEmployeeId("emp123", "ONBOARDING");

        assertNotNull(result);
        assertEquals("emp123", result.getEmployeeId());
        assertEquals("ONBOARDING", result.getApplicationType());
    }

    @Test
    void testGetApplicationByEmployeeId_NotFound() {
        when(applicationRepository.findByEmployeeIdAndApplicationType("emp123", "ONBOARDING"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                applicationService.getApplicationByEmployeeId("emp123", "ONBOARDING"));
    }

    @Test
    void testGetAllApplications() {
        when(applicationRepository.findAll()).thenReturn(Arrays.asList(application));

        List<ApplicationWorkflow> result = applicationService.getAllApplications();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(applicationRepository, times(1)).findAll();
    }

    @Test
    void testUpdateApplication() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(ApplicationWorkflow.class))).thenReturn(application);

        ApplicationWorkflow result = applicationService.updateApplication(1L);

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getLastModificationDate());
    }

    @Test
    void testUpdateApplication_NotFound() {
        when(applicationRepository.findById(1L)).thenReturn(Optional.empty());

        ApplicationWorkflow result = applicationService.updateApplication(1L);

        assertNull(result);
    }

    @Test
    void testUpdateStatus() {
        UpdateAppStatusRequest request = new UpdateAppStatusRequest();
        request.setStatus("APPROVED");
        request.setComment("Approved by admin");

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(any(ApplicationWorkflow.class))).thenReturn(application);

        ApplicationWorkflow result = applicationService.updateStatus(1L, request);

        assertNotNull(result);
        assertEquals("APPROVED", result.getStatus());
        assertEquals("Approved by admin", result.getComment());
        assertNotNull(result.getLastModificationDate());
    }

    @Test
    void testUpdateStatus_NotFound() {
        UpdateAppStatusRequest request = new UpdateAppStatusRequest();
        request.setStatus("APPROVED");
        request.setComment("Approved by admin");

        when(applicationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                applicationService.updateStatus(1L, request));
    }
}
