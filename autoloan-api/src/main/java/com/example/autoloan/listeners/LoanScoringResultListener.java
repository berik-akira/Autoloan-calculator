package com.example.autoloan.listeners;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationRepository;
import com.example.autoloan.event.LoanApplicationScoredEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoanScoringResultListener {
    private final LoanApplicationRepository repository;
    public LoanScoringResultListener(LoanApplicationRepository repository) {
        this.repository = repository;
    }
    @KafkaListener(topics = "loan-scoring-results",groupId = "autoloan-api")
    public void listener(LoanApplicationScoredEvent event) {
        Optional<LoanApplication> saved = repository.findById(event.applicationId());

        if (saved.isEmpty()) {
            return;
        } else {
            LoanApplication application = saved.get();
            application.markScored(event.status());
            repository.save(application);
        }

    }
}
