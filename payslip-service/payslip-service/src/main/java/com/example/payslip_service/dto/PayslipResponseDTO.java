package com.example.payslip_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing the final calculated monthly Payslip response.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayslipResponseDTO {
    private String employeeName;
    private Double baseSalary;
    private Integer daysPresent;
    private Double finalSalary;
}
