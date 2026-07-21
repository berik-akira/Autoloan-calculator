package com.example.autoloan;
import com.example.autoloan.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.within;

public class AnnuityCalculatorTest {
    @Test
    public void annuityCalculatorCalculatesKnownPayment(){
        AutoLoan loan = new AutoLoan("Toyota Camry",new BigDecimal("15000000"),new BigDecimal("3000000"),
                new BigDecimal("0.18"),60, PaymentType.ANNUITY);
        AnnuityCalculator calculator = new AnnuityCalculator();
        PaymentSchedule paymentSchedule = calculator.calculate(loan);
        assertThat(paymentSchedule.firstPayment().totalAmount()).isEqualByComparingTo(new BigDecimal("304721.13"));
    }
    @Test
    public void annuityCalculatorHasZeroRemainingBalance() {
        AutoLoan loan = new AutoLoan("Toyota Camry",new BigDecimal("15000000"),new BigDecimal("3000000"),
                new BigDecimal("0.18"),60,PaymentType.ANNUITY);
        AnnuityCalculator calculator = new AnnuityCalculator();
        PaymentSchedule paymentSchedule = calculator.calculate(loan);
        assertThat(paymentSchedule.lastPayment().remainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    @Test
    public void annuityCalculator_supports_returnAnnuity(){
        assertThat(new AnnuityCalculator().supports()).isEqualTo(PaymentType.ANNUITY);
    }
    @ParameterizedTest
    @ValueSource(ints = {12,24,36,48,60,84})
    public void annuityCalculator_scheduleSize_equalsTermMonths(int termMonths) {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), termMonths, PaymentType.ANNUITY);
        PaymentSchedule paymentSchedule = new AnnuityCalculator().calculate(loan);
        assertThat(paymentSchedule.getPayments().size()).isEqualTo(termMonths);
    }
    @Test
    public void annuityCalculator_allPayments_haveSameTotalAmount() {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        BigDecimal expectAmount = schedule.firstPayment().totalAmount();

        for (MonthlyPayment payment: schedule.getPayments()) {
            assertThat(payment.totalAmount()).isEqualByComparingTo(expectAmount);
        }
    }

    @Test
    public void annuityCalculator_SumOfPrincipalParts_equalsLoanAmount(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        BigDecimal sumOfPrincipal = BigDecimal.ZERO;

        for (MonthlyPayment payment: schedule.getPayments()) {
            sumOfPrincipal = sumOfPrincipal.add(payment.principalPart());
        }
        assertThat(sumOfPrincipal).isCloseTo(sumOfPrincipal,within(new BigDecimal("1")));
    }
    @Test
    public void annuityCalculator_interestPartShouldDesc(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        BigDecimal interestPartLast = schedule.getPayments().getFirst().interestPart();
        for (int i = 1;i<schedule.getPayments().size();i++) {
            BigDecimal a = schedule.getPayments().get(i).interestPart();
            assertThat(a).isLessThan(interestPartLast);
            interestPartLast = a;
        }
    }
    @Test
    public void annuityCalculator_principalPartShouldAsc(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        BigDecimal lastPrincipalPart = schedule.getPayments().getFirst().principalPart();
        for (int i = 1;i<schedule.getPayments().size();i++) {
            BigDecimal a = schedule.getPayments().get(i).principalPart();
            assertThat(a).isGreaterThan(lastPrincipalPart);
            lastPrincipalPart = a;
        }
    }
    @Test
    public void annuityCalculator_annualRateEqualsZero() {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        BigDecimal totalAmountValue = loan.loanAmount().divide(BigDecimal.valueOf(loan.termMonths()), 2, RoundingMode.HALF_UP);
        for (MonthlyPayment payment: schedule.getPayments()) {
            assertThat(payment.totalAmount()).isEqualByComparingTo(totalAmountValue);
        }
    }
    @Test
    public void annuityCalculator_interestPartEqualsZero() {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 60, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        for (MonthlyPayment payment: schedule.getPayments()) {
            assertThat(payment.interestPart()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }
    @Test
    public void annuityCalculator_withMinTermMonths_scheduleHasCorrectSize(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 12, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        assertThat(schedule.getPayments().size()).isEqualTo(loan.termMonths());
    }
    @Test
    public void annuityCalculator_withMinTermMonths_lastPaymentHasZeroRemainingBalance (){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 12, PaymentType.ANNUITY);
        PaymentSchedule schedule  = new AnnuityCalculator().calculate(loan);
        assertThat(schedule.lastPayment().remainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    @Test
    public void annuityCalculator_withMaxTermMonths_scheduleHasCorrectSize(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 84, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        assertThat(schedule.getPayments().size()).isEqualTo(loan.termMonths());
    }
    @Test
    public void annuityCalculator_withMaxTermMonths_lastPaymentHasZeroRemainingBalance (){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 84, PaymentType.ANNUITY);
        PaymentSchedule schedule  = new AnnuityCalculator().calculate(loan);
        assertThat(schedule.lastPayment().remainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    @Test
    public void annuityCalculator_whenDownPaymentIsZero_loanAmountEqualsCarPrice(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("0"), new BigDecimal("0"), 84, PaymentType.ANNUITY);
        assertThat(loan.loanAmount()).isEqualByComparingTo(loan.carPrice());
    }
    @Test
    public void annuityCalculator_whenDownPaymentIsZero_remainingBalanceEqualsZero(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("0"), new BigDecimal("0"), 84, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        assertThat(schedule.lastPayment().remainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    @Test
    public void annuityCalculator_hasCorrectMonthsNumbers() {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("0"), new BigDecimal("0"), 84, PaymentType.ANNUITY);
        PaymentSchedule schedule = new AnnuityCalculator().calculate(loan);
        for (int i = 0;i <schedule.getPayments().size();i++) {
            assertThat(schedule.getPayments().get(i).monthNumber()).isEqualTo(i+1);
        }
    }
}
