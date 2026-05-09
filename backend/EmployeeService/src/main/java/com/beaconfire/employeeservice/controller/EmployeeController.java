package com.beaconfire.employeeservice.controller;

import com.amazonaws.services.s3.model.S3Object;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.io.IOUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/employees")
@PreAuthorize("hasAuthority('EMPLOYEE')")
@Tag(name = "Employee Service", description = "Employee service endpoints")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Operation(summary = "Get employee by userId", description = "Returns employee details for the given userId")
    @GetMapping("/byUserId/{userId}")
    public Employee getEmployeeByUserId(@PathVariable @Parameter(description = "User ID") String userId) {
        return employeeService.getEmployeeByUserId(userId);
    }

    @Operation(summary = "Create employee", description = "Creates a new employee")
    @PostMapping
    public Employee createEmployee(@RequestBody @Parameter(description = "Employee object", required = true, schema = @Schema(implementation = Employee.class)) Employee employee) {
        return employeeService.createEmployee(employee);
    }

    @Operation(summary = "Get employee by ID", description = "Returns employee details for the given employee ID")
    @GetMapping("/{id}")
    public Employee getEmployee(@PathVariable @Parameter(description = "Employee ID") String id) {
        return employeeService.getEmployeeById(id);
    }

    @Operation(summary = "Update employee", description = "Updates an existing employee")
    @PutMapping("/{id}")
    public Employee updateEmployee(@PathVariable @Parameter(description = "Employee ID") String id,
                                   @RequestBody @Parameter(description = "Updated employee object", required = true, schema = @Schema(implementation = Employee.class)) Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    @Operation(summary = "Get employee documents", description = "Returns documents for the given employee")
    @GetMapping("/{id}/documents")
    public Object getEmployeeDocuments(@PathVariable @Parameter(description = "Employee ID") String id) {
        return employeeService.getEmployeeDocuments(id);
    }

    @Operation(summary = "Upload a document", description = "Uploads a single document for the employee")
    @PostMapping("/{id}/documents/upload")
    public Employee uploadDocument(@PathVariable @Parameter(description = "Employee ID") String id,
                                   @RequestParam("file") @Parameter(description = "File to be uploaded", required = true) MultipartFile file,
                                   @RequestParam("title") @Parameter(description = "Document title", required = true) String title) throws IOException {
        return employeeService.uploadPersonalDocument(id, file, title);
    }

    @Operation(summary = "Upload multiple documents", description = "Uploads multiple documents for the employee")
    @PostMapping("/{id}/documents/uploadMultiple")
    public Employee uploadDocuments(@PathVariable @Parameter(description = "Employee ID") String id,
                                    @RequestParam("files") @Parameter(description = "Files to be uploaded", required = true) MultipartFile[] files,
                                    @RequestParam("title") @Parameter(description = "Document title", required = true) String title) throws IOException {
        return employeeService.uploadPersonalDocuments(id, files, title);
    }

    @Operation(summary = "Download a document", description = "Downloads a document by document ID")
    @GetMapping("/{id}/documents/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable String id,
                                                   @RequestParam("documentId") String documentId) throws IOException {
        S3Object s3Object = employeeService.downloadPersonalDocument(id, documentId);
        byte[] content = IOUtils.toByteArray(s3Object.getObjectContent());

        // Optional: guess content type from extension:
        String extension = documentId.substring(documentId.lastIndexOf('.') + 1).toLowerCase();
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (extension.equals("pdf")) {
            mediaType = MediaType.APPLICATION_PDF;
        }
        // else if extension is "png" -> mediaType = MediaType.IMAGE_PNG, etc.

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

    @Operation(summary = "Get employees by house ID", description = "Returns employees assigned to the given house ID")
    @GetMapping("/byHouseId/{houseId}")
    public List<Employee> getEmployeesByHouseId(@PathVariable @Parameter(description = "House ID") String houseId) {
        return employeeService.getEmployeesByHouseId(houseId);
    }

    @Operation(summary = "Add avatar", description = "Uploads an avatar for the employee")
    @PostMapping("/{id}/avatar")
    public ResponseEntity<Employee> addAvatar(@PathVariable @Parameter(description = "Employee ID") String id,
                                              @RequestParam("file") @Parameter(description = "Avatar file", required = true) MultipartFile file) throws IOException {
        Employee updated = employeeService.addAvatar(id, file);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }

    @Operation(summary = "Update avatar", description = "Updates the employee's avatar")
    @PutMapping("/{id}/avatar")
    public ResponseEntity<Employee> updateAvatar(@PathVariable @Parameter(description = "Employee ID") String id,
                                                 @RequestParam("file") @Parameter(description = "New avatar file", required = true) MultipartFile file) throws IOException {
        Employee updated = employeeService.updateAvatar(id, file);
        return new ResponseEntity<>(updated, HttpStatus.OK);
    }
}