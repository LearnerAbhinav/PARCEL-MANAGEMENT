# System Audit & Diagnostic Report

**Project:** Parcel Management System  
**Audit Mode:** PRODUCTION AUDIT + REPAIR  
**Date:** 2026-08-25  
**Auditor:** Antigravity Engineering

---

## Executive Summary

A comprehensive architectural and functional audit of the Parcel Management System was conducted across the **Frontend (Angular 18)**, **Backend Microservices (Spring Boot 3.3.5 / Spring Cloud 2023.0.3)**, **MySQL Databases**, **Runtime Orchestration**, and **Data Consistency Pipelines**.

The audit uncovered critical integration gaps between the `booking-service` and `tracking-service`, lazy placeholder auto-generation in tracking queries, hard-coded fallback values in frontend components, missing columns in operational tables, and unaligned status lifecycles.

This document details all findings across categories **A through L**, specifies root causes, maps affected files, and defines exact repair specifications and acceptance tests.

---

## Audit Findings by Category

### A. Frontend Issues

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **FE-01** | `CustomerDashboardComponent` displays hard-coded fallback `'Customer'` / `'customer@parcelmanagement.com'` when profile API fails | `CustomerDashboardComponent.ts` caught error and assigned mock fallback object with fake email | `frontend/src/app/features/customer/dashboard/customer-dashboard.component.ts` | **HIGH** | Remove fake object fallback. Show authentic user ID from `AuthService` and display clean error/empty state if profile is unavailable | Login with `customer1`. Verify dashboard shows authentic name or `customer1` with no dummy fallback data |
| **FE-02** | `CustomerSupportComponent` displays hard-coded fake phone number `+1-800-PARCEL-HELP` and fake address if API fails | Component catches HTTP error and injects hardcoded mock contact object | `frontend/src/app/features/customer/support/customer-support.component.ts` | **MEDIUM** | Remove mock fallback object. Display neutral error/unavailable alert when API fails or when unconfigured | Open Support page without backend. Verify "Support contact information is currently unavailable" is shown without fake numbers |
| **FE-03** | `OfficerHistoryComponent` initializes form with hardcoded `'cust1'` | `fb.group` had default string `'cust1'` instead of `''` | `frontend/src/app/features/officer/history/officer-history.component.ts` | **MEDIUM** | Change default `customerId` form control initial value to `''` | Open Officer History. Verify Customer ID field is blank with placeholder |
| **FE-04** | `OfficerTrackingComponent` missing required table columns (Customer ID, Receiver Name, Booking Date) | HTML table only rendered `Booking ID`, `Current Status`, `Last Updated`, `Updated By`, `History Events` | `frontend/src/app/features/officer/tracking/officer-tracking.component.html`, `officer-tracking.component.ts` | **HIGH** | Expand table model and HTML to display all 7 mandatory columns: `Booking ID`, `Customer ID`, `Receiver Name`, `Booking Date`, `Current Status`, `Last Updated`, `Action` | Open Officer Tracking. Verify all 7 columns are present and populated with real database values |
| **FE-05** | Customer Tracking UI lacks structured milestone timeline visualization | Tracking page only displayed a raw card list of history items without a 4-milestone progressive lifecycle stepper (`BOOKED` → `PICKED_UP` → `IN_TRANSIT` → `DELIVERED` / `RETURNED`) | `frontend/src/app/features/customer/tracking/customer-tracking.component.html`, `customer-tracking.component.css` | **HIGH** | Implement enterprise progressive stepper with distinct completed, current, and pending milestone nodes | Search a booking. Verify visually complete stepper with timestamped milestone badges |

---

### B. Backend Issues

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **BE-01** | `booking-service` sets initial booking status to `CREATED` instead of `BOOKED` | `BookingServiceImpl.java` line 51 explicitly sets `booking.setStatus(BookingStatus.CREATED)` | `backend/booking-service/src/main/java/com/parcelmanagement/booking/service/BookingServiceImpl.java`, `BookingStatus.java` | **CRITICAL** | Change initial status to `BOOKED`. Align `BookingStatus` enum to the operational tracking state machine (`BOOKED`, `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, `RETURNED`, `CANCELLED`) | Create booking. Inspect database row in `booking_db.bookings`. Verify `status = 'BOOKED'` |
| **BE-02** | `booking-service` does NOT create a tracking record upon booking creation | `BookingServiceImpl.createBooking` lacks inter-service call to `tracking-service` or direct tracking event publishing | `backend/booking-service/src/main/java/com/parcelmanagement/booking/service/BookingServiceImpl.java` | **CRITICAL** | Add REST client call or direct event from `BookingServiceImpl` to `tracking-service` to initialize `TrackingRecord` with `bookingId`, `customerId`, `receiverName`, `bookingDate`, status `BOOKED`, and initial audit history entry | Create booking via API. Query `tracking_db.tracking_records`. Verify tracking record and history exist immediately |
| **BE-03** | `tracking-service` auto-creates fake tracking records on GET query for non-existent bookings | `TrackingServiceImpl.java` lines 38 & 46 used `.orElseGet(() -> createInitialTrackingRecord(bookingId, "SYSTEM", "SYSTEM"))` | `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/service/TrackingServiceImpl.java` | **CRITICAL** | Remove `.orElseGet(...)`. If booking is not found in `tracking_records`, throw `ResourceNotFoundException("Booking not found with ID: " + bookingId)` (404) | Query `/api/tracking/999999999999` with non-existent ID. Verify HTTP 404 response |
| **BE-04** | `tracking-service` lacks Customer Ownership verification (IDOR security flaw) | `getTrackingStatus` did not verify if the authenticated `CUSTOMER` owns the booking | `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/controller/TrackingController.java`, `TrackingServiceImpl.java` | **HIGH** | Check `customerId` against `authentication.getName()`. If customer does not match and role is `CUSTOMER`, throw `AccessDeniedException` (403/404) | Login as `customer1`. Search booking belonging to `cust2`. Verify 403/404 response without data leakage |
| **BE-05** | `tracking-service` does not support search by `customerId` for Officers | `TrackingRecordRepository` and `TrackingServiceImpl` only had search by `bookingId` | `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/repository/TrackingRecordRepository.java`, `TrackingServiceImpl.java` | **HIGH** | Add `customerId` field to `TrackingRecord`, create `findByCustomerId` in repository, and support combined search in `TrackingController` | Search officer tracking with `customerId=customer1`. Verify all bookings for `customer1` returned |

---

### C. Database Issues

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **DB-01** | `tracking_records` table missing `customer_id`, `receiver_name`, `booking_date` columns | V1 migration only included `id, booking_id, current_status, updated_by_user_id, last_updated_at, created_at, updated_at` | `backend/tracking-service/src/main/resources/db/migration/V1__create_tracking_tables.sql` | **CRITICAL** | Add `customer_id VARCHAR(20) NOT NULL`, `receiver_name VARCHAR(100)`, `booking_date TIMESTAMP` columns and indexes | Run `V1` migration on clean `tracking_db`. Verify schema columns exist and accept data |
| **DB-02** | `booking_db.bookings` status check constraint allowed `CREATED` instead of operational statuses | Migration defined `CONSTRAINT chk_booking_status CHECK (status IN ('CREATED', 'CONFIRMED', 'PAID', 'CANCELLED'))` | `backend/booking-service/src/main/resources/db/migration/V1__create_booking_tables.sql` | **HIGH** | Update constraint to `('BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'DELIVERED', 'RETURNED', 'CANCELLED')` | Insert booking with status `BOOKED`. Verify constraint succeeds |

---

### D. API Integration Issues

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **API-01** | Spring Cloud Gateway routed to port 8080 which collided with local Apache httpd service | Apache was listening on 8080, intercepting requests | `backend/api-gateway/src/main/resources/application.yml`, `frontend/src/app/core/constants/api-endpoints.ts` | **HIGH** | Assign Gateway to port `8088` and update frontend `API_BASE_URL` | Request `http://localhost:8088/api/auth/login`. Verify Spring Gateway response |
| **API-02** | Gateway route paths had combined comma-separated string predicates in YAML | Spring Cloud Gateway 4 does not support comma-separated paths in single predicate string | `backend/api-gateway/src/main/resources/application.yml` | **HIGH** | Separate into individual Route definitions for `/api/customers/**` and `/api/support/**` | Call `/api/support/contact` via `8088`. Verify 200 OK |

---

### E. Security Issues

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **SEC-01** | Officer role able to access Customer Booking endpoint | `@PreAuthorize` on `createBooking` allowed both roles without role validation in customer-only path | `backend/booking-service/src/main/java/com/parcelmanagement/booking/controller/BookingController.java` | **MEDIUM** | Ensure customer booking endpoint enforces `hasRole('CUSTOMER')` and officer booking endpoint enforces `hasRole('OFFICER')` | Call `/api/bookings` with Officer JWT. Verify 403 Forbidden |
| **SEC-02** | IDOR vulnerability in Customer Invoice and Tracking access | Missing ownership checks on customer tracking queries | `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/service/TrackingServiceImpl.java` | **HIGH** | Enforce ownership: `if (role.equals("CUSTOMER") && !userId.equals(record.getCustomerId())) throw AccessDeniedException` | Test with mismatched customer ID. Verify access denied |

---

### F. Requirement Violations

| ID | Issue & Observed Behavior | Root Cause | Affected File(s) | Severity | Required Fix | Acceptance Test |
|---|---|---|---|:---:|---|---|
| **REQ-01** | Tracking lifecycle states did not match UI Backlog state machine | System used `CREATED` as initial status instead of `BOOKED` | `BookingServiceImpl.java`, `BookingStatus.java`, `customer-history.component.ts` | **CRITICAL** | Standardize state machine across all services: `BOOKED` → `PICKED_UP` → `IN_TRANSIT` → `DELIVERED` / `RETURNED` | Create booking and verify history, tracking, and delivery status all display `BOOKED` |
| **REQ-02** | Officer Navigation had 7 items in some UI drafts | Navigation should strictly have 6 items per US-5 | `frontend/src/app/shared/components/header/header.component.html` | **HIGH** | Ensure Header contains strictly 6 items: `Home`, `Tracking`, `Delivery Status`, `Pickup Scheduling`, `Previous Booking`, `Logout` | Verify Header navigation in Officer portal |

---

### G. Mock/Hard-Coded Data

| ID | Location | Hard-Coded Value | Required Repair |
|---|---|---|---|
| **MOCK-01** | `CustomerDashboardComponent.ts` | Fake profile fallback object | Replace with pure backend data fetching and clean error alert |
| **MOCK-02** | `CustomerSupportComponent.ts` | Fake phone `+1-800-PARCEL-HELP` | Fetch strictly from `/api/support/contact` with configurable backend |
| **MOCK-03** | `OfficerHistoryComponent.ts` | Default form value `'cust1'` | Set default form control value to `''` |
| **MOCK-04** | `TrackingServiceImpl.java` | On-demand creation of `SYSTEM` tracking record | Throw 404 when record does not exist |

---

### H. UI/UX & Visual Consistency

| ID | Screen | Problem | Required Repair |
|---|---|---|---|
| **UI-01** | Global Application | Inconsistent container widths and scattered styles | Create unified `UI_DESIGN_SYSTEM.md` with shared CSS tokens, card layouts, table typography, and button styling |
| **UI-02** | Customer Booking | Cramped 2-column layout with dark overlay summary | Redesign into clean structured sections: 1. Sender Info (Read-only), 2. Receiver Info, 3. Parcel Details, 4. Shipping & Packaging, 5. Date & Time, 6. Additional Services, 7. Cost Summary |
| **UI-03** | Tables (History & Tracking) | Weak visual hierarchy, missing padding and pagination alignment | Apply sticky headers, consistent row spacing, right-aligned currency columns, and standard badge colors |
| **UI-04** | Loading/Empty States | Blank areas when data is loading or empty | Add explicit loading spinners, empty state illustrations/text, and error alert banners across all views |

---

### I. Tracking & Data-Flow Pipeline

#### Trace of Current Broken Flow:
```
Angular Booking UI 
       ↓ (POST /api/bookings)
API Gateway (:8088)
       ↓
Booking Service (:8083) ──> Saves in booking_db (status = CREATED)
                                 ❌ (NO call to tracking-service)
                                 ❌ (tracking_db has NO record)
Angular Tracking UI 
       ↓ (GET /api/tracking/:id)
API Gateway (:8088)
       ↓
Tracking Service (:8085) ──> Not found in tracking_db 
                                 ❌ (Auto-generates dummy record with SYSTEM user)
```

#### Required Authoritative Flow:
```
Angular Booking UI 
       ↓ (POST /api/bookings)
API Gateway (:8088)
       ↓
Booking Service (:8083) ──> 1. Generates 12-digit Booking ID
                            2. Calculates authoritative Price
                            3. Saves in booking_db (status = BOOKED)
                            4. Synchronously creates TrackingRecord in tracking-service (:8085)
                                (bookingId, customerId, receiverName, bookingDate, status = BOOKED)
                            5. Returns Booking ID & Price to Angular
Angular Payment UI 
       ↓ (POST /api/payments)
Payment Service (:8084) ──> 1. Idempotency validation
                            2. Saves payment in payment_db (zero CVV storage)
                            3. Returns Payment Success & Booking ID
Angular Tracking UI 
       ↓ (GET /api/tracking/:id)
Tracking Service (:8085) ──> 1. Verifies authentication & ownership
                            2. Retrieves authoritative record from tracking_db
                            3. Returns full milestone journey & history
```

---

### J. Pricing Engine Configuration

- **Current Behavior:** Hardcoded rates in YAML without clear distinction between business default config and runtime calculations.
- **Required Fix:**
  1. Externalize all pricing parameters into a structured `@ConfigurationProperties(prefix = "pricing")` bean with validated rates (Size rates, Weight per Kg, Delivery Speed Multipliers, Packaging rates, Insurance %, Tracking flat rate).
  2. If any pricing rule is missing, throw a clean `PricingConfigurationException` resulting in HTTP 503 Service Unavailable ("Pricing configuration is currently unavailable").
  3. Frontend must NEVER calculate price on client-side; it calls `POST /api/bookings/calculate-price` and renders the server-returned `PriceBreakdown`.

---

### K. Exact Files Requiring Modification

#### Backend Services:
1. `backend/booking-service/src/main/resources/db/migration/V1__create_booking_tables.sql` (Update status check constraint)
2. `backend/booking-service/src/main/java/com/parcelmanagement/booking/model/BookingStatus.java` (Align enum to operational lifecycle)
3. `backend/booking-service/src/main/java/com/parcelmanagement/booking/service/BookingServiceImpl.java` (Set initial status to BOOKED, call tracking initialization)
4. `backend/booking-service/src/main/java/com/parcelmanagement/booking/client/TrackingClient.java` (New REST client for tracking integration)
5. `backend/tracking-service/src/main/resources/db/migration/V1__create_tracking_tables.sql` (Add customer_id, receiver_name, booking_date columns)
6. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/model/TrackingRecord.java` (Update entity with customerId, receiverName, bookingDate)
7. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/dto/TrackingCreateRequest.java` (DTO for booking-time tracking creation)
8. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/dto/TrackingResponse.java` (Include customerId, receiverName, bookingDate in response)
9. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/repository/TrackingRecordRepository.java` (Add findByCustomerId)
10. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/service/TrackingServiceImpl.java` (Remove dummy auto-generation, add ownership checks, add tracking creation endpoint)
11. `backend/tracking-service/src/main/java/com/parcelmanagement/tracking/controller/TrackingController.java` (Add POST /api/tracking endpoint, customer search query support)
12. `backend/customer-service/src/main/java/com/parcelmanagement/customer/service/SupportServiceImpl.java` (Configurable support info with clean fallback)

#### Frontend (Angular 18):
13. `frontend/src/app/core/models/tracking.model.ts` (Update TrackingResponse with customerId, receiverName, bookingDate)
14. `frontend/src/app/core/models/booking.model.ts` (Update BookingStatus and history models)
15. `frontend/src/app/features/customer/dashboard/customer-dashboard.component.ts` (Remove mock fallback, fetch real customer profile)
16. `frontend/src/app/features/customer/dashboard/customer-dashboard.component.html` (Redesign dashboard with real summaries and clean empty states)
17. `frontend/src/app/features/customer/booking/customer-booking.component.html` & `.ts` (Structured responsive 8-section layout)
18. `frontend/src/app/features/customer/tracking/customer-tracking.component.html` & `.ts` (Enterprise 4-milestone stepper with real status colors)
19. `frontend/src/app/features/customer/history/customer-history.component.html` & `.ts` (Clean 7-column table with backend pagination)
20. `frontend/src/app/features/customer/support/customer-support.component.ts` & `.html` (Real API data, neutral unavailable state)
21. `frontend/src/app/features/officer/tracking/officer-tracking.component.html` & `.ts` (7-column table, search by Booking ID and Customer ID)
22. `frontend/src/app/features/officer/history/officer-history.component.ts` & `.html` (Remove hardcoded form values, real backend filtering)
23. `frontend/src/app/features/officer/delivery-status/delivery-status.component.ts` & `.html` (Strict state transition enforcement)
24. `frontend/src/app/features/officer/pickup/pickup-scheduling.component.ts` & `.html` (Real backend persistence)
25. `frontend/src/styles.css` (Unified Enterprise Design System tokens and shared component styles)

---

### L. Severity Summary

| Severity | Count | Primary Impact |
|:---:|:---:|---|
| **CRITICAL** | 4 | Cross-service data synchronization gap, fake auto-generated tracking records, unaligned lifecycle statuses |
| **HIGH** | 6 | IDOR security in tracking, missing officer table columns, mock fallback in dashboard, UI layout quality |
| **MEDIUM** | 4 | Hardcoded form defaults, mock support fallback, role enforcement separation |
| **LOW** | 2 | Typography consistency, minor badge styling |

---

## Conclusion & Action Plan

The root causes of data inconsistency and UI defects have been pinpointed. The repair phase will execute systematically in the following order:
1. **Database Schema & Migrations:** Update `tracking_db` and `booking_db` constraints and columns.
2. **Backend Inter-Service Integration:** Implement synchronous Tracking Initialization from `booking-service` to `tracking-service`, remove fake record generation, and enforce IDOR checks.
3. **Frontend Mock Elimination & API Mapping:** Remove all mock fallbacks, bind authentic profile and support data, and align data models.
4. **UI Design System & Component Redesign:** Apply the unified design system across Customer Dashboard, Booking, Tracking, History, and Officer views.
5. **End-to-End Verification:** Perform complete lifecycle testing (Register → Login → Book → Pay → Track → Officer Dispatch → History).
