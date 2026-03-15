package org.example.testtask.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class LoanRequest {

    @NotBlank(message = "Personal code is required")
    @Size(min = 11, max = 11, message = "Personal code must be exactly 11 characters")
    private String personalCode;
    @DecimalMin(value = "2000", message = "Loan amount must be at least 2000")
    @DecimalMax(value = "10000", message = "Loan amount must be at most 10000")
    private BigDecimal loanAmount;
    @Min(value = 12, message = "Loan period must be at least 12 months")
    @Max(value = 60, message = "Loan period must be at most 60 months")
    private Integer loanPeriod;
}
