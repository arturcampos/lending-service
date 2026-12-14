package com.workshop.lending;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, UUID> {
    long countByMemberIdAndReturnedOnIsNull(String memberId);

    boolean existsByBookIdAndReturnedOnIsNull(String bookId);
}