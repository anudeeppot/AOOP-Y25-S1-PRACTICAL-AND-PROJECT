# Campus Microgrid Solar Trading System

**Course:** Advance Object-Oriented Program (`25CS2205E`) — 2026–27, Term-II  
**Institution:** Koneru Lakshmaiah Education Foundation (KLH)  
**Section:** S1 | **Team:** 03  
**Faculty:** R. Sateesh Kumar

---

## Team Details & Individual Contributions

| Roll Number | Student Name | Individual Responsibility |
| :--- | :--- | :--- |
| `2520030087` | **P. Anudeep** | Domain model (buildings, meters, offers, orders) with invariant enforcement, immutable `Money` and typed IDs; offer–order matching and dynamic tariff calculation using the **Strategy** pattern. |
| `2520030131` | **P. Samrat Reddy** | Transaction and settlement workflow; trade lifecycle using the **State** pattern; sealed failure taxonomy, idempotency, exception handling, retries with backoff, and compensation/recovery of partial transactions. |
| `2520030234` | **T. Karthik** | Role interfaces and simulated implementations for smart meters, payment gateway, and relay with contract tests; **Observer**-based event notification; concurrency control and thread-safe operations on offers and balances. |

---

## Abstract

University campuses increasingly host rooftop solar installations, yet electricity generation and consumption across campus buildings are rarely aligned. Buildings with solar panels may generate surplus energy during the afternoon, while hostels, laboratories, and electric vehicle (EV) charging stations often experience higher demand at other times.

This project proposes the **Campus Microgrid Solar Trading System**, a Java-based software system for peer-to-peer energy trading between campus buildings. Buildings with surplus generation publish offers of energy credits, buildings with additional demand place purchase orders, and the system matches compatible offers and orders, calculates a tariff dynamically, and manages each trade through transaction and settlement.

The design emphasizes reliability by design:
- Preventing a building from selling more energy than its measured available surplus.
- Keeping financial calculations exact using an immutable `Money` type in paise (`long`) rather than floating-point numbers.
- Guarding against duplicate charges using idempotency keys.
- Handling smart meter, payment, and relay failures through a sealed failure taxonomy, bounded retries with backoff, and saga-based compensation/recovery.
- Ensuring thread-safe concurrent trading so shared offers and balances remain consistent.

**Keywords:** Peer-to-Peer Energy Trading, Campus Microgrid, Rooftop Solar, Object-Oriented Design, Design Patterns, Transaction Consistency, Concurrency Control

---

## Problem Statement & Challenges

A university campus has buildings with complementary energy profiles, but no structured way to transfer surplus energy locally. Peer-to-peer trading between buildings introduces five key software challenges:

1. **Supply Validity:** No building may sell more energy than its measured surplus, even across multiple open offers.
2. **Financial Accuracy:** Tariffs and settlement amounts must be exact, with no duplicate charges.
3. **Device & Service Failures:** Smart meters, payment gateways, or relays may fail mid-trade.
4. **Concurrency:** Multiple buildings may attempt to buy from the same offer or update the same balance simultaneously.
5. **Partial Completion:** An interrupted trade must not leave the system in an inconsistent state.

---

## Objectives

1. **Domain Model:** Model buildings, smart meters, energy offers, purchase orders, and trades with enforced business invariants.
2. **Matching & Settlement:** Pair compatible offers and orders, calculate tariffs dynamically, and settle each trade exactly once.
3. **Fault Handling:** Handle meter, payment, and relay failures using idempotency keys, retries with backoff, circuit breakers, and compensation.
4. **Consistency:** Keep offers and balances consistent under concurrent trading using thread-safe operations in a modular architecture.

---

## Proposed Trading Workflow

1. **Surplus Reporting:** Smart meter readings determine each building's available surplus.
2. **Offers & Orders:** Surplus buildings publish energy credit offers within their limit; demand buildings place purchase orders.
3. **Matching:** Compatible offers and orders are matched, and the matched quantity is reserved to prevent overselling.
4. **Tariff Calculation:** A tariff is calculated dynamically for each match (`minPrice <= tariff <= maxPrice`).
5. **Transaction & Settlement:** Payment, energy transfer through the relay, and settlement run as tracked steps of a single transaction.

---

## Object-Oriented Design & Patterns

| Concept / Pattern | Purpose in the Project |
| :--- | :--- |
| **Encapsulation, Immutability & Invariants** | `Money` (in paise), `EnergyQty`, typed IDs (`BuildingId`, `OfferId`, `OrderId`, `TradeId`), and `EnergyAccount` enforce valid states in constructors. |
| **Interfaces, Abstraction & LSP** | `SmartMeter`, `PaymentGateway`, and `Relay` role interfaces (ports) allow real or simulated adapters to pass shared contract tests. |
| **SOLID & Dependency Inversion** | Separates domain logic (ports) from infrastructure (adapters) across matching, tariff, and settlement modules. |
| **Strategy Pattern** | `TariffStrategy` supports interchangeable dynamic tariff calculation policies. |
| **Observer Pattern** | `TradeEventListener` publishes trade and failure events without allowing listeners to mutate trade state. |
| **State Pattern** | `TradeState` (`Created`, `Paid`, `Delivered`, `Settled`, `Failed`, `Compensated`) models legal trade lifecycle transitions. |
| **Idempotency, Retries & Saga** | `SettlementService` uses `IdempotencyKey` to prevent double charges and compensates failed steps in reverse. |
| **Concurrency Control** | Per-offer locks, atomics, and optimistic versioning (`long version`) prevent overselling under concurrent trades. |

---

## Tools & Scope

- **Language:** Java 17+ (records, sealed classes/interfaces)
- **Testing:** JUnit 5
- **Editor:** VS Code
- **Version Control:** Git & GitHub

> **Scope Note:** This project focuses on low-level and high-level object-oriented design in Java. Smart meters, payment services, and relays are simulated through interfaces; physical hardware integration, front-end UI, and external frameworks are outside the scope.

---

## Documents in This Folder

- [`Campus Microgrid Solar Trading System_Abstract.pdf`](./Campus%20Microgrid%20Solar%20Trading%20System_Abstract.pdf) — Official project abstract submission form.
- [`Campus_Microgrid_Solar_Trading_System_ppt.pdf`](./Campus_Microgrid_Solar_Trading_System_ppt.pdf) — First review presentation slides.
