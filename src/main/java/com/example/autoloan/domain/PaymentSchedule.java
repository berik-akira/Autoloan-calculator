package com.example.autoloan.domain;

import java.math.BigDecimal;
import java.util.List;

public class PaymentSchedule {


    private final List<MonthlyPayment> payments;
    public PaymentSchedule(List<MonthlyPayment> payments) {
        this.payments = List.copyOf(payments);
    }
    public BigDecimal totalPayout() {
        return this.payments.stream()
                .map(MonthlyPayment::totalAmount)
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    public BigDecimal totalInterest() {
        return this.payments.stream()
                .map(MonthlyPayment::interestPart)
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    public MonthlyPayment firstPayment() {
        return this.payments.getFirst();
    }
    public MonthlyPayment lastPayment() {
        return this.payments.getLast();
    }

    public List<MonthlyPayment> getPayments() {
        return payments;
    }
}
