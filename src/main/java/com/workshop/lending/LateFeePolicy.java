package com.workshop.lending;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** R5 and R6: EUR 0.50 per late day, capped at EUR 10.00. */
public final class LateFeePolicy {
    static final BigDecimal DAILY_FEE = new BigDecimal("0.50");
    static final BigDecimal MAX_FEE = new BigDecimal("10.00");

    private LateFeePolicy() {
    }

    public static BigDecimal feeFor(LocalDate dueOn, LocalDate returnedOn) {
        long daysLate = ChronoUnit.DAYS.between(dueOn, returnedOn);
        if (daysLate <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return DAILY_FEE.multiply(BigDecimal.valueOf(daysLate)).min(MAX_FEE).setScale(2);
    }
}