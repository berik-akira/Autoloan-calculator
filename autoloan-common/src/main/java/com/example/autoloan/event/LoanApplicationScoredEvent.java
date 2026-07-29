package com.example.autoloan.event;

import com.example.autoloan.entity.LoanApplicationStatus;

public record LoanApplicationScoredEvent(
        Long applicationId,
        LoanApplicationStatus status
) {
}
