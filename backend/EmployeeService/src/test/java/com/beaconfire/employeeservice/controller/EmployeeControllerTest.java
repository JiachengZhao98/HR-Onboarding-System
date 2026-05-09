package com.beaconfire.employeeservice.controller;

import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee employee;

    @BeforeEach
    public void setup() {
        employee = new Employee();
        employee.setId("emp1");
        employee.setUserId("user1");
    }

    @Test
    public void testGetEmployeeByUserId() {
        when(employeeService.getEmployeeByUserId("user1")).thenReturn(employee);
        Employee result = employeeController.getEmployeeByUserId("user1");
        assertEquals(employee, result);
    }

    @Test
    public void testCreateEmployee() {
        when(employeeService.createEmployee(any(Employee.class))).thenReturn(employee);
        Employee result = employeeController.createEmployee(employee);
        assertEquals(employee, result);
    }

    @Test
    public void testGetEmployee() {
        when(employeeService.getEmployeeById("emp1")).thenReturn(employee);
        Employee result = employeeController.getEmployee("emp1");
        assertEquals(employee, result);
    }

    @Test
    public void testUpdateEmployee() {
        when(employeeService.updateEmployee(eq("emp1"), any(Employee.class))).thenReturn(employee);
        Employee result = employeeController.updateEmployee("emp1", employee);
        assertEquals(employee, result);
    }

    @Test
    public void testGetEmployeeDocuments() {
        List<Object> docs = new ArrayList<>();
        when(employeeService.getEmployeeDocuments("emp1")).thenReturn(docs);
        Object result = employeeController.getEmployeeDocuments("emp1");
        assertEquals(docs, result);
    }

    @Test
    public void testUploadDocument() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("doc.txt");
        when(employeeService.uploadPersonalDocument(eq("emp1"), eq(file), eq("Title"))).thenReturn(employee);

        Employee result = employeeController.uploadDocument("emp1", file, "Title");
        assertEquals(employee, result);
    }

    @Test
    public void testUploadDocuments() throws IOException {
        MultipartFile file1 = mock(MultipartFile.class);
        MultipartFile file2 = mock(MultipartFile.class);
        MultipartFile[] files = new MultipartFile[]{file1, file2};
        when(employeeService.uploadPersonalDocuments(eq("emp1"), eq(files), eq("Title"))).thenReturn(employee);

        Employee result = employeeController.uploadDocuments("emp1", files, "Title");
        assertEquals(employee, result);
    }

    @Test
    public void testDownloadDocument() throws IOException {
        byte[] contentBytes = "file content".getBytes();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(contentBytes);
        S3Object s3Object = new S3Object();
        s3Object.setObjectContent(new S3ObjectInputStream(inputStream, null));

        when(employeeService.downloadPersonalDocument("emp1", "doc1.txt")).thenReturn(s3Object);

        ResponseEntity<byte[]> response = employeeController.downloadDocument("emp1", "doc1.txt");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        HttpHeaders headers = response.getHeaders();
        MediaType contentType = headers.getContentType();
        // The controller sets the content type to APPLICATION_PDF if the extension is "pdf", otherwise OCTET_STREAM.
        assert contentType != null;
        assertTrue(contentType.equals(MediaType.APPLICATION_OCTET_STREAM) || contentType.equals(MediaType.APPLICATION_PDF));
    }

    @Test
    public void testGetEmployeesByHouseId() {
        List<Employee> list = new ArrayList<>();
        list.add(employee);
        when(employeeService.getEmployeesByHouseId("house1")).thenReturn(list);
        List<Employee> result = employeeController.getEmployeesByHouseId("house1");
        assertEquals(1, result.size());
        assertEquals(employee, result.get(0));
    }

    @Test
    public void testAddAvatar() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(employeeService.addAvatar("emp1", file)).thenReturn(employee);
        ResponseEntity<Employee> response = employeeController.addAvatar("emp1", file);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employee, response.getBody());
    }

    @Test
    public void testUpdateAvatar() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(employeeService.updateAvatar("emp1", file)).thenReturn(employee);
        ResponseEntity<Employee> response = employeeController.updateAvatar("emp1", file);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employee, response.getBody());
    }
}