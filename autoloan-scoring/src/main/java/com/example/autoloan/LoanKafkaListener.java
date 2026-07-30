package com.example.autoloan;

import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.event.LoanApplicationCreatedEvent;
import com.example.autoloan.event.LoanApplicationScoredEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class LoanKafkaListener {
    private final KafkaTemplate<String, LoanApplicationScoredEvent> template;

    public LoanKafkaListener(KafkaTemplate<String, LoanApplicationScoredEvent> template) {
        this.template = template;
    }

    @KafkaListener(topics = "loan-applications", groupId = "autoloan-scoring")
    public void listener(LoanApplicationCreatedEvent event) {
        BigDecimal ratio = event.monthlyPayment().divide(event.monthlyIncome(), 2, RoundingMode.HALF_UP);
        LoanApplicationStatus status;
        if (ratio.compareTo(new BigDecimal("0.4")) > 0) {
            status = LoanApplicationStatus.REJECTED;
        } else {
            status = LoanApplicationStatus.SCORED;
        }
        template.send("loan-scoring-results", new LoanApplicationScoredEvent(event.applicationId(), status));
    }
}
