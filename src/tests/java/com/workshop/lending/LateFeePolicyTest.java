package com.workshop.lending;

import static org.assertj.core.api.Assertions.assertThat;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Unit-level view of rules R5 and R6. */
class LateFeePolicyTest {
    private static final LocalDate DUE = LocalDate.of(2026, 1, 24);

    @ParameterizedTest(name = "{0} days late -> fee {1}")
    @CsvSource({ "0,0.00", "1,0.50", "3,1.50", "20,10.00", "21,10.00", "100,10.00" })
    void fee_is_50_cents_per_late_day_capped_at_10(int daysLate, String expectedFee) {
        BigDecimal fee = LateFeePolicy.feeFor(DUE, DUE.plusDays(daysLate));
        assertThat(fee).isEqualByComparingTo(expectedFee);
    }

    @Test
    void returning_early_costs_nothing() {
        BigDecimal fee = LateFeePolicy.feeFor(DUE, DUE.minusDays(5));
        assertThat(fee).isEqualByComparingTo("0");
    }
}