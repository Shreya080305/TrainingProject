package com.example.payslip_service.service;

import com.example.payslip_service.dto.AttendanceDTO;
import com.example.payslip_service.dto.EmployeeDTO;
import com.example.payslip_service.dto.PayslipResponseDTO;
import com.example.payslip_service.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/**
 * Service class implementing orchestration logic to compile Payslips.
 */
@Service
public class PayslipService {

    private final RestTemplate restTemplate;

    @Value("${employee.service.url}")
    private String employeeServiceUrl;

    @Value("${attendance.service.url}")
    private String attendanceServiceUrl;

    @Autowired
    public PayslipService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Orchestrates calls to Employee Service and Attendance Service to compute monthly payslip.
     */
    public PayslipResponseDTO calculatePayslip(Long employeeId) {
        // 1. Call employee-service to get employee details
        EmployeeDTO employee;
        try {
            String url = employeeServiceUrl + "/" + employeeId;
            employee = restTemplate.getForObject(url, EmployeeDTO.class);
            if (employee == null) {
                throw new ResourceNotFoundException("Employee not found with ID: " + employeeId);
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Employee not found with ID: " + employeeId);
        } catch (Exception ex) {
            throw new RuntimeException("Error communicating with Employee Service: " + ex.getMessage(), ex);
        }

        // 2. Call attendance-service to get monthly attendance
        AttendanceDTO attendance;
        try {
            String url = attendanceServiceUrl + "/" + employeeId;
            attendance = restTemplate.getForObject(url, AttendanceDTO.class);
            if (attendance == null) {
                throw new ResourceNotFoundException("Attendance record not found for Employee ID: " + employeeId);
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Attendance record not found for Employee ID: " + employeeId);
        } catch (Exception ex) {
            throw new RuntimeException("Error communicating with Attendance Service: " + ex.getMessage(), ex);
        }

        // 3. Calculate salary based on formula: (baseSalary / 30) * daysPresent
        double baseSalary = employee.getBaseSalary();
        int daysPresent = attendance.getDaysPresent();
        double finalSalary = (baseSalary / 30.0) * daysPresent;

        // Round off final salary to two decimal places
        finalSalary = Math.round(finalSalary * 100.0) / 100.0;

        // 4. Construct and return PayslipResponseDTO
        return PayslipResponseDTO.builder()
            .employeeName(employee.getName())
            .baseSalary(baseSalary)
            .daysPresent(daysPresent)
            .finalSalary(finalSalary)
            .build();
    }
}
