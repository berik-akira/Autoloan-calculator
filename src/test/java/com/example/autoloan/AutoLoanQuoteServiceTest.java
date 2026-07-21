package com.example.autoloan;

import com.example.autoloan.domain.AnnuityCalculator;
import com.example.autoloan.domain.BankRateProvider;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.service.AutoLoanQuoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AutoLoanQuoteServiceTest {
    @Mock
    BankRateProvider rateProvider;
    @Test
    public void quote_callsRateProvider_withCorrectArguments () {
        when(rateProvider.getRateFor(any(),anyInt())).thenReturn(new BigDecimal("0.18"));
        AutoLoanQuoteService autoLoanQuoteService = new AutoLoanQuoteService(rateProvider,new AnnuityCalculator());
        autoLoanQuoteService.quote("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);
        verify(rateProvider).getRateFor("Toyota Camry 2024",60);
    }
    @Test
    public void quote_usesRateReturnedByProvider_inCalculation() {
        when(rateProvider.getRateFor(any(),anyInt())).thenReturn(BigDecimal.ZERO);
        AutoLoanQuoteService service = new AutoLoanQuoteService(rateProvider, new AnnuityCalculator());
        PaymentSchedule schedule = service.quote("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);
        assertThat(schedule.firstPayment().interestPart()).isEqualByComparingTo(BigDecimal.ZERO);
    }
    @Test
    public void quote_throwsRuntimeException() {
        when(rateProvider.getRateFor(any(),anyInt())).thenThrow(RuntimeException.class);
        AutoLoanQuoteService service = new AutoLoanQuoteService(rateProvider,new AnnuityCalculator());
        assertThatThrownBy(()-> service.quote("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY)).isInstanceOf(RuntimeException.class);
    }
    @Test
    public void quote_throwsIllegalArgumentException_whenRateProviderReturnsNull() {
        when(rateProvider.getRateFor(any(), anyInt())).thenReturn(null);
        AutoLoanQuoteService service = new AutoLoanQuoteService(rateProvider, new AnnuityCalculator());

        assertThatThrownBy(() -> service.quote("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

