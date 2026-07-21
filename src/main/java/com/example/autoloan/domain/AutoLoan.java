package com.example.autoloan.domain;

import java.math.BigDecimal;

public record AutoLoan ( String carModel,
        BigDecimal carPrice,
        BigDecimal downPayment,
        BigDecimal annualRate,
        int termMonths, PaymentType paymentType) {


    public AutoLoan(String carModel, BigDecimal carPrice, BigDecimal downPayment,
                    BigDecimal annualRate, int termMonths, PaymentType paymentType) {
        if (carPrice == null) throw new IllegalArgumentException("Стоимость автомобиля не может быть null");
        if (downPayment == null) throw new IllegalArgumentException("downPayment не может быть null");
        if (annualRate == null) throw new IllegalArgumentException("annualRate не может быть null");
        if (carModel == null ||  carModel.isBlank()) {
            throw new IllegalArgumentException("Введите данные об автомобиле");
        }
        if (carPrice.compareTo(new BigDecimal(500000)) < 0 ||
        carPrice.compareTo(new BigDecimal(500000000)) > 0) {
            throw new IllegalArgumentException("Цена должна быть больше 500000 и меньше 500000000");
        }
        if (downPayment.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Первоначальный взнос не может быть отрицательным");
        }

        if (downPayment.compareTo(carPrice) >= 0) {
            throw new IllegalArgumentException("Если у тебя вся сумма — кредит не нужен");
        }
        if (annualRate.compareTo(BigDecimal.ZERO) < 0 ||
        annualRate.compareTo(new BigDecimal("0.5")) > 0) {
            throw new IllegalArgumentException("Ставка должна быть от 0% до 50% годовых");
        }
        if (termMonths < 12 || termMonths > 84) {
            throw new IllegalArgumentException("Срок должен быть от 12 до 84 месяцев");
        }
        if (paymentType == null) {
            throw new IllegalArgumentException("Укажи тип платежа");
        }
        this.carModel = carModel;
        this.carPrice = carPrice;
        this.downPayment = downPayment;
        this.annualRate = annualRate;
        this.termMonths = termMonths;
        this.paymentType = paymentType;
    }

    public BigDecimal loanAmount() {
        return carPrice.subtract(downPayment);
    }
}
