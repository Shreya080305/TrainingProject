package com.example.payslip_service.controller;

import com.example.payslip_service.dto.PayslipResponseDTO;
import com.example.payslip_service.service.PayslipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for exposing Payslip API endpoints.
 */
@CrossOrigin
@RestController
@RequestMapping("/payslip")
public class PayslipController {

    private final PayslipService payslipService;

    @Autowired
    public PayslipController(PayslipService payslipService) {
        this.payslipService = payslipService;
    }

    /**
     * GET /payslip/{employeeId}
     * Orchestrator endpoint that calls Employee and Attendance microservices,
     * calculates salary and returns the final payslip details.
     */
    @GetMapping("/{employeeId}")
    public ResponseEntity<PayslipResponseDTO> getPayslip(@PathVariable Long employeeId) {
        PayslipResponseDTO payslipResponse = payslipService.calculatePayslip(employeeId);
        return ResponseEntity.ok(payslipResponse);
    }
}
