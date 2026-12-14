package com.workshop.lending;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.jayway.jsonpath.JsonPath;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Executable version of INTENT-001, section 4. One test per acceptance
 * scenario.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class LendingAcceptanceTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @TestConfiguration
    static class TestClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(Instant.parse("2026-01-10T10:00:00Z"));
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    MutableClock clock;
    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void cleanSlate() {
        jdbc.update("DELETE FROM loans");
        clock.set(Instant.parse("2026-01-10T10:00:00Z"));
    }

    // ---------- helpers ----------
    private ResultActions borrow(String memberId, String bookId) throws Exception {
        String body = """
                {"memberId":"%s","bookId":"%s"}
                """.formatted(memberId, bookId);
        return mvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content(body));
    }

private String borrowAndGetId(String memberId, String bookId) throws Exception {
String json = borrow(memberId, bookId)
.andExpect(status().isCreated())
.andReturn().getResponse().getContentAsString();
return JsonPath.read(json, "$.id");

    private ResultActions giveBack(String loanId) throws Exception {
        return mvc.perform(post("/loans/{id}/return", loanId));
    }}

    Intent Driven
    Development with Java&Docker·
    Participant Guide Page 10

    // ---------- scenarios ----------
    @Test
    void AC1_borrowing_creates_a_loan_due_in_14_days() throws Exception {
        borrow("alice", "book-1")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.memberId").value("alice"))
                .andExpect(jsonPath("$.bookId").value("book-1"))
                .andExpect(jsonPath("$.borrowedOn").value("2026-01-10"))
                .andExpect(jsonPath("$.dueOn").value("2026-01-24"));
    }

    @Test
    void AC2_a_member_cannot_hold_more_than_3_active_loans() throws Exception {
        borrow("alice", "book-1").andExpect(status().isCreated());
        borrow("alice", "book-2").andExpect(status().isCreated());
        borrow("alice", "book-3").andExpect(status().isCreated());
        borrow("alice", "book-4").andExpect(status().isConflict());
    }

    @Test
    void AC3_a_book_can_only_be_on_loan_to_one_member() throws Exception {
        borrow("alice", "book-1").andExpect(status().isCreated());
        borrow("bob", "book-1").andExpect(status().isConflict());
    }

    @Test
    void AC4_returning_on_the_due_date_is_free() throws Exception {
        String id = borrowAndGetId("alice", "book-1");
        clock.advanceDays(14);
        giveBack(id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value("2026-01-24"))
                .andExpect(jsonPath("$.lateFee").value(0.0));
    }

    @Test
    void AC5_late_return_costs_50_cents_per_day() throws Exception {
        String id = borrowAndGetId("alice", "book-1");
        clock.advanceDays(17);
        giveBack(id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value("2026-01-27"))
                .andExpect(jsonPath("$.lateFee").value(1.5));
    }

    @Test
    void AC6_late_fee_is_capped_at_10() throws Exception {
        String id = borrowAndGetId("alice", "book-1");
        clock.advanceDays(14 + 60);
        giveBack(id)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lateFee").value(10.0));
    }

    @Test
    void AC7a_a_returned_book_can_be_borrowed_again() throws Exception {
        String id = borrowAndGetId("alice", "book-1");
        giveBack(id).andExpect(status().isOk());
        borrow("bob", "book-1").andExpect(status().isCreated());
    }

    @Test
    void AC7b_returning_a_book_frees_the_members_slot() throws Exception {
        String first = borrowAndGetId("carol", "book-1");
        borrow("carol", "book-2").andExpect(status().isCreated());
        borrow("carol", "book-3").andExpect(status().isCreated());
        borrow("carol", "book-4").andExpect(status().isConflict());
        giveBack(first).andExpect(status().isOk());
        borrow("carol", "book-4").andExpect(status().isCreated());
    }

    @Test
    void AC8a_returning_an_unknown_loan_is_404() throws Exception {
        giveBack(UUID.randomUUID().toString()).andExpect(status().isNotFound());
    }

    @Test
    void AC8b_returning_a_loan_twice_is_409() throws Exception {
        String id = borrowAndGetId("alice", "book-1");
        giveBack(id).andExpect(status().isOk());
        giveBack(id).andExpect(status().isConflict());
    }

    @Test
    void AC9_missing_or_blank_input_is_400() throws Exception {
        borrow("", "book-1").andExpect(status().isBadRequest());
        borrow("alice", " ").andExpect(status().isBadRequest());
        mvc.perform(post("/loans").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}