package com.example.employee_service.repository;

import com.example.employee_service.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Employee entity to handle database operations.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
