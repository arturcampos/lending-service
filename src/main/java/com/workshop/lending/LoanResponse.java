package com.workshop.lending;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanResponse(
        String id,
        String memberId,
        String bookId,
        LocalDate borrowedOn,
        LocalDate dueOn,
        LocalDate returnedOn,
        BigDecimal lateFee) {
    static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getMemberId(),
                loan.getBookId(),
                loan.getBorrowedOn(),
                loan.getDueOn(),
                loan.getReturnedOn(),
                loan.getLateFee());
    }
}
