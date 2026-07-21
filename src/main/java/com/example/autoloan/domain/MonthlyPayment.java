package com.example.autoloan.domain;

import java.math.BigDecimal;

public record MonthlyPayment (
        int monthNumber,
        BigDecimal totalAmount,
        BigDecimal principalPart,
        BigDecimal interestPart,
        BigDecimal remainingBalance){}

//- `BigDecimal totalAmount` — сколько платим
//- `BigDecimal principalPart` — сколько идёт на тело
//- `BigDecimal interestPart` — сколько идёт на проценты
//- `BigDecimal remainingBalance` — остаток долга **после** этого платежа
//- `int monthNumber` — номер месяца

