package com.example.autoloan;

import com.example.autoloan.domain.AutoLoan;
import com.example.autoloan.domain.LoanCalculator;
import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.service.LoanCalculatorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoanCalculatorServiceTest {

    @Mock
    LoanCalculator annuityCalculator;

    @Test
    public void calculate_selectsAnnuityCalculator_forAnnuityType() {
        when(annuityCalculator.supports()).thenReturn(PaymentType.ANNUITY);

        LoanCalculatorService service = new LoanCalculatorService(List.of(annuityCalculator));

        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.ANNUITY);

        service.calculate(loan);

        verify(annuityCalculator).calculate(loan);
    }
    @Test
    public void calculate_throwsIllegalStateException_whenNoCalculatorRegisteredForType() {
        when(annuityCalculator.supports()).thenReturn(PaymentType.ANNUITY);

        LoanCalculatorService service = new LoanCalculatorService(List.of(annuityCalculator));

        AutoLoan loan = new AutoLoan("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), new BigDecimal("0.18"), 60, PaymentType.DIFFERENTIAL);

        assertThatThrownBy(() -> service.calculate(loan))
                .isInstanceOf(IllegalStateException.class);
    }
}