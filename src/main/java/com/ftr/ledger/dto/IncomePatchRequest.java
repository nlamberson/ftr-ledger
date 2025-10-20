package com.ftr.ledger.dto;

import com.ftr.ledger.validation.ValidIncomeFrequency;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class IncomePatchRequest {

    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    @ValidIncomeFrequency
    private String frequency;
}
