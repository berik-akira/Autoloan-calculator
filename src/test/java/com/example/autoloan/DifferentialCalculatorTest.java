package com.example.autoloan;
import com.example.autoloan.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.within;

public class DifferentialCalculatorTest {

    @Test
    public void differentialCalculator_calculatesKnownFirstPayment(){
        AutoLoan loan = new AutoLoan("Hyundai Solaris", new BigDecimal("8000000"), new BigDecimal("2000000"),
                new BigDecimal("0.12"), 12, PaymentType.DIFFERENTIAL);
        DifferentialCalculator calculator = new DifferentialCalculator();
        PaymentSchedule schedule = calculator.calculate(loan);
        assertThat(schedule.firstPayment().totalAmount()).isEqualByComparingTo(new BigDecimal("560000.00"));
    }

    @Test
    public void differentialCalculator_calculatesKnownLastPayment(){
        AutoLoan loan = new AutoLoan("Hyundai Solaris", new BigDecimal("8000000"), new BigDecimal("2000000"),
                new BigDecimal("0.12"), 12, PaymentType.DIFFERENTIAL);
        DifferentialCalculator calculator = new DifferentialCalculator();
        PaymentSchedule schedule = calculator.calculate(loan);
        assertThat(schedule.lastPayment().totalAmount()).isEqualByComparingTo(new BigDecimal("505000.00"));
    }

    @Test
    public void differentialCalculator_firstPayment_isGreaterThanLastPayment(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        assertThat(schedule.firstPayment().totalAmount()).isGreaterThan(schedule.lastPayment().totalAmount());
    }

    @Test
    public void differentialCalculator_allPayments_haveSamePrincipalPart(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        BigDecimal expectedPrincipal = loan.loanAmount().divide(BigDecimal.valueOf(loan.termMonths()), 2, RoundingMode.HALF_UP);

        for (MonthlyPayment payment : schedule.getPayments()) {
            assertThat(payment.principalPart()).isEqualByComparingTo(expectedPrincipal);
        }
    }

    @Test
    public void differentialCalculator_interestPartShouldDesc(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        BigDecimal interestPartLast = schedule.getPayments().getFirst().interestPart();

        for (int i = 1; i < schedule.getPayments().size(); i++) {
            BigDecimal a = schedule.getPayments().get(i).interestPart();
            assertThat(a).isLessThan(interestPartLast);
            interestPartLast = a;
        }
    }

    @Test
    public void differentialCalculator_lastInterestPart_equalsPrincipalTimesMonthlyRate(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);

        BigDecimal principalPart = loan.loanAmount().divide(BigDecimal.valueOf(loan.termMonths()), 10, RoundingMode.HALF_UP);
        BigDecimal monthlyRate = loan.annualRate().divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);
        BigDecimal expectedLastInterest = principalPart.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);

        assertThat(schedule.lastPayment().interestPart()).isEqualByComparingTo(expectedLastInterest);
    }

    @Test
    public void differentialCalculator_sumOfPrincipalParts_isCloseToLoanAmount(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        BigDecimal sumOfPrincipal = BigDecimal.ZERO;

        for (MonthlyPayment payment : schedule.getPayments()) {
            sumOfPrincipal = sumOfPrincipal.add(payment.principalPart());
        }

        assertThat(sumOfPrincipal).isCloseTo(loan.loanAmount(), within(new BigDecimal("1")));
    }

    @Test
    public void differentialCalculator_lastPayment_hasZeroRemainingBalance(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        assertThat(schedule.lastPayment().remainingBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    public void differentialCalculator_supports_returnsDifferential(){
        assertThat(new DifferentialCalculator().supports()).isEqualTo(PaymentType.DIFFERENTIAL);
    }

    @ParameterizedTest
    @ValueSource(ints = {12, 24, 36, 48, 60, 84})
    public void differentialCalculator_scheduleSize_equalsTermMonths(int termMonths){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), termMonths, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        assertThat(schedule.getPayments().size()).isEqualTo(termMonths);
    }

    @Test
    public void differentialCalculator_annualRateEqualsZero_allPaymentsEqual(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 60, PaymentType.DIFFERENTIAL);
        PaymentSchedule schedule = new DifferentialCalculator().calculate(loan);
        BigDecimal expectedAmount = loan.loanAmount().divide(BigDecimal.valueOf(loan.termMonths()), 2, RoundingMode.HALF_UP);

        for (MonthlyPayment payment : schedule.getPayments()) {
            assertThat(payment.totalAmount()).isEqualByComparingTo(expectedAmount);
        }
    }

    @Test
    public void differentialCalculator_annualRateEqualsZero_matchesAnnuityCalculator(){
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 60, PaymentType.DIFFERENTIAL);
        AutoLoan sameLoanAnnuity = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0"), 60, PaymentType.ANNUITY);

        PaymentSchedule differentialSchedule = new DifferentialCalculator().calculate(loan);
        PaymentSchedule annuitySchedule = new AnnuityCalculator().calculate(sameLoanAnnuity);

        assertThat(differentialSchedule.firstPayment().totalAmount())
                .isEqualByComparingTo(annuitySchedule.firstPayment().totalAmount());
    }
}
