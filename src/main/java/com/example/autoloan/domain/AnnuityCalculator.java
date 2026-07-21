package com.example.autoloan.domain;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
@Component
public class AnnuityCalculator implements LoanCalculator{

    @Override
    public PaymentType supports(){
        return PaymentType.ANNUITY;
    }

    @Override
    public PaymentSchedule calculate(AutoLoan autoLoan){
        BigDecimal S = autoLoan.loanAmount();
        BigDecimal r = autoLoan.annualRate().divide(new BigDecimal("12"),10, RoundingMode.HALF_UP);
        int n = autoLoan.termMonths();
        BigDecimal P;
        if (r.compareTo(BigDecimal.ZERO)== 0){
            P = S.divide(BigDecimal.valueOf(n),2,RoundingMode.HALF_UP);
        } else {
            BigDecimal onePlusR = BigDecimal.ONE.add(r);
            BigDecimal onePlusRPowN = onePlusR.pow(n);
            BigDecimal numerator = S.multiply(r).multiply(onePlusRPowN);
            BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
            P = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        }
        BigDecimal remainingBalance = S;
        List<MonthlyPayment> payments = new ArrayList<>();

        for (int month = 1; month <= n; month++) {
           BigDecimal interestPart;
           BigDecimal principalPart;
           if (month == n) {
               principalPart = remainingBalance;
               interestPart = P.subtract(principalPart);
           } else {
               interestPart = remainingBalance.multiply(r).setScale(2, RoundingMode.HALF_UP);
               principalPart = P.subtract(interestPart);

           }
            remainingBalance = remainingBalance.subtract(principalPart);

            MonthlyPayment payment = new MonthlyPayment(month, P, principalPart, interestPart, remainingBalance);
            payments.add(payment);
        }
        return new PaymentSchedule(payments);
    }
}
