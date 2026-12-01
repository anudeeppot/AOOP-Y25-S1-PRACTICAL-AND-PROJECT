# AOOP Practicals

This directory contains the Advanced Object-Oriented Programming (AOOP) practical assignments, problem statements (PDFs), and Java implementations.

## Structure

### Practical 1
- `PRACTICAL 1/AOOP_Practical 1.pdf` — Practical 1 problem statement and documentation.

### Practical 2
- **Case Study 4 — Hotel Reservations and Date Ranges** (`PRACTICAL 2/Case_Study_4/`)
  - `CaseStudy4HotelReservations.java` — Demonstrates valid half-open date ranges (`[checkIn, checkOut)`), overlap prevention, payment guarantees, reservation lifecycle, and cancellation/refund rules.
  - `PRACTICAL 2 Case_Study_4.pdf` — Case study specification.
- **Case Study 5 — User Accounts, Email Verification and Contact Details** (`PRACTICAL 2/Case_Study_5/`)
  - `CaseStudy5UserAccounts.java` — Demonstrates value objects, email normalization, pending/verified states, one-time token expiry, account lifecycle, and duplicate email prevention.
  - `PRACTICAL 2 Case_Study_5.pdf` — Case study specification.

### Practical 3
- **Case Study 1 — Smart Parking Management System** (`PRACTICAL 3/Case_Study_1/`)
  - `CaseStudy1SmartParking.java` — Design by Contract (preconditions, postconditions, invariants), `FirstFit`, `BestFit`, and `ZoneBased` allocation strategies, contract tests, and a saboteur demonstration.
  - `Case_Study_1.pdf` — Case study specification.
- **Case Study 2 — Online Banking System** (`PRACTICAL 3/Case_Study_2/`)
  - `CaseStudy2BankingLSP.java` — Liskov Substitution Principle (LSP) with `Depositable`, `Withdrawable`, and `AbstractAccount` hierarchies.
  - `Case_Study_2.pdf` — Case study specification.
- **Case Study 3 — University Course Registration System** (`PRACTICAL 3/Case_Study_3/`)
  - `CaseStudy3CourseRegistration.java` — Interfaces, abstract classes, sealed classes, and the Interface Segregation Principle (ISP).
  - `Case_Study_3.pdf` — Case study specification.
- **Case Study 4 — E-Commerce Order Processing System** (`PRACTICAL 3/Case_Study_4/`)
  - `CaseStudy4PaymentContract.java` — Contract testing and debugging with `PaymentProcessor`, explicit result states, shared contract tests, defect demonstration, and idempotency.
  - `Case_Study_4.pdf` — Case study specification.
- **Case Study 5 — Hospital Management System** (`PRACTICAL 3/Case_Study_5/`)
  - `CaseStudy5HospitalSOLID.java` — Cost of change and SOLID principles (SRP, OCP, LSP, ISP, DIP) using Strategy, Factory, Observer, and Repository patterns.
  - `Case_Study_5.pdf` — Case study specification.

## How to Compile & Run

Each Java file is standalone and can be compiled and run from its respective directory (requires JDK 17+ for `record` and `sealed` classes):

```bash
javac <FileName>.java
java <ClassName>
```

For example:

```bash
cd "PRACTICAL 3/Case_Study_1"
javac CaseStudy1SmartParking.java
java CaseStudy1SmartParking
```
