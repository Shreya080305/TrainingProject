package com.example.payslip_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.payslip_service.dto.AttendanceDTO;
import com.example.payslip_service.dto.EmployeeDTO;
import com.example.payslip_service.dto.PayslipResponseDTO;
import com.example.payslip_service.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Unit tests for PayslipService using JUnit 5 and Mockito.
 */
@ExtendWith(MockitoExtension.class)
public class PayslipServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private PayslipService payslipService;

    // Define microservice URLs for testing
    private final String employeeServiceUrl = "http://localhost:8081/employees";
    private final String attendanceServiceUrl = "http://localhost:8082/attendance";

    @BeforeEach
    void setUp() {
        // Since we are running a plain Mockito unit test without Spring Context,
        // we use ReflectionTestUtils to inject the @Value field values manually.
        ReflectionTestUtils.setField(payslipService, "employeeServiceUrl", employeeServiceUrl);
        ReflectionTestUtils.setField(payslipService, "attendanceServiceUrl", attendanceServiceUrl);
    }

    /**
     * Test successful salary calculation scenario.
     */
    @Test
    void testCalculatePayslip_Success() {
        Long employeeId = 1L;
        
        // Mocking Employee Response
        EmployeeDTO mockEmployee = EmployeeDTO.builder()
            .id(employeeId)
            .name("Shreya")
            .designation("Software Engineer")
            .baseSalary(50000.0)
            .build();
            
        // Mocking Attendance Response
        AttendanceDTO mockAttendance = AttendanceDTO.builder()
            .id(10L)
            .employeeId(employeeId)
            .daysPresent(24)
            .build();

        // Stub RestTemplate calls
        when(restTemplate.getForObject(employeeServiceUrl + "/" + employeeId, EmployeeDTO.class))
            .thenReturn(mockEmployee);
        when(restTemplate.getForObject(attendanceServiceUrl + "/" + employeeId, AttendanceDTO.class))
            .thenReturn(mockAttendance);

        // Execute service method
        PayslipResponseDTO response = payslipService.calculatePayslip(employeeId);

        // Assertions
        assertNotNull(response);
        assertEquals("Shreya", response.getEmployeeName());
        assertEquals(50000.0, response.getBaseSalary());
        assertEquals(24, response.getDaysPresent());
        // Expected salary = (50000 / 30) * 24 = 40000.00
        assertEquals(40000.0, response.getFinalSalary());
    }

    /**
     * Test Employee Not Found exception scenario.
     */
    @Test
    void testCalculatePayslip_EmployeeNotFound() {
        Long employeeId = 2L;

        // Stub RestTemplate to throw HttpClientErrorException.NotFound (404)
        when(restTemplate.getForObject(employeeServiceUrl + "/" + employeeId, EmployeeDTO.class))
            .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        // Execute and Assert exception
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            payslipService.calculatePayslip(employeeId);
        });

        assertEquals("Employee not found with ID: " + employeeId, exception.getMessage());
    }

    /**
     * Test Attendance Not Found exception scenario.
     */
    @Test
    void testCalculatePayslip_AttendanceNotFound() {
        Long employeeId = 3L;

        // Mocking Employee Response successfully
        EmployeeDTO mockEmployee = EmployeeDTO.builder()
            .id(employeeId)
            .name("Rahul")
            .designation("Manager")
            .baseSalary(60000.0)
            .build();

        // Stub RestTemplate calls: Employee call succeeds, Attendance call throws 404
        when(restTemplate.getForObject(employeeServiceUrl + "/" + employeeId, EmployeeDTO.class))
            .thenReturn(mockEmployee);
        when(restTemplate.getForObject(attendanceServiceUrl + "/" + employeeId, AttendanceDTO.class))
            .thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        // Execute and Assert exception
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            payslipService.calculatePayslip(employeeId);
        });

        assertEquals("Attendance record not found for Employee ID: " + employeeId, exception.getMessage());
    }
}
