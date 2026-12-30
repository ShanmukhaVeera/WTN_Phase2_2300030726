# EstateHub — Real Estate Property Management System (Capstone Project 15)

A full-stack **Real Estate Property Management System** developed according to the **Capstone Project Case Study (Project 15)** using **React JS**, **Spring Boot 3.3 Microservices**, **Spring Cloud (Eureka + API Gateway)**, **Spring Security & JWT (RBAC)**, **MySQL (Database-per-Service)**, **Apache Kafka (KRaft Event Messaging)**, **Swagger/OpenAPI**, and **JUnit 5 + Mockito**.

---

## Problem Statement

Develop a real estate platform where property owners and agents can list properties, while customers can search, view, and submit enquiries for buying or renting properties.

### Case Study Scenario
> A customer searches for a **2BHK apartment in Vijayawada**, views property details and location landmarks, submits an enquiry, and schedules a site visit with the property agent.

---

## All 9 Functional Modules Implemented

| # | Functional Module | Where It Lives |
|---|---|---|
| 1 | Customer and Agent Registration | `/register`, `/login` → `AuthService` (8081) + `UserService` (8082) |
| 2 | Property Listing Management | `/dashboard` (My Listings tab) → `PropertyService` (8083) |
| 3 | Property Image Upload | Image Upload modal in Agent Dashboard (multipart JPG/PNG/WEBP) → `PropertyService` |
| 4 | Property Search and Filtering | `/properties` (keyword, city, locality, type, BHK, furnishing, price, sort, pagination) → `SearchService` (8084) |
| 5 | Location-Based Property Details | `/properties/:id` (gallery, specs, amenities, landmarks, embedded OpenStreetMap) |
| 6 | Property Enquiry Management | Property Details enquiry form + Dashboard Replies/Close → `EnquiryService` (8085) |
| 7 | Site Visit Scheduling | Date & time-slot picker with conflict detection (409) + Confirm/Reschedule/Complete/Cancel → `VisitService` (8086) |
| 8 | Rental and Sale Management | Agreements tab (PENDING → ACTIVE/COMPLETED/CANCELLED auto-updating property status to RENTED/SOLD/AVAILABLE) → `PropertyService` |
| 9 | Admin Dashboard | `/admin` (KPIs, Recharts graphs, property verification/featured, Kafka reindex, search sync, user controls, Kafka event audit log) |

---

## Microservices Architecture

```
React 18 + Vite Frontend (5173)
            │
            ▼
Spring Cloud API Gateway (8080)  ──►  Eureka Discovery Server (8761)
   (Routing, CORS, JWT Filter)
            │
  ┌─────────┼─────────┬──────────────┬──────────────┬──────────────┬──────────────────┐
  ▼         ▼         ▼              ▼              ▼              ▼                  ▼
Auth     User     Property       Search        Enquiry         Visit           Notification
(8081)  (8082)     (8083)        (8084)         (8085)        (8086)              (8087)
  │         │         │              │              │              │                  │
MySQL     MySQL     MySQL          MySQL          MySQL          MySQL              MySQL
(auth)   (users) (properties)   (search)     (enquiries)      (visits)        (notifications)
  │         ▲         │              ▲              │              │                  ▲
  └─────────┴─────────┴── Apache Kafka (9092, KRaft) ──────────────┴──────────────────┘
              user.registered · property.events · enquiry.events · visit.events · transaction.events
```

### Service Ports, Databases & Swagger UI

| Service | Port | MySQL Database | Swagger UI |
|---|---|---|---|
| `discovery-server` | `8761` | — | [Eureka Dashboard](http://localhost:8761) |
| `api-gateway` | `8088` *(override with `API_GATEWAY_PORT`)* | — | [Gateway Health](http://localhost:8088/actuator/health) |
| `auth-service` | `8089` *(override with `AUTH_SERVICE_PORT`)* | `realestate_auth` | http://localhost:8089/swagger-ui.html |
| `user-service` | `8082` | `realestate_users` | http://localhost:8082/swagger-ui.html |
| `property-service` | `8083` | `realestate_properties` | http://localhost:8083/swagger-ui.html |
| `search-service` | `8084` | `realestate_search` | http://localhost:8084/swagger-ui.html |
| `enquiry-service` | `8085` | `realestate_enquiries` | http://localhost:8085/swagger-ui.html |
| `visit-service` | `8086` | `realestate_visits` | http://localhost:8086/swagger-ui.html |
| `notification-service` | `8087` | `realestate_notifications` | http://localhost:8087/swagger-ui.html |

### Apache Kafka Topics

| Topic | Producer | Consumers |
|---|---|---|
| `user.registered` | `AuthService` | `UserService`, `NotificationService` |
| `property.events` | `PropertyService` | `SearchService`, `NotificationService` |
| `enquiry.events` | `EnquiryService` | `NotificationService` |
| `visit.events` | `VisitService` | `NotificationService` |
| `transaction.events` | `PropertyService` | `NotificationService` |

---

## Demo Accounts (Seeded Automatically)

| Role | Email | Password | Notes |
|---|---|---|---|
| **ADMIN** | `admin@estatehub.com` | `Admin@123` | Full moderation, verification, reindex & Kafka audit log |
| **AGENT** | `ravi.agent@estatehub.com` | `Agent@123` | Vijayawada listings (Krishna Valley Realty) |
| **AGENT** | `priya.agent@estatehub.com` | `Agent@123` | Hyderabad & Visakhapatnam listings (Deccan Prime Estates) |
| **CUSTOMER** | `arjun.customer@estatehub.com` | `Customer@123` | Buyer/tenant for Vijayawada 2BHK case study |

---

## Repository Structure

```
Capstone_Project/
├── backend/                  # Spring Boot microservices, Docker infra, tests & scripts
│   ├── docker-compose.yml    # MySQL 8.0, Apache Kafka 3.8 (KRaft), Kafka UI
│   ├── infra/mysql/init.sql  # Auto-creates all 7 microservice databases
│   ├── start-backend.ps1     # Starts all 9 microservices in order
│   ├── pom.xml               # Maven parent reactor
│   ├── discovery-server/     # Eureka Server (8761)
│   ├── api-gateway/          # Spring Cloud Gateway + JWT filter (8088)
│   ├── auth-service/         # Auth, JWT, BCrypt (8089)
│   ├── user-service/         # Profiles & agent verification (8082)
│   ├── property-service/     # Listings, image upload, transactions (8083)
│   ├── search-service/       # Search & filtering (8084)
│   ├── enquiry-service/      # Enquiries & replies (8085)
│   ├── visit-service/        # Site visit scheduling (8086)
│   └── notification-service/ # Kafka consumers & notifications (8087)
├── frontend/                 # React 18 + Vite UI & start script
│   └── start-frontend.ps1    # Installs deps (if needed) and runs Vite dev server
└── README.md
```

---

## Quick Start Guide

### Prerequisites
- **Java 21** (`C:\Program Files\Java\jdk-21`)
- **Apache Maven 3.9+** (`mvn`)
- **Node.js 20+** and **npm**
- **Docker Desktop** (for MySQL 8.0, Apache Kafka 3.8 KRaft, and Kafka UI)

### 1. Start Infrastructure (MySQL + Kafka + Kafka UI)
```powershell
cd Capstone_Project\backend
docker compose up -d
```
- MySQL runs on `localhost:3306` (`root` / `root`) and auto-creates all 7 databases from `Capstone_Project/backend/infra/mysql/init.sql`.
- Kafka (KRaft) runs on `localhost:9092`.
- Kafka UI runs on [http://localhost:8090](http://localhost:8090).

### 2. Run Backend Unit Tests (JUnit 5 + Mockito)
```powershell
cd Capstone_Project\backend
mvn test
```

Unit test suites cover all 7 business microservices:
- `AuthServiceTest`
- `UserServiceTest`
- `PropertyServiceTest` & `TransactionServiceTest`
- `SearchServiceTest`
- `EnquiryServiceTest`
- `VisitServiceTest`
- `NotificationServiceTest`

### 3. Start Backend Microservices
Either run the helper script (opens one terminal window per service in startup order):
```powershell
cd Capstone_Project\backend
.\start-backend.ps1
```
Or start services individually using `mvn -pl <module> spring-boot:run`:
1. `discovery-server` (8761)
2. `api-gateway` (8088)
3. `auth-service` (8089), `user-service` (8082), `property-service` (8083), `search-service` (8084), `enquiry-service` (8085), `visit-service` (8086), `notification-service` (8087)

### 4. Start React Frontend
```powershell
cd Capstone_Project\frontend
.\start-frontend.ps1
# or manually:
npm install
npm run dev
```
Open **[http://localhost:5173](http://localhost:5173)** in your browser.

---

## Live Case Study Demo Steps (Viva Walkthrough)

1. Open [http://localhost:5173](http://localhost:5173) and click **"Case Study: 2BHK in Vijayawada"**.
2. Open **"Modern 2BHK Apartment near Benz Circle"**. Inspect the photo gallery, specs, amenities, landmarks, and embedded OpenStreetMap location.
3. Click **Sign In**, pick the **Customer (Arjun)** quick demo button, and return to the property.
4. Submit an **Enquiry** and **Schedule a Site Visit** (e.g., tomorrow at `10:00 AM - 11:00 AM`). Try booking the same slot again to demonstrate `409 Conflict` double-booking protection.
5. Sign in as **Agent (Ravi - VJA)** → open **Dashboard** → check **Notifications** (Kafka events!), reply to the enquiry, confirm the site visit, upload a photo to a listing, and record a Rental/Sale agreement.
6. Sign in as **Admin** → open **Admin Dashboard** → inspect Recharts analytics, verify listings/agents, trigger **Kafka Reindex**, and open the **Kafka Events** audit log tab (plus [Kafka UI](http://localhost:8090)).
