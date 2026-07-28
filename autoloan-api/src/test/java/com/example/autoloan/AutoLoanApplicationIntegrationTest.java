package com.example.autoloan;

import com.example.autoloan.domain.PaymentType;
import com.example.autoloan.dto.AutoLoanRequest;
import com.example.autoloan.dto.LoanCalculationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AutoLoanApplicationIntegrationTest {
    @Autowired
    TestRestTemplate restTemplate;

    @Test
    public void contextLoads() {
    }

    @Test
    public void calculate_fullPath_returnsCorrectSchedule() {
        AutoLoanRequest request = new AutoLoanRequest("Toyota Camry 2024", new BigDecimal("15000000"),
                new BigDecimal("3000000"), 60, PaymentType.ANNUITY);

        ResponseEntity<LoanCalculationResponse> response =
                restTemplate.postForEntity("/api/loans/calculate", request, LoanCalculationResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().schedule().size()).isEqualTo(60);
    }

}
