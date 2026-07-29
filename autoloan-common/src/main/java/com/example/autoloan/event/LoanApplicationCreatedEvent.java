package com.example.autoloan.event;

import java.math.BigDecimal;

public record LoanApplicationCreatedEvent(
        Long applicationId,
        BigDecimal monthlyPayment,
        BigDecimal monthlyIncome
) {
}
