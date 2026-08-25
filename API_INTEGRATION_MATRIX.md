# API Integration Matrix

**Project:** Parcel Management System  
**Gateway Base URL:** `http://localhost:8088`  
**Authentication:** JWT Bearer Token in `Authorization: Bearer <token>` Header

---

| # | Frontend Screen | Angular Service | HTTP Method | Endpoint | Gateway Route | Target Microservice | Request DTO | Response DTO | Auth Required | Role Required | Target Database / Table | Status |
|:---:|---|---|:---:|---|---|---|---|---|:---:|:---:|---|:---:|
| 1 | Login (`/login`) | `AuthService` | `POST` | `/api/auth/login` | `lb://auth-service` | `auth-service:8081` | `LoginRequest` | `ApiResponse<AuthResponse>` | No | Public | `auth_db.users` | ✅ Verified |
| 2 | Register (`/register`) | `AuthService` | `POST` | `/api/auth/register` | `lb://auth-service` | `auth-service:8081` | `RegisterRequest` | `ApiResponse<AuthResponse>` | No | Public | `auth_db.users` | ✅ Verified |
| 3 | Customer Dashboard (`/customer/dashboard`) | `CustomerService` | `GET` | `/api/customers/me` | `lb://customer-service` | `customer-service:8082` | None | `ApiResponse<CustomerProfileDto>` | Yes | `CUSTOMER` | `customer_db.customers` | ✅ Verified |
| 4 | Customer Booking (`/customer/booking`) | `BookingService` | `POST` | `/api/bookings/calculate-price` | `lb://booking-service` | `booking-service:8083` | `PriceCalculationRequest` | `ApiResponse<BookingPrice>` | Yes | `CUSTOMER`, `OFFICER` | Config-driven Engine | ✅ Verified |
| 5 | Customer Booking (`/customer/booking`) | `BookingService` | `POST` | `/api/bookings` | `lb://booking-service` | `booking-service:8083` | `BookingRequest` | `ApiResponse<BookingResponse>` | Yes | `CUSTOMER` | `booking_db.bookings` + `tracking_db.tracking_records` | ⚠️ In Repair |
| 6 | Officer Booking (`/officer/booking`) | `BookingService` | `POST` | `/api/bookings` | `lb://booking-service` | `booking-service:8083` | `BookingRequest` | `ApiResponse<BookingResponse>` | Yes | `OFFICER` | `booking_db.bookings` + `tracking_db.tracking_records` | ⚠️ In Repair |
| 7 | Payment (`/customer/payment`) | `PaymentService` | `POST` | `/api/payments` | `lb://payment-service` | `payment-service:8084` | `PaymentRequest` | `ApiResponse<PaymentResponse>` | Yes | `CUSTOMER` (Officers forbidden: 403) | `payment_db.payments` | ✅ Verified |
| 8 | Invoice (`/customer/invoice/:id`) | `BookingService` | `GET` | `/api/bookings/{id}/invoice` | `lb://booking-service` | `booking-service:8083` | None | `ApiResponse<InvoiceResponse>` | Yes | `CUSTOMER`, `OFFICER` | `booking_db.bookings` | ✅ Verified |
| 9 | Customer Tracking (`/customer/tracking`) | `TrackingService` | `GET` | `/api/tracking/{id}` | `lb://tracking-service` | `tracking-service:8085` | None | `ApiResponse<TrackingResponse>` | Yes | `CUSTOMER` (Own), `OFFICER` | `tracking_db.tracking_records` | ⚠️ In Repair |
| 10 | Customer History (`/customer/history`) | `BookingService` | `GET` | `/api/bookings/customer/history` | `lb://booking-service` | `booking-service:8083` | Params: `page`, `size` | `ApiResponse<PagedResponse<BookingHistoryRow>>` | Yes | `CUSTOMER` | `booking_db.bookings` | ✅ Verified |
| 11 | Customer Support (`/customer/support`) | `CustomerService` | `GET` | `/api/support/contact` | `lb://customer-service` | `customer-service:8082` | None | `ApiResponse<SupportContactDto>` | Yes | `CUSTOMER` | Config-driven Service | ⚠️ In Repair |
| 12 | Officer Dashboard (`/officer/dashboard`) | `TrackingService` | `GET` | `/api/tracking/shipped` | `lb://tracking-service` | `tracking-service:8085` | None | `ApiResponse<List<TrackingResponse>>` | Yes | `OFFICER` | `tracking_db.tracking_records` | ⚠️ In Repair |
| 13 | Officer Tracking (`/officer/tracking`) | `TrackingService` | `GET` | `/api/tracking/search` | `lb://tracking-service` | `tracking-service:8085` | Params: `bookingId`, `customerId` | `ApiResponse<List<TrackingResponse>>` | Yes | `OFFICER` | `tracking_db.tracking_records` | ⚠️ In Repair |
| 14 | Delivery Status Update (`/officer/delivery-status`) | `TrackingService` | `POST` | `/api/tracking/{id}/status` | `lb://tracking-service` | `tracking-service:8085` | `StatusUpdateRequest` | `ApiResponse<TrackingResponse>` | Yes | `OFFICER` | `tracking_db.tracking_status_history` | ✅ Verified |
| 15 | Pickup Scheduling (`/officer/pickup`) | `BookingService` | `POST` | `/api/pickups/schedule` | `lb://booking-service` | `booking-service:8083` | `PickupScheduleRequest` | `ApiResponse<PickupScheduleResponse>` | Yes | `OFFICER` | `booking_db.pickup_schedules` | ✅ Verified |
| 16 | Officer History Audit (`/officer/history`) | `BookingService` | `GET` | `/api/bookings/officer/history` | `lb://booking-service` | `booking-service:8083` | Params: `customerId`, `startDate`, `endDate`, `page`, `size` | `ApiResponse<PagedResponse<BookingHistoryRow>>` | Yes | `OFFICER` | `booking_db.bookings` | ✅ Verified |
