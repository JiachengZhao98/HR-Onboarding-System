package com.beaconfire.employeeservice.controller;

import com.beaconfire.employeeservice.dto.DocumentCommentUpdate;
import com.beaconfire.employeeservice.model.Employee;
import com.beaconfire.employeeservice.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EmployeeHrControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeHrController employeeHrController;

    private Employee employee;

    @BeforeEach
    public void setup() {
        employee = new Employee();
        employee.setId("emp1");
    }

    @Test
    public void testGetAllEmployees() {
        List<Employee> list = Collections.singletonList(employee);
        when(employeeService.getAllEmployees()).thenReturn(list);
        List<Employee> result = employeeHrController.getAllEmployees();
        assertEquals(1, result.size());
        assertEquals(employee, result.get(0));
    }

    @Test
    public void testGetAllEmployeesPaginated() {
        Page<Employee> page = new PageImpl<>(Collections.singletonList(employee));
        when(employeeService.getAllEmployeesPaginated(0, 10)).thenReturn(page);
        Page<Employee> result = employeeHrController.getAllEmployeesPaginated(0, 10);
        assertEquals(1, result.getContent().size());
        assertEquals(employee, result.getContent().get(0));
    }

    @Test
    public void testGetEmployeeById() {
        when(employeeService.getEmployeeById("emp1")).thenReturn(employee);
        Employee result = employeeHrController.getEmployeeById("emp1");
        assertEquals(employee, result);
    }

    @Test
    public void testGetEmployeeDocuments() {
        Object docs = new ArrayList<>();
        when(employeeService.getEmployeeDocuments("emp1")).thenReturn(docs);
        Object result = employeeHrController.getEmployeeDocuments("emp1");
        assertEquals(docs, result);
    }

    @Test
    public void testUpdateDocumentComment() {
        DocumentCommentUpdate update = new DocumentCommentUpdate();
        update.setDocumentId("doc1");
        update.setComment("updated comment");
        when(employeeService.updatePersonalDocumentComment("emp1", "doc1", "updated comment")).thenReturn(employee);
        Employee result = employeeHrController.updateDocumentComment("emp1", update);
        assertEquals(employee, result);
    }

    @Test
    public void testSearchEmployees() {
        List<Employee> list = Collections.singletonList(employee);
        when(employeeService.searchEmployees("John")).thenReturn(list);
        List<Employee> result = employeeHrController.searchEmployees("John");
        assertEquals(1, result.size());
        assertEquals(employee, result.get(0));
    }
}