package com.example.employee_service.service;

import com.example.employee_service.entity.Employee;
import com.example.employee_service.exception.ResourceNotFoundException;
import com.example.employee_service.repository.EmployeeRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class implementing business operations for Employee entity.
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Adds and persists a new Employee in the database.
     */
    public Employee saveEmployee(Employee employee) {
        // Log or add business validations if necessary
        return employeeRepository.save(employee);
    }

    /**
     * Retrieves an Employee by their unique identifier.
     * Throws ResourceNotFoundException if the employee is not found.
     */
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }

    /**
     * Retrieves all employees stored in the database.
     */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }
}
