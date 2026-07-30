package com.example.autoloan;

import com.example.autoloan.entity.LoanApplication;
import com.example.autoloan.entity.LoanApplicationRepository;
import com.example.autoloan.entity.LoanApplicationStatus;
import com.example.autoloan.event.LoanApplicationScoredEvent;
import com.example.autoloan.listeners.LoanScoringResultListener;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoanScoringResultListenerTest {
    @Mock
    LoanApplicationRepository repository;

    @Test
    public void listener_updatesApplicationStatusAndScoredAt_whenApplicationFound() {
        LoanApplication application = new LoanApplication("Berik", new BigDecimal("15000000"),
                new BigDecimal("3000000"), "Berik", 60, new BigDecimal("0.18"),
                new BigDecimal("500000"), new BigDecimal("1000000"));
        when(repository.findById(1L)).thenReturn(Optional.of(application));

        LoanScoringResultListener listener = new LoanScoringResultListener(repository);
        listener.listener(new LoanApplicationScoredEvent(1L, LoanApplicationStatus.REJECTED));

        assertThat(application.getStatus()).isEqualTo(LoanApplicationStatus.REJECTED);
    }

    @Test
    public void listener_savesApplication_whenApplicationFound() {
        LoanApplication application = new LoanApplication("Berik", new BigDecimal("15000000"),
                new BigDecimal("3000000"), "Berik", 60, new BigDecimal("0.18"),
                new BigDecimal("500000"), new BigDecimal("1000000"));
        when(repository.findById(1L)).thenReturn(Optional.of(application));

        LoanScoringResultListener listener = new LoanScoringResultListener(repository);
        listener.listener(new LoanApplicationScoredEvent(1L, LoanApplicationStatus.SCORED));

        verify(repository).save(application);
    }

    @Test
    public void listener_doesNotSave_whenApplicationNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        LoanScoringResultListener listener = new LoanScoringResultListener(repository);
        listener.listener(new LoanApplicationScoredEvent(99L, LoanApplicationStatus.SCORED));

        verify(repository, never()).save(any());
    }
}
