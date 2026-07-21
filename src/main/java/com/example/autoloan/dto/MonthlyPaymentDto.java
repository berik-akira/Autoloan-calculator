package com.example.autoloan.dto;

import java.math.BigDecimal;

public record MonthlyPaymentDto(
        int monthNumber,
        BigDecimal totalAmount,
        BigDecimal principalPart,
        BigDecimal interestPart,
        BigDecimal remainingBalance
) {
}
