package com.workshop.lending;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LendingService {
    static final int LOAN_DAYS = 14;
    static final int MAX_ACTIVE_LOANS = 3; // R1
    // R2
    private final LoanRepository loans;
    private final Clock clock;

    public LendingService(LoanRepository loans, Clock clock) {
        this.loans = loans;
        this.clock = clock;
    }

    @Transactional
    public Loan borrow(String memberId, String bookId) {
        if (loans.existsByBookIdAndReturnedOnIsNull(bookId)) { // R3
            throw conflict("Book " + bookId + " is already on loan");
        }
        if (loans.countByMemberIdAndReturnedOnIsNull(memberId) >= MAX_ACTIVE_LOANS) { // R2
            throw conflict("Member " + memberId + " already has "
                    + MAX_ACTIVE_LOANS + " active loans");
        }
        return loans.save(new Loan(memberId, bookId, LocalDate.now(clock), LOAN_DAYS));
    }

    @Transactional
    public Loan giveBack(UUID loanId) {
        Loan loan = findLoan(loanId);
        if (!loan.isActive()) {
            throw conflict("Loan " + loanId + " was already returned");
        }
        LocalDate today = LocalDate.now(clock);
        loan.markReturned(today, LateFeePolicy.feeFor(loan.getDueOn(), today)); // R4-R6
        return loan;
    }

    private Loan findLoan(UUID loanId) {
        return loans.findById(loanId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found"));
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
