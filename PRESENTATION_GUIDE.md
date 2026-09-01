# 📦 Parcel Management System - Presentation Guide

This guide provides a structured flow to present your Parcel Management System. It covers the architecture, the key user flows, and how to demonstrate each feature effectively.

## 🚀 1. Introduction & Architecture (2-3 mins)

Start by introducing the technical foundation of the project to impress your audience.

*   **Microservices Architecture:** Mention that the backend is built using **Spring Boot** and broken down into 7 distinct microservices (`auth`, `customer`, `booking`, `payment`, `tracking`, `notification`, and `api-gateway`).
*   **Service Discovery & Routing:** Explain that you are using **Netflix Eureka** for service discovery (`service-registry`) and **Spring Cloud Gateway** (`api-gateway`) for centralized routing and load balancing.
*   **Security:** Highlight that the system uses stateless **JWT authentication**. The API Gateway handles initial routing, and each microservice validates the JWT to enforce Role-Based Access Control (RBAC).
*   **Frontend:** The UI is built with **Angular 18**, using reactive forms, Tailwind-inspired custom CSS, and a component-based architecture.
*   **Database:** You are using **H2 in-memory databases** with **Flyway** for database migrations, ensuring the schema is always consistent on startup.

---

## 🏃 2. How to Run the Project for the Demo

Make sure your project is running before you start. Use the provided PowerShell script or manual commands.

*   **Quick Start (Windows):** Open PowerShell and run `.\start-all.ps1`. This script starts Eureka first, waits for it, then starts all backend services, and finally the Angular frontend.
*   **URLs:**
    *   Frontend: `http://localhost:4200`
    *   API Gateway: `http://localhost:8088`
    *   Eureka Dashboard: `http://localhost:8761` (Show this briefly to prove microservices are registered!)

---

## 🧑‍💻 3. The Customer Flow (5-7 mins)

Demonstrate the system from the perspective of a regular user.

### A. Registration & Login (US-1, US-3)
1.  Navigate to `http://localhost:4200/register`.
2.  Fill out the registration form. Mention the validations (e.g., password complexity, mobile number format).
3.  Log in with the newly created credentials (or use the demo account: **User:** `customer1`, **Pass:** `Password@123`).

### B. Customer Dashboard (US-4)
1.  Show the dashboard. Point out the personalized greeting and the 6 main navigation cards.
2.  Explain that the dashboard provides a quick overview of recent bookings and quick actions.

### C. Booking a Parcel (US-6)
1.  Click on **"New Booking"**.
2.  **Sender Details:** Show that the sender details are *read-only* and securely auto-filled from the logged-in user's profile.
3.  **Receiver Details:** Fill in a dummy receiver name, address, and pin code.
4.  **Parcel Specs:** Select "Small", enter a weight (e.g., 2 kg).
5.  **Logistics:** Choose "Express" delivery and opt-in for Tracking.
6.  **Checkout:** Show how the price is dynamically calculated based on weight, size, and chosen options.

### D. Payment Processing (US-8)
1.  Proceed to payment.
2.  Fill in mock credit card details.
3.  **Security Note:** Explicitly mention to the audience that **CVV is never stored or logged** in the database, adhering to strict security standards.

### E. Invoice & History (US-9, US-16)
1.  After successful payment, show the **Invoice Page**. Highlight that it contains all 12 required fields and a "Print" button.
2.  Go to **History & Invoices**. Show the tabular view of past bookings.

### F. Tracking (US-10)
1.  Go to **Track Parcel**.
2.  Enter the Booking ID of the parcel you just created. Show the current status (should be "BOOKED").

---

## 👮 4. The Officer Flow (4-5 mins)

Now, demonstrate the system from the perspective of an administrative officer.

*   **Log out** and log back in as an officer (**User:** `officer1`, **Pass:** `Password@123`).

### A. Officer Dashboard (US-5)
1.  Show the Officer Dashboard. Note how it differs from the customer view (focus on operations, search, and scheduling).

### B. Officer Booking (US-7)
1.  Click **"Book Parcel (Walk-in)"**.
2.  **Crucial Difference:** Show that unlike the customer flow, the **Sender Details are editable**. Explain that this is because officers book parcels on behalf of walk-in customers who may not have accounts.

### C. Delivery Status Update (US-14)
1.  Go to **"Update Status"**.
2.  Enter the Booking ID from your earlier customer test.
3.  Update the status from `BOOKED` to `PICKED_UP` or `IN_TRANSIT`.
4.  **State Machine:** Mention that the backend enforces strict state transitions (you can't jump from `BOOKED` directly to `DELIVERED` without going through `IN_TRANSIT`).

### D. Pickup Scheduling (US-12)
1.  Go to **"Schedule Pickup"**.
2.  Enter a Booking ID and schedule a date/time for a delivery agent to pick up the parcel from the sender.

### E. Global Search & History (US-11, US-17)
1.  Show the **"Search Shipments"** feature. Officers can search any tracking ID across the entire system.
2.  Show the **"All Bookings"** history view, which allows officers to filter shipments by date ranges.

---

## 💡 5. Conclusion & Highlights (1 min)

End the presentation by summarizing the key technical achievements:

1.  **Fully Microservices Based:** 7 distinct Spring Boot services communicating securely.
2.  **Robust Security:** JWT-based stateless auth, no CVV storage, and strict role-based access control (Customers cannot access Officer endpoints, and vice versa).
3.  **Responsive UI:** A clean, modern Angular 18 frontend that works seamlessly.
4.  **Ready for Cloud:** The project includes Dockerfiles and a `docker-compose.yml`, making it ready to deploy to AWS, Azure, or GCP.

---
*Good luck with your presentation! Be confident—you have built a highly complex, enterprise-grade distributed system.*
