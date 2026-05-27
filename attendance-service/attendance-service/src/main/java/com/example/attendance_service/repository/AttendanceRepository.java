package com.example.attendance_service.repository;

import com.example.attendance_service.entity.Attendance;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Attendance entity to handle database operations.
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    /**
     * Finds the attendance record associated with a given employee ID.
     */
    Optional<Attendance> findByEmployeeId(Long employeeId);
}
