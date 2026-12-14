package com.workshop.lending;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoanService {
    private static final BigDecimal DAILY_FEE = new BigDecimal("0.50");
    private static final BigDecimal MAX_FEE = new BigDecimal("10.00");

    private final LoanRepository repository;
    private final Clock clock;

    public LoanService(LoanRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public LoanResponse borrow(String memberId, String bookId) {
        if (repository.countByMemberIdAndReturnedOnIsNull(memberId) >= 3) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Member already has 3 active loans");
        }
        if (repository.existsByBookIdAndReturnedOnIsNull(bookId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book is already on loan");
        }

        LocalDate borrowedOn = LocalDate.now(clock);
        Loan loan = new Loan(
                UUID.randomUUID().toString(), memberId, bookId, borrowedOn, borrowedOn.plusDays(14));
        return LoanResponse.from(repository.save(loan));
    }

    @Transactional
    public LoanResponse returnLoan(String id) {
        Loan loan = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (loan.getReturnedOn() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Loan has already been returned");
        }

        LocalDate returnedOn = LocalDate.now(clock);
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(loan.getDueOn(), returnedOn));
        BigDecimal lateFee = DAILY_FEE.multiply(BigDecimal.valueOf(lateDays)).min(MAX_FEE);
        loan.returnOn(returnedOn, lateFee);
        return LoanResponse.from(repository.save(loan));
    }
}
