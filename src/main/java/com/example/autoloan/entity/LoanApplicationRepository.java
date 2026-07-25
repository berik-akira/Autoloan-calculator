package com.example.autoloan.entity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication,Long> {
    Page<LoanApplication> findByStatus(LoanApplicationStatus status, Pageable pageable);
}
