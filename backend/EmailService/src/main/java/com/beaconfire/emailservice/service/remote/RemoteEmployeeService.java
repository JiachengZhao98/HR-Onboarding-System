package com.beaconfire.emailservice.service.remote;

import com.beaconfire.emailservice.model.employeeService.Employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("employee-service")
public interface RemoteEmployeeService {

    @GetMapping("/employees/hr/{id}")
    Employee getEmployeeById(@PathVariable String id);

}
