package com.example.autoloan;

import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.PaymentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.*;

public class AutoLoanTest {
    @Test
    public void autoLoan_validParams_withoutExceptions(){
        assertThatCode(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY)).doesNotThrowAnyException();
    }
    @Test
    public void autoLoan_loanAmountReturnsCarPriceSubtractDownPayment() {
        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        assertThat(loan.loanAmount()).isEqualByComparingTo(loan.carPrice().subtract(loan.downPayment()));
    }
    @Test
    public void autoLoan_loanAmountReturnsCorrect_withSpecificCase() {
        AutoLoan loan =new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);
        assertThat(loan.loanAmount()).isEqualByComparingTo(new BigDecimal("12000000"));
    }
    @Test
    public void autoLoan_validationCarModel_withNull() {
        assertThatThrownBy(() -> new AutoLoan(null, new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_validationCarModel_withSpace() {
        assertThatThrownBy(() -> new AutoLoan("     ", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_validationCarModel_withEmptyString() {
        assertThatThrownBy(() -> new AutoLoan("", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @ParameterizedTest
    @ValueSource(strings = {"500000","500000000"})
    public void autoLoan_checkWithMinAndMaxCarPrices_withoutExceptions(String prices) {
        assertThatCode(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal(prices),
                new BigDecimal("0"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY)).doesNotThrowAnyException();
    }
    @ParameterizedTest
    @ValueSource(strings = {"499999","500000001"})
    public void autoLoan_checkWithNotValidCarPrices_shouldThrowIllegalArgumentException(String prices) {
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal(prices),
                new BigDecimal("0"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_carPriceIsEqualsNull(){
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", null,
                new BigDecimal("0"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @ParameterizedTest
    @ValueSource(strings = {"-1"})
    public void autoLoan_downPaymentWithNotValidParameters(String downPayments){
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal(downPayments), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @ParameterizedTest
    @ValueSource(strings = {"500001","500000"})
    public void autoLoan_downPaymentGreaterThanCarPrice_andEqualsCarPrice(String downPayments) {
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal(downPayments), new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_downPaymentEqualsZero() {
        assertThatCode(()->new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal("0"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY)).doesNotThrowAnyException();
    }
    @Test
    public void autoLoan_downPaymentEqualsNull_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                null, new BigDecimal("0.18"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @ParameterizedTest
    @ValueSource(strings = {"0","0.5"})
    public void autoLoan_annualRate_withValidParameters(String annualRate) {
        assertThatCode(()->new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal("0"), new BigDecimal(annualRate), 60, PaymentType.ANNUITY)).doesNotThrowAnyException();
    }
    @ParameterizedTest
    @ValueSource(strings = {"-1","0.6"})
    public void autoLoan_annualRate_withNotValidParameters_throwsIllegalArgumentException (String annualRate) {
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"), new BigDecimal("0")
                , new BigDecimal(annualRate), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_annualRateEqualsNull_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"), new BigDecimal("0")
                , null, 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
    @ParameterizedTest
    @ValueSource(ints = {12,84})
    public void autoLoan_termMonths_withValidParameters_doesNotThrowAnyException(int termMonths) {
        assertThatCode(()->new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal("0"), new BigDecimal("0.18"), termMonths, PaymentType.ANNUITY)).doesNotThrowAnyException();
    }
    @ParameterizedTest
    @ValueSource(ints = {11,85})
    public void autoLoan_termMonths_withNotValidParameters_ThrowIllegalArgumentException(int termMonths) {
        assertThatThrownBy(()->new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal("0"), new BigDecimal("0.18"), termMonths, PaymentType.ANNUITY)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    public void autoLoan_paymentType_equalsNull_throwsIllegalArgumentException(){
        assertThatThrownBy(()->new AutoLoan("Toyota Camry 2024", new BigDecimal("500000"),
                new BigDecimal("0"), new BigDecimal("0.18"), 84, null)).isInstanceOf(IllegalArgumentException.class);
    }
}

