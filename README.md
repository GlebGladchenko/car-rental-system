# Car Rental System (Plain Java)

## Overview
A lightweight in-memory car rental system showcasing:

- Object-oriented design
- Thread-safe reservation handling
- Multi-day availability checks
- Unit tests, including concurrency scenarios

The system focuses on correctness, clarity, and concurrency control without relying on external frameworks.

---

## How to Run

Use any IDE or run via Gradle:

### Build
./gradlew build

### Run Tests
./gradlew test

---

## Design Decisions

- Inventory Model  
  Inventory is tracked per car type and per day using a date-based booking approach.

- Thread Safety  
  Concurrency is handled using per-car-type ReentrantLock instances, ensuring that:
    - Reservations for the same car type are processed sequentially
    - Reservations for different car types can proceed concurrently
    - Overbooking is prevented

- Layered Design
    - CarRentalService handles validation and business logic
    - InventoryRepository manages availability and concurrency
    - Model classes represent domain entities

- Immutable Configuration  
  Capacity is injected via constructor and treated as immutable configuration.

- In-Memory Storage  
  The system uses in-memory data structures to keep the implementation simple and focused on domain logic and correctness.

---

## Testing

The project includes unit tests covering:

- Successful reservation flow
- Overbooking scenarios
- Input validation
- Concurrent reservation attempts

Tests are written using JUnit 5 and validate both correctness and thread safety.

---

## Possible Improvements

- Add persistent storage (e.g., relational database with transactions)
- Support reservation cancellation and updates
- Introduce pricing and billing logic
- Extend to distributed systems using shared storage or distributed locking
- Add availability query APIs

---

## Summary

This project demonstrates a clean and practical approach to solving a concurrency-sensitive problem using plain Java, with an emphasis on:

- Correctness
- Maintainability
- Thoughtful design trade-offs