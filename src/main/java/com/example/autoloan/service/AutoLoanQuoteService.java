package com.example.autoloan.service;

import com.example.autoloan.domain.*;

import java.math.BigDecimal;

public class AutoLoanQuoteService {
    private final BankRateProvider rateProvider;
    private final LoanCalculator calculator;

    public AutoLoanQuoteService (BankRateProvider rateProvider,LoanCalculator calculator) {
        this.rateProvider = rateProvider;
        this.calculator = calculator;
    }

    public PaymentSchedule quote(String carModel, BigDecimal carPrice, BigDecimal downPayment, int termMonths, PaymentType paymentType) {
        BigDecimal rateFor = rateProvider.getRateFor(carModel,termMonths);
        AutoLoan autoLoan = new AutoLoan(carModel,carPrice,downPayment,rateFor, termMonths, paymentType);
        return calculator.calculate(autoLoan);
    }
}
