package com.project.loan_app.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "loans")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"user", "repayments"}) // Avoid circular reference
public class Loan {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1000.0", message = "Minimum loan amount is 1000")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "0.1", message = "Interest rate must be at least 0.1%")
    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate; // Annual interest rate in percentage
    
    @NotNull(message = "Tenure is required")
    @Min(value = 1, message = "Tenure must be at least 1 month")
    @Column(nullable = false)
    private Integer tenureMonths; // Loan tenure in months
    
    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date")
    private LocalDate endDate; // Calculated field
    
    @Column(name = "monthly_emi", precision = 15, scale = 2)
    private BigDecimal monthlyEmi; // Calculated EMI
    
    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount; // Principal + Interest
    
    @Column(name = "outstanding_balance", precision = 15, scale = 2)
    private BigDecimal outstandingBalance; // Remaining amount to be paid
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private LoanStatus status = LoanStatus.ACTIVE;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Many loans belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // One loan can have many repayments
    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Repayment> repayments;
    
    // Custom constructor for creating loan with basic info
    public Loan(BigDecimal amount, BigDecimal interestRate, Integer tenureMonths, 
                LocalDate startDate, User user) {
        this.amount = amount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.startDate = startDate;
        this.user = user;
        this.status = LoanStatus.ACTIVE;
        calculateLoanDetails();
    }
    
    // Calculate EMI, total amount, and end date
    public void calculateLoanDetails() {
        if (amount != null && interestRate != null && tenureMonths != null && startDate != null) {
            // Calculate monthly EMI using formula: P * r * (1+r)^n / ((1+r)^n - 1)
            double monthlyRate = interestRate.doubleValue() / 100 / 12;
            double emi = amount.doubleValue() * monthlyRate * 
                        Math.pow(1 + monthlyRate, tenureMonths) / 
                        (Math.pow(1 + monthlyRate, tenureMonths) - 1);
            
            this.monthlyEmi = BigDecimal.valueOf(Math.round(emi * 100.0) / 100.0);
            this.totalAmount = monthlyEmi.multiply(BigDecimal.valueOf(tenureMonths));
            this.outstandingBalance = this.totalAmount;
            this.endDate = startDate.plusMonths(tenureMonths);
        }
    }
    
    // Automatically set timestamps and calculate loan details
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateLoanDetails();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
