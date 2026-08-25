# API Documentation Catalog

Centralized REST API specifications for all 8 microservices accessible through the API Gateway at `http://localhost:8080`.

---

## 1. Authentication Service (`/api/auth`)

### `POST /api/auth/login`
- **Description:** Authenticates Customer or Officer. Returns JWT bearer token.
- **Access:** Public
- **Request Body:**
  ```json
  {
    "userId": "cust1",
    "password": "Password@123"
  }
  ```
- **Response `200 OK`:**
  ```json
  {
    "success": true,
    "message": "Login successful",
    "data": {
      "token": "eyJhbGciOiJIUzI1NiIsIn...",
      "userId": "cust1",
      "role": "CUSTOMER",
      "expiresInMs": 86400000
    }
  }
  ```

### `POST /api/auth/register`
- **Description:** Self-registration for new customers (US-3).
- **Access:** Public
- **Request Body:**
  ```json
  {
    "userId": "newuser123",
    "password": "Password@123",
    "confirmPassword": "Password@123",
    "customerName": "Jane Doe",
    "email": "jane@example.com",
    "countryCode": "+1",
    "mobileNumber": "9876543210",
    "address": "123 Main Street, Suite 4B",
    "zipCode": "94016",
    "postalCode": "94016",
    "preferences": {
      "mailDeliveryNotification": true,
      "smsNotification": true,
      "emailNotification": true
    }
  }
  ```
- **Response `201 Created`:**
  ```json
  {
    "success": true,
    "message": "Consumer Registration successful",
    "data": "newuser123"
  }
  ```

---

## 2. Customer Service (`/api/customers`)

### `GET /api/customers/me`
- **Description:** Retrieves authenticated customer profile for pre-populating sender info.
- **Access:** `ROLE_CUSTOMER`
- **Header:** `Authorization: Bearer <JWT>`
- **Response `200 OK`:**
  ```json
  {
    "success": true,
    "data": {
      "userId": "cust1",
      "customerName": "John Customer",
      "email": "cust1@example.com",
      "countryCode": "+1",
      "mobileNumber": "9876543210",
      "address": "123 Market St, San Francisco, CA",
      "zipCode": "94105",
      "postalCode": "94105"
    }
  }
  ```

### `GET /api/support/contact`
- **Description:** Retrieves customer support contact channels (US-14).
- **Access:** `ROLE_CUSTOMER`
- **Response `200 OK`:**
  ```json
  {
    "success": true,
    "data": {
      "contactNumber": "+1-800-PARCEL-HELP",
      "mailId": "support@parcelmanagementsystem.com",
      "address": "100 Logistics Blvd, Suite 500, Tech City, CA"
    }
  }
  ```

---

## 3. Booking Service (`/api/bookings`, `/api/pickups`)

### `POST /api/bookings`
- **Description:** Creates parcel booking (US-6 Customer / US-7 Officer).
- **Access:** `ROLE_CUSTOMER`, `ROLE_OFFICER`
- **Request Body:**
  ```json
  {
    "sender": {
      "name": "John Customer",
      "address": "123 Market St, San Francisco, CA",
      "contactDetails": "9876543210"
    },
    "receiver": {
      "name": "Jane Receiver",
      "address": "456 Mission St, San Francisco, CA",
      "pinCode": "94103",
      "contactDetails": "9876543211"
    },
    "parcelSize": "SMALL",
    "parcelWeight": 2.5,
    "contentsDescription": "Books and documents",
    "deliverySpeed": "STANDARD",
    "packagingPreference": "STANDARD",
    "pickupDate": "2026-09-01",
    "pickupTime": "10:00:00",
    "insuranceOptedIn": true,
    "trackingOptedIn": true
  }
  ```
- **Response `201 Created`:**
  ```json
  {
    "success": true,
    "message": "Booking created successfully",
    "data": {
      "bookingId": "102938475612",
      "status": "CREATED",
      "priceBreakdown": {
        "baseCost": 11.25,
        "shippingCost": 0.00,
        "packagingCost": 0.00,
        "insuranceCost": 0.56,
        "trackingCost": 2.00,
        "totalCost": 13.81
      }
    }
  }
  ```

### `POST /api/bookings/calculate-price`
- **Description:** Server-side price calculator (US-6§6, US-7§6).
- **Access:** `ROLE_CUSTOMER`, `ROLE_OFFICER`
- **Response `200 OK`:** Full price breakdown object.

### `GET /api/bookings/customer/history?page=0&size=10`
- **Description:** Paginated booking history for authenticated customer (US-15).
- **Access:** `ROLE_CUSTOMER`
- **Response `200 OK`:**
  ```json
  {
    "success": true,
    "data": {
      "content": [
        {
          "customerId": "cust1",
          "bookingId": "102938475612",
          "bookingDate": "2026-08-25T10:00:00",
          "receiverName": "Jane Receiver",
          "deliveredAddress": "456 Mission St",
          "amount": 13.81,
          "status": "PAID"
        }
      ],
      "page": 0,
      "size": 10,
      "totalElements": 1,
      "totalPages": 1,
      "hasNext": false,
      "hasPrevious": false
    }
  }
  ```

### `POST /api/pickups`
- **Description:** Officer doorstep pickup scheduling (US-12).
- **Access:** `ROLE_OFFICER`
- **Request Body:**
  ```json
  {
    "bookingId": "102938475612",
    "scheduledDate": "2026-09-02",
    "scheduledTime": "14:30:00"
  }
  ```

---

## 4. Payment Service (`/api/payments`)

### `POST /api/payments`
- **Description:** Customer mock payment processing (US-8).
- **Access:** `ROLE_CUSTOMER`
- **Request Body:**
  ```json
  {
    "bookingId": "102938475612",
    "amount": 13.81,
    "paymentMode": "CREDIT",
    "cardNumber": "4111222233334444",
    "cardHolderName": "John Customer",
    "expiryDate": "12/28",
    "cvv": "123",
    "idempotencyKey": "pay_102938475612_1724601234"
  }
  ```
- **Response `201 Created`:**
  ```json
  {
    "success": true,
    "message": "Payment Successful",
    "data": {
      "paymentId": "7d9b9a6e-4c56-42d8-bf89-9831a24d51b1",
      "bookingId": "102938475612",
      "amount": 13.81,
      "cardLastFourDigits": "4444",
      "status": "SUCCESS"
    }
  }
  ```

---

## 5. Tracking Service (`/api/tracking`)

### `GET /api/tracking/{bookingId}`
- **Description:** Real-time tracking status & milestone history (US-10, US-11).
- **Access:** `ROLE_CUSTOMER`, `ROLE_OFFICER`

### `POST /api/tracking/{bookingId}/status`
- **Description:** Officer checkpoint transition update (US-13).
- **Access:** `ROLE_OFFICER`
- **Request Body:**
  ```json
  {
    "newStatus": "IN_TRANSIT",
    "remarks": "Departed Regional Sorting Center"
  }
  ```
