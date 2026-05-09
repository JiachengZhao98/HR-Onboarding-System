package com.beaconfire.employeeservice.controller;

import com.beaconfire.employeeservice.dto.DocumentCommentUpdate;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees/hr")
@PreAuthorize("hasAuthority('HR')")
@Tag(name = "Employee HR Controller", description = "Endpoints for HR to manage employee profiles and documents")
public class EmployeeHrController {

    private final EmployeeService employeeService;

    public EmployeeHrController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(summary = "Get all employees", description = "Returns a list of all employees")
    @GetMapping("")
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @Operation(summary = "Get paginated employees", description = "Returns a paginated list of employees")
    @GetMapping("/paginated")
    public Page<Employee> getAllEmployeesPaginated(
            @RequestParam @Parameter(description = "Page number (0-indexed)") int page,
            @RequestParam @Parameter(description = "Page size") int size) {
        return employeeService.getAllEmployeesPaginated(page, size);
    }

    @Operation(summary = "Get employee by ID", description = "Returns an employee for the given employee ID")
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable @Parameter(description = "Employee ID") String id) {
        return employeeService.getEmployeeById(id);
    }

    @Operation(summary = "Get employee documents", description = "Returns documents for the specified employee")
    @GetMapping("/{id}/documents")
    public Object getEmployeeDocuments(@PathVariable @Parameter(description = "Employee ID") String id) {
        return employeeService.getEmployeeDocuments(id);
    }

    @Operation(summary = "Update document comment", description = "Updates the comment of a specific document for an employee")
    @PatchMapping("/{id}/documents")
    public Employee updateDocumentComment(
            @PathVariable @Parameter(description = "Employee ID") String id,
            @RequestBody @Parameter(description = "Document comment update payload", required = true) DocumentCommentUpdate updateRequest) {
        return employeeService.updatePersonalDocumentComment(id, updateRequest.getDocumentId(), updateRequest.getComment());
    }

    @Operation(summary = "Search employees", description = "Searches employees by a keyword")
    @GetMapping("/search")
    public List<Employee> searchEmployees(
            @RequestParam("keyword") @Parameter(description = "Search keyword (e.g. part of the name)") String keyword) {
        return employeeService.searchEmployees(keyword);
    }

    @GetMapping("/house/{houseId}")
    public List<Employee> getEmployeesByHouseId(@PathVariable @Parameter(description = "House ID") String houseId) {
        return employeeService.getEmployeesByHouseId(houseId);
    }
}