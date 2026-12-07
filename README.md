# SkillConnect — Online Training Course & Enrollment Platform

SkillConnect is a full-stack microservices application built according to the **Wipro Capstone Project (SkillConnect)** specifications. Students can browse, search, and enroll in training courses, while administrators can create, update, and delete courses.

---

## Architecture Overview

```
React JS Frontend (Vite, :5173)
        │
        ▼  REST / JSON + JWT Bearer Token
Spring Cloud API Gateway (:8080)
   ├── /api/auth/**        ──▶ Auth Service (:8081)
   ├── /api/courses/**     ──▶ Course Service (:8082)
   └── /api/enrollments/** ──▶ Enrollment Service (:8083) ──(RestClient)──▶ Course Service (:8082)
        │
        ▼  Spring Data JPA
PostgreSQL Database (skillconnect, :5432)
```

### Tech Stack
- **Frontend:** React 18, Vite, React Router DOM, CSS3
- **Backend:** Java 17, Spring Boot 3.3.5, Spring Cloud Gateway, Spring Data JPA, Spring Security, JJWT (`0.12.6`), Bean Validation
- **Database:** PostgreSQL 16
- **Testing:** JUnit 5, Mockito, Spring MockMvc

---

## Project Structure

```
skillconnect/
├── README.md
├── docker-compose.yml
├── database/
│   ├── schema.sql
│   └── seed.sql
├── docs/
│   └── API.md
├── backend/
│   ├── pom.xml
│   ├── api-gateway/        # Port 8080
│   ├── auth-service/       # Port 8081
│   ├── course-service/     # Port 8082
│   └── enrollment-service/ # Port 8083
└── frontend/               # Port 5173
```

---

## Prerequisites

- **Java 17+**
- **Maven 3.9+**
- **Node.js 18+ & npm**
- **PostgreSQL 14+** (or Docker Desktop to run `docker compose up -d`)

---

## Getting Started

### 1. Start PostgreSQL & Initialize Database

**Option A: Using Docker Compose**
```bash
docker compose up -d
```
This starts PostgreSQL on port `5432` with database `skillconnect`, username `postgres`, password `postgres`, and automatically runs `database/schema.sql` and `database/seed.sql`.

**Option B: Local PostgreSQL**
```bash
createdb skillconnect
psql -d skillconnect -f database/schema.sql
psql -d skillconnect -f database/seed.sql
```

> **Note:** `auth-service` and `course-service` also include startup `DataInitializer` beans that seed the default demo accounts and sample courses automatically if the tables are empty.

### 2. Run the Backend Microservices

From the `backend/` directory, build all modules:
```bash
cd backend
mvn clean install -DskipTests
```

Start the services in separate terminals (or background processes):
```bash
# Terminal 1 - Auth Service (8081)
cd backend/auth-service && mvn spring-boot:run

# Terminal 2 - Course Service (8082)
cd backend/course-service && mvn spring-boot:run

# Terminal 3 - Enrollment Service (8083)
cd backend/enrollment-service && mvn spring-boot:run

# Terminal 4 - API Gateway (8080)
cd backend/api-gateway && mvn spring-boot:run
```

Environment overrides supported by all services:
- `DB_URL` (default `jdbc:postgresql://localhost:5432/skillconnect`)
- `DB_USER` (default `postgres`)
- `DB_PASSWORD` (default `postgres`)
- `JWT_SECRET` (must match across `auth-service`, `course-service`, and `enrollment-service`)

### 3. Run the React Frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

---

## Default Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| **ADMIN** | `admin@skillconnect.com` | `Admin@123` |
| **STUDENT** | `student@skillconnect.com` | `Student@123` |

---

## Running Backend Tests

Run all unit and MockMvc API tests across the backend modules:
```bash
cd backend
mvn test
```

Test coverage includes:
- **`auth-service`:** Registration success, validation errors on blank/invalid fields, duplicate email conflict (`409`), login success, and invalid login (`401`).
- **`course-service`:** Listing courses, retrieving by ID (`200` / `404`), admin-only course creation (`201`), student authorization denial (`403`), and validation errors (`400`).
- **`enrollment-service`:** Enrolling a student while verifying the course via `CourseServiceClient` (`RestClient`), duplicate enrollment conflict (`409`), and retrieving student enrollments.
