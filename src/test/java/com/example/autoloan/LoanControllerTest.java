package com.example.autoloan;

import com.example.autoloan.domain.BankRateProvider;
import com.example.autoloan.domain.MonthlyPayment;
import com.example.autoloan.domain.PaymentSchedule;
import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.dto.AutoLoanRequest;
import com.example.autoloan.service.LoanCalculatorService;
import com.example.autoloan.web.LoanController;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
public class LoanControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    BankRateProvider rateProvider;

    @MockBean
    LoanCalculatorService calculatorService;

    @Test
    public void calculate_returns200_whenRequestIsValid() throws Exception {
        when(rateProvider.getRateFor(any(), anyInt())).thenReturn(new BigDecimal("0.18"));

        MonthlyPayment payment = new MonthlyPayment(1, new BigDecimal("100000"),
                new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("0"));
        PaymentSchedule fakeSchedule = new PaymentSchedule(List.of(payment));

        when(calculatorService.calculate(any())).thenReturn(fakeSchedule);

        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);

        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.carModel").value("Toyota Camry 2024"));
    }

    @Test
    public void calculate_returns400_whenRequestIsNotValid() throws Exception {
        when(rateProvider.getRateFor(any(), anyInt())).thenReturn(new BigDecimal("0.18"));

        MonthlyPayment payment = new MonthlyPayment(1, new BigDecimal("100000"),
                new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("0"));
        PaymentSchedule fakeSchedule = new PaymentSchedule(List.of(payment));

        when(calculatorService.calculate(any())).thenReturn(fakeSchedule);

        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("-15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);

        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }
    @Test
    public void calculate_returns400_whenTermMonthLessThanMIN() throws Exception {
        when(rateProvider.getRateFor(any(),anyInt())).thenReturn(new BigDecimal("0.18"));
        MonthlyPayment payment = new MonthlyPayment(1, new BigDecimal("100000"),
                new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("0"));
        PaymentSchedule fakeSchedule = new PaymentSchedule(List.of(payment));

        when(calculatorService.calculate(any())).thenReturn(fakeSchedule);

        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 0, PaymentType.ANNUITY);
        mockMvc.perform(post("/api/loans/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }
    @Test
    public void calculate_returns400_whenTermMonthGreaterThanMAX() throws Exception {
        when(rateProvider.getRateFor(any(),anyInt())).thenReturn(new BigDecimal("0.18"));
        MonthlyPayment payment = new MonthlyPayment(1, new BigDecimal("100000"),
                new BigDecimal("80000"), new BigDecimal("20000"), new BigDecimal("0"));
        PaymentSchedule fakeSchedule = new PaymentSchedule(List.of(payment));

        when(calculatorService.calculate(any())).thenReturn(fakeSchedule);

        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 90, PaymentType.ANNUITY);
        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации"));
    }
    @Test
    public void calculate_returns400_whenDownPaymentEqualsCarPrice() throws Exception {
        when(rateProvider.getRateFor(any(),anyInt())).thenReturn(new BigDecimal("0.18"));
        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("15000000"), 60, PaymentType.ANNUITY);

        mockMvc.perform(post("/api/loans/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Если у тебя вся сумма — кредит не нужен"));
    }
    @Test
    public void calculate_returns400_whenCarModelIsMissing() throws Exception {
        AutoLoanRequest request = new AutoLoanRequest(null, new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);

        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    @Test
    public void calculate_returns400_whenPaymentTypeIsUnknown() throws Exception {
        String json = """
            {
                "carModel": "Toyota Camry 2024",
                "carPrice": 15000000,
                "downPayment": 3000000,
                "termMonths": 60,
                "paymentType": "FOO"
            }
            """;

        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void calculate_returns400_whenJsonIsBroken() throws Exception {
        String brokenJson = "{ carModel: не JSON вообще";

        mockMvc.perform(post("/api/loans/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brokenJson))
                .andExpect(status().isBadRequest());
    }
}
