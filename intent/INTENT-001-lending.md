# INTENT-001: Borrow and return books
- Status: Active
- Version: 2
- Owner: Library Platform Team

## 1. Purpose (why)
Library staff lose time tracking who has which book and who owes late fees.
We need a small service that is the single source of truth for loans, so staff
can lend, take back and charge late fees without spreadsheets.

## 2. Outcomes (how we know it worked)
- O1: A loan is created or rejected in a single request, no manual follow-up.
- O2: Late fees are always computed by the system, never by hand.
- O3: The service starts anywhere with one command (Docker).

## 3. Rules
- R1: Borrowing a book creates a loan that is due 14 days after the borrow date.
- R2: A member may hold at most 3 active loans at the same time.
- R3: A book can be on loan to only one member at a time.
- R4: Returning a book closes the loan and frees the book and the member's slot.
- R5: A return after the due date costs EUR 0.50 per late day, capped at EUR 10.00.
- R6: A return on or before the due date costs nothing.
- R7: An active loan may be renewed once. Renewing extends the due date by 7 days.



## 4. Acceptance scenarios
AC-1 (R1) Given today is 2026-01-10
 When alice borrows book-1
 Then 201 Created, borrowedOn = 2026-01-10, dueOn = 2026-01-24
AC-2 (R2) Given alice holds 3 active loans
 When alice borrows a 4th book
 Then 409 Conflict
AC-3 (R3) Given alice has book-1 on loan
 When bob borrows book-1
 Then 409 Conflict
AC-4 (R6) Given alice borrowed book-1 on 2026-01-10
 When she returns it on 2026-01-24 (the due date)
 Then 200 OK, returnedOn = 2026-01-24, lateFee = 0.00
AC-5 (R5) Given a loan due on 2026-01-24
 When it is returned on 2026-01-27
 Then lateFee = 1.50
AC-6 (R5) Given a loan due on 2026-01-24
 When it is returned 60 days late
 Then lateFee = 10.00 (the cap)
AC-7a (R4) Given book-1 was borrowed and returned
 When bob borrows book-1
 Then 201 Created
AC-7b (R4) Given carol holds 3 active loans and returns one
 When carol borrows another book
 Then 201 Created
AC-8a When someone returns a loan id that does not exist
 Then 404 Not Found
AC-8b When a loan is returned a second time
 Then 409 Conflict
AC-9 When memberId or bookId is missing or blank
 Then 400 Bad Request
AC-10 (R7) Given alice borrowed book-1 on 2026-01-10 (due 2026-01-24)
 When she renews the loan
 Then 200 OK and dueOn = 2026-01-31
AC-11 (R7) Given a loan that was already renewed once
 When it is renewed again
 Then 409 Conflict
AC-12 (R7) Given a loan that was already returned
 When it is renewed
 Then 409 Conflict

## 5. Constraints and guardrails
- G1: Java 21, Spring Boot, PostgreSQL.
- G2: Time comes from an injected java.time.Clock, never from LocalDate.now().
- G3: Status codes: 400 invalid input, 404 unknown loan, 409 rule violation.
- G4: Runs as a non-root user in a container and exposes /actuator/health.
- G5: Acceptance tests run against a real PostgreSQL (Testcontainers), no DB mocks.

## 6. Non-goals
- No authentication, no book catalogue, no member management, no UI.

## 7. Open questions
- Q1: Should fees be recorded as paid? Out of scope for v1.