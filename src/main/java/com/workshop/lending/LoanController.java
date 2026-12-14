package com.workshop.lending;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loans")
public class LoanController {
    public record BorrowRequest(@NotBlank String memberId, @NotBlank String bookId) {
    }

    public record LoanResponse(UUID id, String memberId, String bookId,
            LocalDate borrowedOn, LocalDate dueOn,
            LocalDate returnedOn, BigDecimal lateFee) {
        static LoanResponse from(Loan loan) {
            return new LoanResponse(loan.getId(), loan.getMemberId(), loan.getBookId(),
                    loan.getBorrowedOn(), loan.getDueOn(),
                    loan.getReturnedOn(), loan.getLateFee());
        }
    }

    private final LendingService service;

    public LoanController(LendingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)

    public LoanResponse borrow(@Valid @RequestBody BorrowRequest request) {
        return LoanResponse.from(service.borrow(request.memberId(), request.bookId()));
    }

    @PostMapping("/{id}/return")
    public LoanResponse giveBack(@PathVariable UUID id) {
        return LoanResponse.from(service.giveBack(id));
    }
}