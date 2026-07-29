package com.example.autoloan.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record LoanApplicationRequest (
        @NotBlank(message = "Укажи имя заёмщика")
        String borrowerName,

        @NotBlank(message = "Укажи модель машины")
        String carModel,

        @NotNull(message = "Укажи цену машины")
        @DecimalMin(value = "500000", message = "Цена машины должна быть от 500 000 ₸")
        @DecimalMax(value = "500000000", message = "Цена машины слишком большая")
        BigDecimal carPrice,

        @NotNull(message = "Укажи первоначальный взнос")
        @DecimalMin(value = "0", message = "Первоначальный взнос не может быть отрицательным")
        BigDecimal downPayment,

        @NotNull
        @Min(value = 12, message = "Срок должен быть от 12 месяцев")
        @Max(value = 84, message = "Срок не может быть больше 84 месяцев")
        Integer termMonths,

        @NotNull
        @DecimalMin(value = "0", message = "Не может быть ниже нуля")
        BigDecimal monthlyIncome,

        @NotNull(message = "Укажи процентную ставку")
        @DecimalMin(value = "0", message = "Ставка не может быть отрицательной")
        @DecimalMax(value = "0.5", message = "Ставка не может быть больше 50%")
        BigDecimal interestRate){}


