package com.example.autoloan.domain;

public interface LoanCalculator {
    PaymentSchedule calculate(AutoLoan autoLoan);
    PaymentType supports();
}
