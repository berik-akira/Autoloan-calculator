package com.example.autoloan.web;

import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.BankRateProvider;
import com.example.autoloan.domain.MonthlyPayment;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.dto.AutoLoanRequest;
import com.example.autoloan.dto.LoanCalculationResponse;
import com.example.autoloan.dto.MonthlyPaymentDto;
import com.example.autoloan.service.LoanCalculatorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final BankRateProvider rateProvider;
    private final LoanCalculatorService calculatorService;

    public LoanController(BankRateProvider rateProvider, LoanCalculatorService calculatorService) {
        this.rateProvider = rateProvider;
        this.calculatorService = calculatorService;
    }
    @PostMapping("/calculate")
    public LoanCalculationResponse calculate(@Valid @RequestBody AutoLoanRequest request) {
        BigDecimal rate = rateProvider.getRateFor(request.carModel(), request.termMonths());

        AutoLoan loan = new AutoLoan(
                request.carModel(),
                request.carPrice(),
                request.downPayment(),
                rate,
                request.termMonths(),
                request.paymentType()
        );

        PaymentSchedule schedule = calculatorService.calculate(loan);

        return toResponse(loan, schedule);
    }
    private LoanCalculationResponse toResponse(AutoLoan loan,PaymentSchedule schedule) {
        List<MonthlyPaymentDto> paymentDtos = new ArrayList<>();
        for (MonthlyPayment payment : schedule.getPayments()) {
            paymentDtos.add(new MonthlyPaymentDto(payment.monthNumber(),
                    payment.totalAmount(),
                    payment.principalPart(),
                    payment.interestPart(),
                    payment.remainingBalance()
                    ));
        }
        return new LoanCalculationResponse(
                loan.carModel()
                ,loan.loanAmount()
                ,schedule.firstPayment().totalAmount()
                ,schedule.totalPayout()
                ,schedule.totalInterest()
                ,paymentDtos);
    }
}
