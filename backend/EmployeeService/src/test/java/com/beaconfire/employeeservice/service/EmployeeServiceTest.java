package com.beaconfire.employeeservice.service;

import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.model.PersonalDocument;
import com.beaconfire.employeeservice.repository.EmployeeRepository;
import com.beaconfire.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private S3Service s3Service;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    public void setup() {
        employee = new Employee();
        employee.setId("emp1");
        employee.setUserId("user1");
        employee.setPersonalDocuments(new ArrayList<>());
    }

    @Test
    public void testCreateEmployee() {
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        Employee result = employeeService.createEmployee(employee);
        assertEquals(employee, result);
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    public void testGetEmployeeById_Found() {
        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        Employee result = employeeService.getEmployeeById("emp1");
        assertNotNull(result);
        assertEquals("emp1", result.getId());
    }

    @Test
    public void testGetEmployeeById_NotFound() {
        when(employeeRepository.findById("nonexistent")).thenReturn(Optional.empty());
        Employee result = employeeService.getEmployeeById("nonexistent");
        assertNull(result);
    }

    @Test
    public void testGetEmployeeByUserId_Found() {
        when(employeeRepository.findByUserId("user1")).thenReturn(Optional.of(employee));
        Employee result = employeeService.getEmployeeByUserId("user1");
        assertNotNull(result);
        assertEquals("user1", result.getUserId());
    }

    @Test
    public void testGetEmployeeByUserId_NotFound() {
        when(employeeRepository.findByUserId("nonexistent")).thenReturn(Optional.empty());
        Employee result = employeeService.getEmployeeByUserId("nonexistent");
        assertNull(result);
    }

    @Test
    public void testUpdateEmployee_Success() {
        Employee updatedEmployee = new Employee();
        updatedEmployee.setFirstName("John");
        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        Employee result = employeeService.updateEmployee("emp1", updatedEmployee);
        assertEquals(updatedEmployee, result);
        assertEquals("emp1", updatedEmployee.getId());
    }

    @Test
    public void testUpdateEmployee_NotFound() {
        Employee updatedEmployee = new Employee();
        when(employeeRepository.findById("nonexistent")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeeService.updateEmployee("nonexistent", updatedEmployee));
    }

    @Test
    public void testGetEmployeeDocuments_EmployeeExists() {
        List<PersonalDocument> docs = new ArrayList<>();
        docs.add(new PersonalDocument("doc1", "path", "title", "comment", new Date()));
        employee.setPersonalDocuments(docs);
        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));

        Object result = employeeService.getEmployeeDocuments("emp1");
        assertEquals(docs, result);
    }

    @Test
    public void testGetEmployeeDocuments_EmployeeNotFound() {
        when(employeeRepository.findById("nonexistent")).thenReturn(Optional.empty());
        Object result = employeeService.getEmployeeDocuments("nonexistent");
        assertNull(result);
    }

    @Test
    public void testGetAllEmployees() {
        List<Employee> employees = Collections.singletonList(employee);
        when(employeeRepository.findAll()).thenReturn(employees);
        List<Employee> result = employeeService.getAllEmployees();
        assertEquals(1, result.size());
        assertEquals(employee, result.get(0));
    }

    @Test
    public void testGetAllEmployeesPaginated() {
        List<Employee> employees = Collections.singletonList(employee);
        Page<Employee> page = new PageImpl<>(employees);
        when(employeeRepository.findAll(any(Pageable.class))).thenReturn(page);
        Page<Employee> result = employeeService.getAllEmployeesPaginated(0, 10);
        assertEquals(1, result.getContent().size());
        assertEquals(employee, result.getContent().get(0));
    }

    @Test
    public void testUploadPersonalDocument() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("document.txt");
        when(file.getBytes()).thenReturn("file content".getBytes());
        when(s3Service.uploadFile(eq(file), anyString())).thenReturn("http://s3.url/document.txt");

        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.uploadPersonalDocument("emp1", file, "Document Title");
        assertNotNull(result.getPersonalDocuments());
        assertFalse(result.getPersonalDocuments().isEmpty());
        PersonalDocument doc = result.getPersonalDocuments().get(0);
        assertEquals("Document Title", doc.getTitle());
        assertEquals("http://s3.url/document.txt", doc.getPath());
    }

    @Test
    public void testUploadPersonalDocuments() throws IOException {
        MultipartFile file1 = mock(MultipartFile.class);
        MultipartFile file2 = mock(MultipartFile.class);
        when(file1.getOriginalFilename()).thenReturn("doc1.txt");
        when(file2.getOriginalFilename()).thenReturn("doc2.txt");
        when(file1.getBytes()).thenReturn("content1".getBytes());
        when(file2.getBytes()).thenReturn("content2".getBytes());
        when(s3Service.uploadFile(eq(file1), anyString())).thenReturn("http://s3.url/doc1.txt");
        when(s3Service.uploadFile(eq(file2), anyString())).thenReturn("http://s3.url/doc2.txt");

        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MultipartFile[] files = new MultipartFile[]{file1, file2};
        Employee result = employeeService.uploadPersonalDocuments("emp1", files, "MultiDoc Title");
        assertNotNull(result.getPersonalDocuments());
        assertEquals(2, result.getPersonalDocuments().size());
        PersonalDocument doc1 = result.getPersonalDocuments().get(0);
        PersonalDocument doc2 = result.getPersonalDocuments().get(1);
        assertEquals("MultiDoc Title", doc1.getTitle());
        assertEquals("http://s3.url/doc1.txt", doc1.getPath());
        assertEquals("MultiDoc Title", doc2.getTitle());
        assertEquals("http://s3.url/doc2.txt", doc2.getPath());
    }

    @Test
    public void testDownloadPersonalDocument_Success() {
        PersonalDocument doc = new PersonalDocument("doc1", "path", "title", "comment", new Date());
        employee.getPersonalDocuments().add(doc);
        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        S3Object s3Object = new S3Object();
        s3Object.setObjectContent(new S3ObjectInputStream(
                new java.io.ByteArrayInputStream("dummy content".getBytes()), null));
        when(s3Service.downloadFile("doc1")).thenReturn(s3Object);

        S3Object result = employeeService.downloadPersonalDocument("emp1", "doc1");
        assertNotNull(result);
    }

    @Test
    public void testDownloadPersonalDocument_EmployeeOrDocNotFound() {
        when(employeeRepository.findById("nonexistent")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeeService.downloadPersonalDocument("nonexistent", "doc1"));
    }

    @Test
    public void testUpdatePersonalDocumentComment() {
        PersonalDocument doc = new PersonalDocument("doc1", "path", "title", "old comment", new Date());
        employee.getPersonalDocuments().add(doc);
        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.updatePersonalDocumentComment("emp1", "doc1", "new comment");
        assertEquals("new comment", result.getPersonalDocuments().get(0).getComment());
    }

    @Test
    public void testSearchEmployees() {
        Employee e1 = new Employee();
        e1.setFirstName("John");
        e1.setLastName("Doe");
        e1.setPreferredName("Johnny");
        Employee e2 = new Employee();
        e2.setFirstName("Jane");
        e2.setLastName("Smith");
        when(employeeRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        List<Employee> result = employeeService.searchEmployees("john");
        assertEquals(1, result.size());
        assertEquals("John", result.get(0).getFirstName());
    }

    @Test
    public void testGetEmployeesByHouseId() {
        Employee e1 = new Employee();
        e1.setHouseId("house1");
        Employee e2 = new Employee();
        e2.setHouseId("house2");
        when(employeeRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        List<Employee> result = employeeService.getEmployeesByHouseId("house1");
        assertEquals(1, result.size());
        assertEquals("house1", result.get(0).getHouseId());
    }

    @Test
    public void testAddAvatar_Success() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/png");
        when(file.getOriginalFilename()).thenReturn("avatar.png");
        when(file.getBytes()).thenReturn("avatar content".getBytes());

        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(s3Service.uploadFile(eq(file), anyString())).thenReturn("http://s3.url/avatar.png");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.addAvatar("emp1", file);
        assertEquals("http://s3.url/avatar.png", result.getAvatar());
    }

    @Test
    public void testAddAvatar_InvalidContentType() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("text/plain");

        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        assertThrows(IllegalArgumentException.class, () -> employeeService.addAvatar("emp1", file));
    }

    @Test
    public void testUpdateAvatar_Success() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("newAvatar.png");
        when(file.getBytes()).thenReturn("new avatar content".getBytes());

        when(employeeRepository.findById("emp1")).thenReturn(Optional.of(employee));
        when(s3Service.uploadFile(eq(file), anyString())).thenReturn("http://s3.url/newAvatar.png");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.updateAvatar("emp1", file);
        assertEquals("http://s3.url/newAvatar.png", result.getAvatar());
    }

    @Test
    public void testUpdateAvatar_EmployeeNotFound() {
        MultipartFile file = mock(MultipartFile.class);
        when(employeeRepository.findById("nonexistent")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> employeeService.updateAvatar("nonexistent", file));
    }
}