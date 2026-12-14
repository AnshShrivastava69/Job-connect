# JobConnect — Job & Internship Portal

> **3rd Year B.Tech Computer Science — Project Based Learning (PBL)**  
> A full-stack, modular monolithic web application connecting students and job seekers with tech companies offering jobs and internships.

---

## 📌 Project Overview

**JobConnect** is designed to solve the college-to-industry transition by providing a unified portal for:
- **Students & Job Seekers**: Discover verified tech jobs and internships, apply with 1-click, and track application progress in real time.
- **Employers**: Post openings, manage candidate pipelines, review applicant profiles, and update hiring statuses (`APPLIED`, `SHORTLISTED`, `REJECTED`, `ACCEPTED`).
- **Administrators**: Monitor platform health, oversee registered accounts, and analyze platform-wide hiring statistics.

Built as a **clean modular monolith** following industry-standard architecture principles (Controller-Service-Repository pattern, Stateless JWT Authentication, DTO Mapping, and JPA Hibernate ORM).

---

## 🛠️ Technology Stack

### Backend
- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 3.3.4
- **Security**: Spring Security 6 with Stateless JWT (`io.jsonwebtoken:jjwt:0.12.3`)
- **Database Access**: Spring Data JPA & Hibernate ORM
- **Database**: PostgreSQL 18
- **Productivity & Validation**: Lombok, Jakarta Validation (`@Valid`, `@NotBlank`, etc.)
- **Build Tool**: Apache Maven (bundled via IntelliJ IDEA)

### Frontend
- **Library**: React.js 18
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **Icons**: Lucide React
- **Routing**: React Router DOM v6
- **HTTP Client**: Axios (with automated JWT Bearer interceptor)

---

## 🏛️ System Architecture

```
┌────────────────────────────────────────────────────────┐
│                   React.js Frontend                    │
│      (Vite Dev Server @ http://localhost:3000)         │
└───────────────────────────┬────────────────────────────┘
                            │ HTTP / REST APIs (JSON)
                            │ Bearer <JWT Token>
┌───────────────────────────▼────────────────────────────┐
│              Spring Boot 3 Backend Server              │
│                 (@ http://localhost:8080)              │
│                                                        │
│  [ JwtAuthFilter ] ───> [ SecurityFilterChain ]        │
│                                │                       │
│  ┌─────────────────────────────▼────────────────────┐  │
│  │               Controllers (REST Endpoints)        │  │
│  │   AuthController    | JobListingController       │  │
│  │   UserController    | ApplicationController      │  │
│  │   AdminController   | HealthController           │  │
│  └─────────────────────────────┬────────────────────┘  │
│                                │                       │
│  ┌─────────────────────────────▼────────────────────┐  │
│  │               Services (Business Logic)          │  │
│  │   AuthService       | JobListingService          │  │
│  │   UserService       | ApplicationService         │  │
│  │   AdminService      | JwtService                 │  │
│  └─────────────────────────────┬────────────────────┘  │
│                                │                       │
│  ┌─────────────────────────────▼────────────────────┐  │
│  │              Spring Data JPA Repositories         │  │
│  └─────────────────────────────┬────────────────────┘  │
└───────────────────────────┬────┴───────────────────────┘
                            │ SQL Queries / Hibernate ORM
┌───────────────────────────▼────────────────────────────┐
│                   PostgreSQL Database                  │
│                     (jobconnect_db)                    │
│                                                        │
│  • users               • seeker_profiles               │
│  • employer_profiles   • job_listings                  │
│  • applications                                        │
└────────────────────────────────────────────────────────┘
```

---

## 📡 REST API Reference

### 🔐 Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user (`ROLE_SEEKER` or `ROLE_EMPLOYER`) |
| `POST` | `/api/auth/login` | Public | Authenticate user & return signed JWT token |

### 💼 Job & Internship Listings (`/api/jobs`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/jobs` | Public | Paginated list of open jobs (filterable with `?type=JOB` or `?type=INTERNSHIP`) |
| `GET` | `/api/jobs/{id}` | Public | Detailed view of a single listing |
| `GET` | `/api/jobs/my` | Employer | View listings created by logged-in employer |
| `POST` | `/api/jobs` | Employer | Create a new job or internship opening |
| `PUT` | `/api/jobs/{id}` | Employer | Update existing job listing |
| `DELETE`| `/api/jobs/{id}` | Employer/Admin | Remove a job listing |

### 📝 Applications (`/api/applications`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/applications/{jobId}` | Seeker | Submit application with cover letter |
| `GET` | `/api/applications/my` | Seeker | View all applications submitted by seeker |
| `GET` | `/api/jobs/{jobId}/applications` | Employer | View applicants for a specific opening |
| `PUT` | `/api/applications/{id}/status` | Employer | Update applicant status (`SHORTLISTED`, `REJECTED`, `ACCEPTED`) |

### 👤 Profiles & Users (`/api/users` & `/api/employers`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/users/me` | Seeker | Get logged-in seeker profile |
| `PUT` | `/api/users/me` | Seeker | Update seeker profile details |
| `GET` | `/api/employers/me` | Employer | Get logged-in employer company profile |
| `PUT` | `/api/employers/me` | Employer | Update company details |

### 🛡️ Admin Dashboard (`/api/admin`)
| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/admin/stats` | Admin | Get platform metrics (counts of users, jobs, applications) |
| `GET` | `/api/admin/users` | Admin | View paginated list of all registered accounts |

---

## 🚀 How to Run the Application

### Prerequisites
- **Java 21 JDK**
- **PostgreSQL 18** (or 15+)
- **Node.js** (v18+) & **npm**

---

### Step 1: Database Setup
1. Ensure PostgreSQL service is running on port `5432`.
2. Connect to `psql` or **DBeaver** and create the database:
   ```sql
   CREATE DATABASE jobconnect_db;
   ```
3. Verify password configuration in `backend/src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/jobconnect_db
   spring.datasource.username=postgres
   spring.datasource.password=Anshu@02
   ```

---

### Step 2: Start the Backend (Spring Boot)
Open a terminal in the `backend` folder:
```powershell
# Compile and run
mvn compile
mvn spring-boot:run
```
Or run the packaged JAR directly:
```powershell
java -jar "C:\Users\anshman shrivastava\.build\backend\target\backend-0.0.1-SNAPSHOT.jar"
```
The server will start on **`http://localhost:8080`**.

---

### Step 3: Start the Frontend (React + Vite)
Open a terminal in the `frontend` folder:
```powershell
npm install
npm run dev
```
Open **`http://localhost:3000`** in your browser.

---

## 👥 Author
- **Student Name**: Anshman Shrivastava
- **Degree**: B.Tech Computer Science & Engineering (3rd Year)
- **Course**: PBL (Project Based Learning)
