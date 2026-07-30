package com.example.autoloan;

import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.event.LoanApplicationCreatedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class LoanKafkaListener {

    @KafkaListener(topics = "loan-applications",groupId ="autoloan-scoring")
    public void listener(LoanApplicationCreatedEvent event) {
        BigDecimal ratio = event.monthlyPayment().divide(event.monthlyIncome(),2,RoundingMode.HALF_UP);
        LoanApplicationStatus status;
        if (ratio.compareTo(new BigDecimal("0.4"))>0) {
            status = LoanApplicationStatus.REJECTED;
        } else {
            status = LoanApplicationStatus.SCORED;
    }
        System.out.println("Application " + event.applicationId() + " scored as " + status);
    }
}
