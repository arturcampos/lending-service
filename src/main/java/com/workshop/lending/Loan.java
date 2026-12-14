package com.workshop.lending;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
class Loan {
    @Id
    private String id;

    @Column(nullable = false)
    private String memberId;

    @Column(nullable = false)
    private String bookId;

    @Column(nullable = false)
    private LocalDate borrowedOn;

    @Column(nullable = false)
    private LocalDate dueOn;

    private LocalDate returnedOn;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal lateFee = new BigDecimal("0.00");

    protected Loan() {}

    Loan(String id, String memberId, String bookId, LocalDate borrowedOn, LocalDate dueOn) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    String getId() {
        return id;
    }

    String getMemberId() {
        return memberId;
    }

    String getBookId() {
        return bookId;
    }

    LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    LocalDate getDueOn() {
        return dueOn;
    }

    LocalDate getReturnedOn() {
        return returnedOn;
    }

    BigDecimal getLateFee() {
        return lateFee;
    }

    void returnOn(LocalDate returnedOn, BigDecimal lateFee) {
        this.returnedOn = returnedOn;
        this.lateFee = lateFee;
    }
}
