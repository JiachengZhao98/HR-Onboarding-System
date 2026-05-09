package com.beaconfire.employeeservice.service;

import com.amazonaws.services.s3.model.S3Object;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.model.PersonalDocument;
import com.beaconfire.employeeservice.repository.EmployeeRepository;
import com.beaconfire.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final S3Service s3Service;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository, S3Service s3Service) {
        this.employeeRepository = employeeRepository;
        this.s3Service = s3Service;
    }

    public Employee createEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public Employee getEmployeeById(String id) {
        return employeeRepository.findById(id).orElse(null);
    }

    public Employee getEmployeeByUserId(String userId) {
        return employeeRepository.findByUserId(userId).orElse(null);
    }

    public Employee updateEmployee(String id, Employee updated) {
        Optional<Employee> optional = employeeRepository.findById(id);
        if (!optional.isPresent()) {
            throw new ResourceNotFoundException("Employee not found with id " + id);
        }
        updated.setId(id);
        return employeeRepository.save(updated);
    }

    public Object getEmployeeDocuments(String id) {
        Employee employee = getEmployeeById(id);
        return (employee != null) ? employee.getPersonalDocuments() : null;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Page<Employee> getAllEmployeesPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return employeeRepository.findAll(pageable);
    }

    public Employee uploadPersonalDocument(String employeeId, MultipartFile file, String title) throws IOException {
        Employee employee = getEmployeeById(employeeId);
        if (employee == null) {
            throw new ResourceNotFoundException("Employee not found with id " + employeeId);
        }
        String keyName = "employees/" + employeeId + "/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String fileUrl = s3Service.uploadFile(file, keyName);

        PersonalDocument doc = new PersonalDocument();
        doc.setId(keyName);
        doc.setTitle(title);
        doc.setPath(fileUrl);
        doc.setCreateDate(new Date());

        if (employee.getPersonalDocuments() == null) {
            employee.setPersonalDocuments(new ArrayList<>());
        }
        employee.getPersonalDocuments().add(doc);
        return employeeRepository.save(employee);
    }

    public Employee uploadPersonalDocuments(String employeeId, MultipartFile[] files, String title) throws IOException {
        Employee employee = getEmployeeById(employeeId);
        if (employee == null) {
            throw new ResourceNotFoundException("Employee not found with id " + employeeId);
        }
        if (employee.getPersonalDocuments() == null) {
            employee.setPersonalDocuments(new ArrayList<>());
        }
        for (MultipartFile file : files) {
            String keyName = "employees/" + employeeId + "/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
            String fileUrl = s3Service.uploadFile(file, keyName);
            PersonalDocument doc = new PersonalDocument();
            doc.setId(keyName);
            doc.setTitle(title);
            doc.setPath(fileUrl);
            doc.setCreateDate(new Date());
            employee.getPersonalDocuments().add(doc);
        }
        return employeeRepository.save(employee);
    }

    public S3Object downloadPersonalDocument(String employeeId, String documentId) {
        Employee employee = getEmployeeById(employeeId);
        if (employee == null || employee.getPersonalDocuments() == null) {
            throw new ResourceNotFoundException("Employee or documents not found");
        }
        boolean found = employee.getPersonalDocuments().stream().anyMatch(d -> documentId.equals(d.getId()));
        if (!found) {
            throw new ResourceNotFoundException("Document does not belong to employee");
        }
        return s3Service.downloadFile(documentId);
    }

    public Employee updatePersonalDocumentComment(String employeeId, String documentId, String comment) {
        Employee employee = getEmployeeById(employeeId);
        if (employee != null && employee.getPersonalDocuments() != null) {
            for (PersonalDocument doc : employee.getPersonalDocuments()) {
                if (documentId.equals(doc.getId())) {
                    doc.setComment(comment);
                    break;
                }
            }
            return employeeRepository.save(employee);
        }
        return null;
    }

    public List<Employee> searchEmployees(String keyword) {
        List<Employee> all = employeeRepository.findAll();
        keyword = keyword.toLowerCase();
        List<Employee> result = new ArrayList<>();
        for (Employee e : all) {
            String fullName = (e.getFirstName() + " " + e.getLastName()).toLowerCase();
            String preferred = (e.getPreferredName() != null) ? e.getPreferredName().toLowerCase() : "";
            if (fullName.contains(keyword) || preferred.contains(keyword)) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Employee> getEmployeesByHouseId(String houseId) {
        List<Employee> all = employeeRepository.findAll();
        List<Employee> result = new ArrayList<>();
        for (Employee e : all) {
            if (houseId.equals(e.getHouseId())) {
                result.add(e);
            }
        }
        return result;
    }


    public Employee addAvatar(String employeeId, MultipartFile file) throws IOException {
        Employee employee = getEmployeeById(employeeId);
        if (employee == null) {
            throw new ResourceNotFoundException("Employee not found with id " + employeeId);
        }

        // Check file content type to ensure it's an image
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image type");
        }

        // Build S3 key
        String keyName = "employees/" + employeeId + "/avatar/" + file.getOriginalFilename();
        // Upload to S3
        String fileUrl = s3Service.uploadFile(file, keyName);

        // Update employee avatar
        employee.setAvatar(fileUrl);
        return employeeRepository.save(employee);
    }

    public Employee updateAvatar(String employeeId, MultipartFile file) throws IOException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + employeeId));

        String keyName = "employees/" + employeeId + "/avatar/" + System.currentTimeMillis()
                + "_" + file.getOriginalFilename();

        String presignedUrl = s3Service.uploadFile(file, keyName);

        employee.setAvatar(presignedUrl);

        return employeeRepository.save(employee);
    }
}