package com.example.autoloan.dto;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationDto (
         Long id,
         String borrowerName,
         BigDecimal carPrice,
         BigDecimal downPayment,
         Integer termMonths,
         BigDecimal interestRate,
         BigDecimal monthlyPayment,
         LoanApplicationStatus status,
         LocalDateTime createdAt,
         LocalDateTime scoredAt) {
public static LoanApplicationDto from(LoanApplication application) {
    return new LoanApplicationDto(application.getId(),application.getBorrowerName(),application.getCarPrice()
            ,application.getDownPayment(),application.getTermMonths(),application.getInterestRate(),
            application.getMonthlyPayment(),application.getStatus(),application.getCreatedAt(),application.getScoredAt());
    }
}
