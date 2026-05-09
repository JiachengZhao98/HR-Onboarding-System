package com.beaconfire.emailservice.service.remote;

import com.beaconfire.emailservice.model.applicationService.ApplicationWorkflow;
import com.beaconfire.emailservice.model.employeeService.Employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("application-service")
public interface RemoteApplicationService {

    @GetMapping("/applications/{id}")
    ApplicationWorkflow getApplication(@PathVariable Long id);

}
