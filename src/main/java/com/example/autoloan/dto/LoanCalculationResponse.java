package com.example.autoloan.dto;

import java.math.BigDecimal;
import java.util.List;

public record LoanCalculationResponse(
        String carModel,
        BigDecimal loanAmount,
        BigDecimal monthlyPayment,
        BigDecimal totalPayout,
        BigDecimal totalInterest,
        List<MonthlyPaymentDto> schedule
) {
}
