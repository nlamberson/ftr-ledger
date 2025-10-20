package com.ftr.ledger.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IncomesDto {
    private UUID incomeId;
    private UUID userId;
    private BigDecimal amount;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String frequency;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;
}

