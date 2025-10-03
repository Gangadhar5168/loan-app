package com.project.loan_app.model;

public enum LoanStatus {
    ACTIVE,     // Loan is active and payments are due
    COMPLETED,  // Loan fully paid
    OVERDUE,    // Payment is overdue
    DEFAULTED   // Loan defaulted
}
