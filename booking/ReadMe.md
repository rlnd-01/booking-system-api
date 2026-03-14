# Booking System API

A simple booking system built with **Kotlin, Spring Boot and PostgreSQL** that allows providers to define services and availability while customers can book time slots.

The system ensures **concurrency-safe booking**, preventing double bookings even when multiple requests happen at the same time.

---

# Features

### Provider
Providers can:

- create services
- define availability
- generate bookable time slots

### Customer
Customers can:

- view free slots
- book slots
- cancel bookings
- view their bookings

### System
The system automatically:

- generates slots from provider availability
- prevents double bookings
- frees slots again when bookings are cancelled

---

# Technical Highlights

Double booking prevention is implemented using multiple layers of protection:

- **Database row locking**


- **Transactional booking logic**


- **Database constraint**


Additionally, an **integration test with Testcontainers** demonstrates that when **10 parallel booking requests** are executed, **only one booking succeeds**.

---

# Tech Stack

- Kotlin
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Docker
- Testcontainers

---

# API Endpoints

### Slots

Create slot

Get slot


List free slots


---

### Bookings

Create booking


Cancel booking


Get bookings for a customer


---

# Example Booking Flow

1. Provider defines availability
2. System generates slots
3. Customer views free slots
4. Customer books a slot
5. Booking can be cancelled
6. Slot becomes available again

---

# Testing Concurrency

The project includes a **concurrency test** using **Testcontainers**.

The test simulates:

- 10 parallel booking attempts
- only **1 successful booking**
- remaining attempts fail with conflict

This verifies that the system prevents race conditions and double bookings.

---

# Project Status

Core functionality is implemented and tested.

The API currently exposes debug endpoints which can be replaced by production endpoints in a real system.
