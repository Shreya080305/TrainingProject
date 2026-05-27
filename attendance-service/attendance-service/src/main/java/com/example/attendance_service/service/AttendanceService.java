package com.example.attendance_service.service;

import com.example.attendance_service.entity.Attendance;
import com.example.attendance_service.exception.ResourceNotFoundException;
import com.example.attendance_service.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class implementing business operations for Attendance entity.
 */
@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    @Autowired
    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    /**
     * Saves or updates an Attendance record in the database.
     * If attendance for the same employee exists, it updates it, otherwise inserts a new record.
     */
    public Attendance saveAttendance(Attendance attendance) {
        // If an attendance record for the employee already exists, overwrite/update it
        return attendanceRepository.findByEmployeeId(attendance.getEmployeeId())
            .map(existing -> {
                existing.setDaysPresent(attendance.getDaysPresent());
                return attendanceRepository.save(existing);
            })
            .orElseGet(() -> attendanceRepository.save(attendance));
    }

    /**
     * Retrieves the Attendance record for a given employee ID.
     * Throws ResourceNotFoundException if the attendance record is not found.
     */
    public Attendance getAttendanceByEmployeeId(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found for Employee ID: " + employeeId));
    }
}
