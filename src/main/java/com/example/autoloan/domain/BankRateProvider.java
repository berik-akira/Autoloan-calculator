package com.example.autoloan.domain;

import java.math.BigDecimal;

public interface BankRateProvider {
    BigDecimal getRateFor (String carModel, int termMonths);
}
