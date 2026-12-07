# SkillConnect REST API Documentation

All endpoints are accessible via the **API Gateway** at `http://localhost:8080`.
Protected endpoints require the header:
```
Authorization: Bearer <jwt-token>
```

---

## 1. Auth Service (`http://localhost:8081`, via Gateway `/api/auth/**`)

### Register Student
- **POST** `/api/auth/register`
- **Access:** Public
- **Request Body:**
```json
{
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "password": "Password123"
}
```
- **Response (`201 Created`):**
```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "user": {
    "id": 3,
    "name": "Aarav Sharma",
    "email": "aarav@example.com",
    "role": "STUDENT"
  }
}
```

### Login
- **POST** `/api/auth/login`
- **Access:** Public
- **Request Body:**
```json
{
  "email": "student@skillconnect.com",
  "password": "Student@123"
}
```
- **Response (`200 OK`):** Same shape as `/api/auth/register`.
- **Errors:** `401 Unauthorized` on wrong credentials.

### Current User Profile
- **GET** `/api/auth/me`
- **Access:** Authenticated (`STUDENT` or `ADMIN`)
- **Response (`200 OK`):** `{ "id": 2, "name": "Aarav Sharma", "email": "student@skillconnect.com", "role": "STUDENT" }`

---

## 2. Course Service (`http://localhost:8082`, via Gateway `/api/courses/**`)

### List / Filter Courses
- **GET** `/api/courses`
- **Optional Query Params:** `search` (matches title, category, or trainer), `category`
- **Access:** Public

### Search Courses
- **GET** `/api/courses/search?query=spring&category=Backend`
- **Access:** Public

### List Categories
- **GET** `/api/courses/categories`
- **Access:** Public

### Get Course Details
- **GET** `/api/courses/{id}`
- **Access:** Public
- **Errors:** `404 Not Found` if course does not exist.

### Create Course
- **POST** `/api/courses`
- **Access:** `ADMIN` only (`401` if unauthenticated, `403` if `STUDENT`)
- **Request Body:**
```json
{
  "title": "Spring Boot Microservices Mastery",
  "category": "Backend",
  "description": "Build REST APIs and microservices with Spring Boot.",
  "duration": "8 Weeks",
  "trainer": "Priya Nair",
  "fee": 4999.00
}
```
- **Response (`201 Created`):** Created course object.

### Update Course
- **PUT** `/api/courses/{id}`
- **Access:** `ADMIN` only
- **Request Body:** Same as Create Course.
- **Response (`200 OK`):** Updated course object.

### Delete Course
- **DELETE** `/api/courses/{id}`
- **Access:** `ADMIN` only
- **Response (`200 OK`):** `{ "message": "Course deleted successfully" }`

---

## 3. Enrollment Service (`http://localhost:8083`, via Gateway `/api/enrollments/**`)

### Enroll in a Course
- **POST** `/api/enrollments`
- **Access:** Authenticated (`STUDENT` or `ADMIN`)
- **Microservice Call:** Verifies course existence against `course-service` (`GET /api/courses/{courseId}`) via `RestClient`.
- **Request Body:**
```json
{
  "studentId": 2,
  "courseId": 1
}
```
- **Response (`201 Created`):**
```json
{
  "id": 1,
  "studentId": 2,
  "courseId": 1,
  "enrollmentDate": "2026-12-05T14:55:00",
  "status": "ENROLLED",
  "courseTitle": "Spring Boot Microservices Mastery",
  "courseCategory": "Backend",
  "duration": "8 Weeks",
  "trainer": "Priya Nair",
  "fee": 4999.00
}
```
- **Errors:** `404 Not Found` if course doesn't exist, `409 Conflict` if already enrolled.

### Get Enrollments by Student
- **GET** `/api/enrollments/student/{studentId}`
- **Access:** Authenticated (students can view their own enrollments; `ADMIN` can view any)

### Check Enrollment Status
- **GET** `/api/enrollments/check?studentId=2&courseId=1`
- **Access:** Authenticated
- **Response (`200 OK`):** `{ "enrolled": true }`
