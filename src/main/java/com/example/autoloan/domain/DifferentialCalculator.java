package com.example.autoloan.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
@Component
public class DifferentialCalculator implements LoanCalculator {
    @Override
    public PaymentType supports() {
        return PaymentType.DIFFERENTIAL;
    }

    @Override
    public PaymentSchedule calculate(AutoLoan loan) {
        BigDecimal S = loan.loanAmount();
        BigDecimal r = loan.annualRate().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        int n = loan.termMonths();

        BigDecimal exactPrincipal = S.divide(BigDecimal.valueOf(n), 10, RoundingMode.HALF_UP);
        BigDecimal displayPrincipal = exactPrincipal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal remainingBalance = S;
        List<MonthlyPayment> payments = new ArrayList<>();

        for (int month = 1; month <= n; month++) {
            BigDecimal interestPart = remainingBalance.multiply(r).setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalAmount = displayPrincipal.add(interestPart);

            remainingBalance = remainingBalance.subtract(exactPrincipal);
            BigDecimal displayRemainingBalance = remainingBalance.setScale(2, RoundingMode.HALF_UP);

            payments.add(new MonthlyPayment(month, totalAmount, displayPrincipal, interestPart, displayRemainingBalance));
        }
        return new PaymentSchedule(payments);
    }
}

