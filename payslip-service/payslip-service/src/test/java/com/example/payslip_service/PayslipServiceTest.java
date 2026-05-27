package com.example.payslip_service;

// Import the correct DTO classes
import com.example.payslip_service.dto.AttendanceDTO;
import com.example.payslip_service.dto.EmployeeDTO;
import com.example.payslip_service.dto.PayslipResponseDTO;
// Import the orchestrator service class
import com.example.payslip_service.service.PayslipService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Import the Spring utility to inject private fields during plain Mockito tests
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Corrected Unit Test for PayslipService mapping actual DTO structures and method endpoints.
 */
@ExtendWith(MockitoExtension.class)
public class PayslipServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PayslipService payslipService;

    private EmployeeDTO employee;
    private AttendanceDTO attendance;

    @BeforeEach
    void setup() {
        // Set the backend microservice URLs since we are in a plain Mockito unit test
        ReflectionTestUtils.setField(payslipService, "employeeServiceUrl", "http://localhost:8081/employees");
        ReflectionTestUtils.setField(payslipService, "attendanceServiceUrl", "http://localhost:8082/attendance");

        // Initialize mock Employee payload using the correct DTO class
        employee = new EmployeeDTO();
        employee.setId(1L);
        employee.setName("Shreya");
        employee.setDesignation("Developer");
        employee.setBaseSalary(50000.0);

        // Initialize mock Attendance payload using the correct DTO class
        attendance = new AttendanceDTO();
        attendance.setId(1L);
        attendance.setEmployeeId(1L);
        attendance.setDaysPresent(24);
    }

    @Test
    void testGeneratePayslip() {
        // Mock the RestTemplate GET response for Employee service
        when(restTemplate.getForObject(
                "http://localhost:8081/employees/1",
                EmployeeDTO.class))
                .thenReturn(employee);

        // Mock the RestTemplate GET response for Attendance service
        when(restTemplate.getForObject(
                "http://localhost:8082/attendance/1",
                AttendanceDTO.class))
                .thenReturn(attendance);

        // Execute the correct calculatePayslip orchestration method
        PayslipResponseDTO response =
                payslipService.calculatePayslip(1L);

        // Assert that the final outputs are compiled and computed accurately
        assertEquals("Shreya",
                response.getEmployeeName());

        assertEquals(24,
                response.getDaysPresent());

        // Expected salary = (50000 / 30) * 24 = 40000.00
        assertEquals(40000.0,
                response.getFinalSalary());
    }
}