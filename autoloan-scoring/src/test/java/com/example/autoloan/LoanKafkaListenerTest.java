package com.example.autoloan;

import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.event.LoanApplicationCreatedEvent;
import com.example.autoloan.event.LoanApplicationScoredEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class LoanKafkaListenerTest {
    @Mock
    KafkaTemplate<String, LoanApplicationScoredEvent> template;

    @Test
    public void listener_sendsRejected_whenPaymentToIncomeRatioAboveThreshold() {
        LoanKafkaListener listener = new LoanKafkaListener(template);
        LoanApplicationCreatedEvent event = new LoanApplicationCreatedEvent(1L,
                new BigDecimal("50000"), new BigDecimal("100000"));

        listener.listener(event);

        verify(template).send("loan-scoring-results",
                new LoanApplicationScoredEvent(1L, LoanApplicationStatus.REJECTED));
    }

    @Test
    public void listener_sendsScored_whenPaymentToIncomeRatioBelowThreshold() {
        LoanKafkaListener listener = new LoanKafkaListener(template);
        LoanApplicationCreatedEvent event = new LoanApplicationCreatedEvent(2L,
                new BigDecimal("20000"), new BigDecimal("100000"));

        listener.listener(event);

        verify(template).send("loan-scoring-results",
                new LoanApplicationScoredEvent(2L, LoanApplicationStatus.SCORED));
    }

    @Test
    public void listener_sendsScored_whenPaymentToIncomeRatioExactlyAtThreshold() {
        LoanKafkaListener listener = new LoanKafkaListener(template);
        LoanApplicationCreatedEvent event = new LoanApplicationCreatedEvent(3L,
                new BigDecimal("40000"), new BigDecimal("100000"));

        listener.listener(event);

        verify(template).send("loan-scoring-results",
                new LoanApplicationScoredEvent(3L, LoanApplicationStatus.SCORED));
    }
}
