package com.workshop.lending;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, String> {
    long countByMemberIdAndReturnedOnIsNull(String memberId);

    boolean existsByBookIdAndReturnedOnIsNull(String bookId);
}
