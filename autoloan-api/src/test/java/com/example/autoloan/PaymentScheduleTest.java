package com.example.autoloan;
import com.example.autoloan.domain.MonthlyPayment;
import com.example.autoloan.domain.PaymentSchedule;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class PaymentScheduleTest {
    @Test
            public void paymentSchedule_throwsUnsupportedOperationException_whenAddingPayment() {
        MonthlyPayment monthlyPayment = new MonthlyPayment(10,
                new BigDecimal("500000"),
                new BigDecimal("520000"),
                new BigDecimal("600000"),
                new BigDecimal("800000"));
        PaymentSchedule paymentSchedule = new PaymentSchedule(List.of(monthlyPayment));
        assertThatThrownBy(()-> paymentSchedule.getPayments().add(monthlyPayment))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    public void firstPayment_returnsPaymentWithMonthNumberOne() {
        MonthlyPayment payment1 = new MonthlyPayment(1, new BigDecimal("100000"), new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("900000"));
        MonthlyPayment payment2 = new MonthlyPayment(2, new BigDecimal("100000"), new BigDecimal("81000"), new BigDecimal("19000"), new BigDecimal("800000"));
        MonthlyPayment payment3 = new MonthlyPayment(3, new BigDecimal("100000"), new BigDecimal("82000"), new BigDecimal("18000"), new BigDecimal("0"));
        PaymentSchedule paymentSchedule = new PaymentSchedule(List.of(payment1,payment2,payment3));
        assertThat(paymentSchedule.firstPayment().monthNumber()).isEqualTo(1);
    }
    @Test
    public void lastPayment_returnsLastPaymentInSchedule()  {
        MonthlyPayment payment1 = new MonthlyPayment(1, new BigDecimal("100000"), new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("900000"));
        MonthlyPayment payment2 = new MonthlyPayment(2, new BigDecimal("100000"), new BigDecimal("81000"), new BigDecimal("19000"), new BigDecimal("800000"));
        MonthlyPayment payment3 = new MonthlyPayment(3, new BigDecimal("100000"), new BigDecimal("82000"), new BigDecimal("18000"), new BigDecimal("0"));
        PaymentSchedule paymentSchedule = new PaymentSchedule(List.of(payment1,payment2,payment3));
        assertThat(paymentSchedule.lastPayment().monthNumber()).isEqualTo(3);
    }
    @Test
    public void totalPayout_returnsSumOfAllTotalAmounts() {
        MonthlyPayment payment1 = new MonthlyPayment(1, new BigDecimal("100000"), new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("900000"));
        MonthlyPayment payment2 = new MonthlyPayment(2, new BigDecimal("100000"), new BigDecimal("81000"), new BigDecimal("19000"), new BigDecimal("800000"));
        MonthlyPayment payment3 = new MonthlyPayment(3, new BigDecimal("100000"), new BigDecimal("82000"), new BigDecimal("18000"), new BigDecimal("0"));
        PaymentSchedule paymentSchedule = new PaymentSchedule(List.of(payment1,payment2,payment3));
        assertThat(paymentSchedule.totalPayout()).isEqualByComparingTo(new BigDecimal("300000"));
    }
    @Test
    public void totalInterest_returnsSumOfAllInterestParts() {
        MonthlyPayment payment1 = new MonthlyPayment(1, new BigDecimal("100000"), new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("900000"));
        MonthlyPayment payment2 = new MonthlyPayment(2, new BigDecimal("100000"), new BigDecimal("81000"), new BigDecimal("19000"), new BigDecimal("800000"));
        MonthlyPayment payment3 = new MonthlyPayment(3, new BigDecimal("100000"), new BigDecimal("82000"), new BigDecimal("18000"), new BigDecimal("0"));
        PaymentSchedule paymentSchedule = new PaymentSchedule(List.of(payment1,payment2,payment3));
        assertThat(paymentSchedule.totalInterest()).isEqualByComparingTo(new BigDecimal("57000"));
    }

}
