# Parcel Management System (PMS)

A modern, production-grade enterprise microservices system and Angular 18 single-page application for comprehensive parcel logistics, automated shipment tracking, doorstep pickup scheduling, and tariff pricing.

---

## 🏛️ System Architecture

```
                    ┌──────────────────────────────┐
                    │      Angular 18 Frontend     │ (Port 4200)
                    └──────────────┬───────────────┘
                                   │
                                   ▼
                    ┌──────────────────────────────┐
                    │      Spring Cloud Gateway    │ (Port 8080)
                    └──────────────┬───────────────┘
                                   │
       ┌──────────────┬────────────┼────────────┬──────────────┬──────────────┐
       │              │            │            │              │              │
       ▼              ▼            ▼            ▼              ▼              ▼
┌──────────────┐┌───────────┐┌───────────┐┌───────────┐┌───────────┐┌──────────────┐
│ Auth Service ││ Customer  ││  Booking  ││  Payment  ││ Tracking  ││ Notification │
│ (Port 8081)  ││  Service  ││  Service  ││  Service  ││  Service  ││   Service    │
│              ││(Port 8082)││(Port 8083)││(Port 8084)││(Port 8085)││ (Port 8086)   │
└──────┬───────┘└─────┬─────┘└─────┬─────┘└─────┬─────┘└─────┬─────┘└──────────────┘
       │              │            │            │              │
       ▼              ▼            ▼            ▼              ▼
 ┌───────────┐  ┌───────────┐┌───────────┐┌───────────┐┌───────────┐
 │  auth_db  │  │customer_db││booking_db ││payment_db ││tracking_db│
 └───────────┘  └───────────┘└───────────┘└───────────┘└───────────┘
```

---

## 🚀 Technology Stack

| Layer | Technologies |
|---|---|
| **Frontend** | Angular 18 (Standalone Components, Signals, Reactive Forms, CSS Custom Properties) |
| **Backend** | Spring Boot 3.3.3, Spring Cloud (Gateway, Eureka Registry, OpenFeign/RestClient) |
| **Security** | Stateless JWT (HMAC-SHA256), BCrypt Password Hashing (Strength 12), RBAC (`ROLE_CUSTOMER`, `ROLE_OFFICER`) |
| **Database** | MySQL 8.0 per service, Flyway Database Versioning |
| **API Docs** | SpringDoc OpenAPI 3.0 / Swagger UI |
| **Containerization** | Docker Compose (Multi-container orchestration) |

---

## 📋 Port Allocations & Services

| Service | Port | Database | Responsibilities |
|---|---|---|---|
| **Service Registry (Eureka)** | `8761` | — | Microservice discovery & heartbeat monitoring |
| **API Gateway** | `8080` | — | Central reverse proxy, CORS routing, JWT pass-through |
| **Auth Service** | `8081` | `auth_db` | User authentication (US-1, US-2), registration (US-3), JWT tokens |
| **Customer Service** | `8082` | `customer_db` | Customer profiles, preferences, support contacts (US-14) |
| **Booking Service** | `8083` | `booking_db` | Booking creation (US-6, US-7), pricing engine, history (US-15, US-16), pickups (US-12) |
| **Payment Service** | `8084` | `payment_db` | Payment processing (US-8), idempotency keys, invoice data |
| **Tracking Service** | `8085` | `tracking_db` | Customer/Officer tracking (US-10, US-11), state machine status updates (US-13) |
| **Notification Service** | `8086` | — | Internal event logging for booking/payment/status events |
| **Angular Frontend** | `4200` | — | Responsive client UI with customer & officer workflows |

---

## 🔑 Default Test Credentials

The system initializes with seed accounts for instant testing:

| Role | Username (User ID) | Password | Default Redirect Page |
|---|---|---|---|
| **Customer** | `cust1` | `Password@123` | `/customer/dashboard` |
| **Officer** | `off1` | `Officer@123` | `/officer/dashboard` |

---

## 🏃 Running the Application

### Option A: Docker Compose (All Services + Databases)

```bash
# 1. Copy environment variables
cp .env.example .env

# 2. Build and start all 8 microservices & MySQL instances
docker compose up --build
```

### Option B: Local Development

1. **Start MySQL databases**: Create `auth_db`, `customer_db`, `booking_db`, `payment_db`, `tracking_db`.
2. **Build Maven Backend**:
   ```bash
   cd backend
   mvn clean compile
   ```
3. **Start Core Services** (in order):
   - `service-registry` (`http://localhost:8761`)
   - `api-gateway` (`http://localhost:8080`)
   - `auth-service`, `customer-service`, `booking-service`, `payment-service`, `tracking-service`, `notification-service`
4. **Start Frontend**:
   ```bash
   cd frontend
   npm install
   npm start
   ```
   Open `http://localhost:4200` in your browser.

---

## 📖 Feature Mapping (UI Backlog Compliance)

- **US-1 / US-2:** Customer & Officer Login with strict password rules & specific error handling
- **US-3:** Customer Self-Registration with green success acknowledgment
- **US-4:** Customer Dashboard with 6-item navigation (Home, Booking Service, Tracking, Previous Booking, Contact Support, Logout)
- **US-5:** Officer Control Center with 6-item navigation (Home, Tracking, Delivery Status, Pickup Scheduling, Previous Booking, Logout)
- **US-6:** Customer Booking Service with read-only sender pre-population and real-time pricing
- **US-7:** Officer Booking Service with editable sender fields
- **US-8:** Customer Pay Bill with non-editable bill, Credit/Debit card entry, and Booking ID confirmation
- **US-9:** Invoice View with all 12 fields and print formatting
- **US-10:** Customer Tracking by 12-digit Booking ID with timeline journey
- **US-11:** Officer Shipped Packages overview and search
- **US-12:** Officer Doorstep Pickup Scheduling with date & time coordination
- **US-13:** Officer Delivery Status Checkpoints (Picked Up, In Transit, Delivered, Returned)
- **US-14:** Customer Support with contact number, email, and address
- **US-15 / US-16:** Customer & Officer Booking History tables with Previous/Next pagination
