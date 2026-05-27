package com.example.attendance_service.controller;

import com.example.attendance_service.entity.Attendance;
import com.example.attendance_service.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for exposing Attendance API endpoints.
 */
@CrossOrigin
@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    @Autowired
    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    /**
     * POST /attendance
     * Endpoint to add or update attendance details.
     * Validates input fields using @Valid.
     */
    @PostMapping
    public ResponseEntity<Attendance> addAttendance(@Valid @RequestBody Attendance attendance) {
        Attendance savedAttendance = attendanceService.saveAttendance(attendance);
        return new ResponseEntity<>(savedAttendance, HttpStatus.CREATED);
    }

    /**
     * GET /attendance/{employeeId}
     * Endpoint to retrieve an employee's attendance record by employeeId.
     */
    @GetMapping("/{employeeId}")
    public ResponseEntity<Attendance> getAttendanceByEmployeeId(@PathVariable Long employeeId) {
        Attendance attendance = attendanceService.getAttendanceByEmployeeId(employeeId);
        return ResponseEntity.ok(attendance);
    }
}
