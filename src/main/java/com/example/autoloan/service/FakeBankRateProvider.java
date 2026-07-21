package com.example.autoloan.service;

import com.example.autoloan.domain.BankRateProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FakeBankRateProvider implements BankRateProvider {
    @Override
    public BigDecimal getRateFor(String carModel, int termMonths) {
        if (termMonths <= 24) return new BigDecimal("0.16");
        if (termMonths <= 48) return new BigDecimal("0.18");
        return new BigDecimal("0.20");
    }
}