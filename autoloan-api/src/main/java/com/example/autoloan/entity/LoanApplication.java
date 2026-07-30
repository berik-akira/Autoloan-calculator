package com.example.autoloan.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_application")
public class LoanApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ownerUserName;
    private String borrowerName;
    private BigDecimal carPrice;
    private BigDecimal downPayment;
    private Integer termMonths;
    private BigDecimal interestRate;
    private BigDecimal monthlyPayment;
    private BigDecimal monthlyIncome;

    @Enumerated(EnumType.STRING)
    private LoanApplicationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime scoredAt;

    protected LoanApplication() {
    }
    public LoanApplication(String borrowerName, BigDecimal carPrice, BigDecimal downPayment,String ownerUserName,
                           Integer termMonths, BigDecimal interestRate, BigDecimal monthlyPayment,BigDecimal monthlyIncome) {
        this.borrowerName = borrowerName;
        this.carPrice = carPrice;
        this.downPayment = downPayment;
        this.ownerUserName = ownerUserName;
        this.termMonths = termMonths;
        this.interestRate = interestRate;
        this.monthlyPayment = monthlyPayment;
        this.monthlyIncome = monthlyIncome;
        this.status = LoanApplicationStatus.NEW;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public String getBorrowerName() { return borrowerName; }
    public BigDecimal getCarPrice() { return carPrice; }
    public BigDecimal getDownPayment() { return downPayment; }
    public String getOwnerUserName(){return ownerUserName; }
    public Integer getTermMonths() { return termMonths; }
    public BigDecimal getInterestRate() { return interestRate; }
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public BigDecimal getMonthlyIncome() {return monthlyIncome;}
    public LoanApplicationStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getScoredAt() { return scoredAt; }
    public void markScored(LoanApplicationStatus status) {
        this.status = status;
        this.scoredAt = LocalDateTime.now();
    }
}
