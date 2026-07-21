package com.example.autoloan.service;

import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.LoanCalculator;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.domain.PaymentType;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LoanCalculatorService {
    private final Map<PaymentType, LoanCalculator> calculatorsByType = new HashMap<>();
    public LoanCalculatorService (List<LoanCalculator>calculators) {
        for (LoanCalculator calculator: calculators) {
            calculatorsByType.put(calculator.supports(),calculator);
        }
    }
    public PaymentSchedule calculate(AutoLoan autoLoan) {
        LoanCalculator calculator = calculatorsByType.get(autoLoan.paymentType());
        if(calculator == null) {
            throw new IllegalStateException ("Нет калькулятора для типа " + autoLoan.paymentType());
        }
        return calculator.calculate(autoLoan);
    }
}
