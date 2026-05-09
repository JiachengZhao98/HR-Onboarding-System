package com.beaconfire.housingservice.service;

import com.beaconfire.housingservice.entity.employee.Employee;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

@FeignClient("employee-service")
public interface RemoteEmployeeService {

    @GetMapping("/employees/byHouseId/{houseId}")
    List<Employee> getEmployeesByHouseId(@RequestHeader("Authorization") String token, @PathVariable String houseId);



}
