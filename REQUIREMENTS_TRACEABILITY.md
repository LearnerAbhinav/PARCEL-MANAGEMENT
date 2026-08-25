# Requirements Traceability Matrix

This document maps all **17 User Stories** from the UI Backlog screenshots to their corresponding Backend Endpoints, JPA Entities, Database Tables, Angular Components, and Security Guards.

---

## 📊 Matrix Overview

| SINo | Story# | Feature / Requirement | Role | Microservice | API Endpoint(s) | DB Tables | Angular Component | Security Guard |
|:---:|:---:|---|:---:|---|---|---|---|---|
| 1 | **US-1** | Customer Login | Customer | `auth-service` | `POST /api/auth/login` | `users` | `LoginComponent` | Public |
| 2 | **US-2** | Officer Login | Officer | `auth-service` | `POST /api/auth/login` | `users` | `LoginComponent` | Public |
| 3 | **US-3** | Customer Registration | Customer | `auth-service` + `customer-service` | `POST /api/auth/register` | `users`, `customers`, `customer_preferences` | `RegisterComponent` | Public |
| 4 | **US-4** | Customer Home Page (6 Nav) | Customer | `auth-service` + `customer-service` | `GET /api/auth/me`, `GET /api/customers/me` | `users`, `customers` | `CustomerDashboardComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 5 | **US-5** | Officer Home Page (6 Nav) | Officer | `auth-service` + `tracking-service` | `GET /api/auth/me`, `GET /api/tracking/shipped` | `users`, `tracking_records` | `OfficerDashboardComponent` | `authGuard`, `roleGuard(OFFICER)` |
| 6 | **US-6** | Customer Booking (Sender Read-Only) | Customer | `booking-service` + `customer-service` | `POST /api/bookings`, `POST /api/bookings/calculate-price` | `bookings`, `sender_info`, `receiver_info`, `parcel_details`, `shipping_options`, `booking_prices`, `additional_services` | `CustomerBookingComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 7 | **US-7** | Officer Booking (Sender Editable) | Officer | `booking-service` | `POST /api/bookings`, `POST /api/bookings/calculate-price` | `bookings`, `sender_info`, `receiver_info`, `parcel_details`, `shipping_options`, `booking_prices`, `additional_services` | `OfficerBookingComponent` | `authGuard`, `roleGuard(OFFICER)` |
| 8 | **US-8** | Pay Bill (Debit/Credit Card) | Customer | `payment-service` | `POST /api/payments` | `payments` | `PaymentComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 9 | **US-9** | Invoice Page (12 Fields + Print) | Customer / Officer | `booking-service` + `payment-service` | `GET /api/bookings/{id}/invoice`, `GET /api/payments/booking/{id}` | `bookings`, `receiver_info`, `parcel_details`, `shipping_options`, `booking_prices`, `payments` | `InvoiceComponent` | `authGuard` (Customer/Officer) |
| 10 | **US-10** | Customer Parcel Tracking | Customer | `tracking-service` | `GET /api/tracking/{bookingId}` | `tracking_records`, `tracking_status_history` | `CustomerTrackingComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 11 | **US-11** | Officer Parcel Tracking & Search | Officer | `tracking-service` | `GET /api/tracking/shipped`, `GET /api/tracking/search` | `tracking_records`, `tracking_status_history` | `OfficerTrackingComponent` | `authGuard`, `roleGuard(OFFICER)` |
| 12 | **US-12** | Pickup Scheduling (Officer) | Officer | `booking-service` | `POST /api/pickups`, `GET /api/pickups/{bookingId}` | `pickup_schedules`, `bookings` | `PickupSchedulingComponent` | `authGuard`, `roleGuard(OFFICER)` |
| — | **US-13** | *(Numbering Gap)* | — | — | — | — | — | — |
| 13 | **US-14** | Delivery Status Update | Officer | `tracking-service` | `POST /api/tracking/{bookingId}/status`, `GET /api/tracking/{bookingId}/history` | `tracking_records`, `tracking_status_history` | `DeliveryStatusComponent` | `authGuard`, `roleGuard(OFFICER)` |
| 14 | **US-15** | Customer Support (Contact/Email/Address) | Customer | `customer-service` | `GET /api/support/contact` | In-memory / configuration | `CustomerSupportComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 15 | **US-16** | Customer Booking History (7 Columns) | Customer | `booking-service` | `GET /api/bookings/customer/history` | `bookings`, `receiver_info`, `booking_prices` | `CustomerHistoryComponent` | `authGuard`, `roleGuard(CUSTOMER)` |
| 16 | **US-17** | Officer Booking History (Search + Dates) | Officer | `booking-service` | `GET /api/bookings/officer/history` | `bookings`, `receiver_info`, `booking_prices` | `OfficerHistoryComponent` | `authGuard`, `roleGuard(OFFICER)` |

---

## 🔒 Security & Data Privacy Constraints

1. **CVV & Card Data:** CVV is verified in memory during payment processing and is **NEVER stored, logged, or returned** in any API response. Only the last 4 digits are retained for receipt display.
2. **IDOR / BOLA Prevention:** For all customer history, tracking, and booking endpoints, ownership is validated against the authenticated user ID extracted from the verified JWT.
3. **Password Security:** All passwords stored using BCrypt hash algorithm with strength factor 12.
4. **State Machine Integrity:** Shipment checkpoint transitions strictly validate against allowed state progression (`BOOKED` -> `PICKED_UP` -> `IN_TRANSIT` -> `DELIVERED` / `RETURNED`).
