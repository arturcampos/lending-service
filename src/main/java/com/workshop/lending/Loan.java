package com.workshop.lending;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String memberId;
    @Column(nullable = false)
    private String bookId;
    @Column(nullable = false)
    private LocalDate borrowedOn;
    @Column(nullable = false)
    private LocalDate dueOn;

    private LocalDate returnedOn;
    @Column(precision = 6, scale = 2)
    private BigDecimal lateFee;

    protected Loan() {
    } // required by JPA

    public Loan(String memberId, String bookId, LocalDate borrowedOn, int loanDays) {
        this.id = UUID.randomUUID();
        this.memberId = memberId;
        this.bookId = bookId;
        this.borrowedOn = borrowedOn;
        this.dueOn = borrowedOn.plusDays(loanDays);
    }

    public boolean isActive() {
        return returnedOn == null;
    }

    public void markReturned(LocalDate on, BigDecimal fee) {
        this.returnedOn = on;
        this.lateFee = fee;
    }

    public UUID getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getBookId() {
        return bookId;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }
}