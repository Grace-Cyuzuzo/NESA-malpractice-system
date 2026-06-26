# NESA Malpractice Reporting and Investigation Management System

> **Course:** Best Programming Practices and Design Patterns (SENG 8240)  
> **University:** Adventist University of Central Africa (AUCA)  
> **Faculty:** Faculty of Information Technology — Software Engineering  
> **Instructor:** RUTARINDWA JEAN PIERRE  
> **Academic Year:** 2025/2026, Semester II  

---

## Table of Contents

- [Project Overview](#project-overview)
- [Case Study](#case-study)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Design Pattern](#design-pattern)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Database Setup](#database-setup)
- [How to Run the Project](#how-to-run-the-project)
- [Default User Accounts](#default-user-accounts)
- [User Roles and Access](#user-roles-and-access)
- [Application URLs](#application-urls)
- [How to Stop the Application](#how-to-stop-the-application)

---

## Project Overview

The **NESA Malpractice Reporting and Investigation Management System** is a web-based
prototype developed as a final exam project for the Best Programming Practices and Design
Patterns course. It digitizes the entire malpractice reporting and investigation workflow
at NESA — replacing the current manual, paper-based process with a centralized, role-based
digital platform.

The system allows invigilators, head teachers, and district inspectors to report examination
malpractice incidents online in real time, and enables NESA officers to review, investigate,
update case status, and issue final sanction decisions.

---

## Case Study

**Organization:** NESA — National Examination and School Inspection Authority  
**Location:** Remera, Kigali, Rwanda  
**Website:** https://www.nesa.gov.rw  

NESA is a non-commercial public institution established in 2020 by Presidential Order
No. 121/01 of 15/10/2020. It manages national examinations at the P6, S3, and S6 levels
across all 30 districts of Rwanda. Currently, malpractice reporting is done manually
through paper-based reports — this system solves that problem.

---

## Features

### For Invigilators
- Submit malpractice incident reports online
- View all submitted reports and their current status

### For Head Teachers
- Submit malpractice reports
- View and review submitted reports from their school

### For District Inspectors
- Submit district-level malpractice reports
- View all reports in the system

### For NESA Officers
- View all submitted reports with filtering by status and district
- Open investigations and assign investigators
- Update case status (PENDING → UNDER_INVESTIGATION → RESOLVED/DISMISSED)
- Record final sanction decisions
- View national malpractice statistics dashboard

### For System Administrators
- Create and manage user accounts
- Assign roles to users
- Activate or deactivate user accounts
- Access all system features

---

## Technology Stack

| Layer | Technology |
|---|---|
| Programming Language | Java 21 |
| Framework | Spring Boot 3.5.x |
| Security | Spring Security 6 |
| Database ORM | Spring Data JPA / Hibernate |
| Database | PostgreSQL 17 |
| Template Engine | Thymeleaf |
| Build Tool | Apache Maven 3.9.x |
| IDE | VS Code with Java Extension Pack |
| Frontend | HTML5, CSS3 (inline styles) |

---

## Design Pattern

This project applies the **MVC (Model-View-Controller)** design pattern throughout:

| Layer | Role | Files |
|---|---|---|
| **Model** | Represents data and maps to the database | `MalpracticeReport.java`, `User.java` |
| **View** | HTML pages the user sees in the browser | All files in `templates/` folder |
| **Controller** | Handles HTTP requests and connects Model to View | `ReportController.java`, `AdminController.java` |
| **Service** | Contains business logic rules | `ReportService.java`, `CustomUserDetailsService.java` |
| **Repository** | Talks directly to the PostgreSQL database | `ReportRepository.java`, `UserRepository.java` |

---

## Project Structure

```
malpractice/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/nesa/malpractice/
│       │       ├── config/
│       │       │   ├── SecurityConfig.java        ← Spring Security + role rules
│       │       │   └── DataInitializer.java        ← Creates default users on startup
│       │       ├── controller/
│       │       │   ├── ReportController.java       ← 12 HTTP endpoints
│       │       │   └── AdminController.java        ← User management endpoints
│       │       ├── model/
│       │       │   ├── MalpracticeReport.java      ← Report entity (15 fields)
│       │       │   └── User.java                   ← User entity (6 fields)
│       │       ├── repository/
│       │       │   ├── ReportRepository.java       ← JPA queries for reports
│       │       │   └── UserRepository.java         ← JPA queries for users
│       │       ├── service/
│       │       │   ├── ReportService.java          ← Business logic (6 methods)
│       │       │   └── CustomUserDetailsService.java ← Authentication service
│       │       └── MalpracticeApplication.java     ← Main entry point
│       └── resources/
│           ├── templates/
│           │   ├── login.html                      ← Login page
│           │   ├── register.html                   ← Registration page
│           │   ├── dashboard-admin.html            ← Admin dashboard
│           │   ├── dashboard-officer.html          ← NESA Officer dashboard
│           │   ├── dashboard-inspector.html        ← District Inspector dashboard
│           │   ├── dashboard-teacher.html          ← Head Teacher dashboard
│           │   ├── dashboard-invigilator.html      ← Invigilator dashboard
│           │   ├── submit-report.html              ← Report submission form
│           │   ├── reports-list.html               ← All reports with filters
│           │   ├── report-detail.html              ← Single report + investigation
│           │   ├── statistics.html                 ← Statistics dashboard
│           │   └── admin-dashboard.html            ← User management page
│           └── application.properties             ← Database configuration
└── pom.xml                                         ← Maven dependencies
```

---

## Prerequisites

Make sure the following tools are installed before running the project:

| Tool | Version | Check Command |
|---|---|---|
| Java JDK | 21 or higher | `java -version` |
| Apache Maven | 3.9 or higher | `mvn -version` |
| PostgreSQL | 15 or 17 | `psql --version` |
| Git | Any | `git --version` |

---

## Database Setup

**Step 1 — Open PostgreSQL terminal:**

```powershell
psql -U postgres -h localhost
```

**Step 2 — Create the database:**

```sql
CREATE DATABASE nesa_malpractice_db;
```

**Step 3 — Exit PostgreSQL:**

```sql
\q
```

**Step 4 — Update your database password in the config file:**

Open `src/main/resources/application.properties` and update this line:

```properties
spring.datasource.password=YOUR_POSTGRES_PASSWORD_HERE
```

Replace `YOUR_POSTGRES_PASSWORD_HERE` with your actual PostgreSQL password.

> **Note:** Spring Boot will automatically create all required database tables
> (`malpractice_reports` and `users`) when the application starts for the first time.
> You do NOT need to run any SQL scripts manually.

---

## How to Run the Project

**Step 1 — Open VS Code and navigate to the project folder:**

```powershell
cd E:\malpractice\malpractice
```

> Make sure you are in the folder that directly contains `pom.xml`.
> You can verify by running: `dir pom.xml`

**Step 2 — Build the project:**

```powershell
mvn clean install -DskipTests
```

Wait for **BUILD SUCCESS** before proceeding.

**Step 3 — Run the application:**

```powershell
mvn spring-boot:run
```

**Step 4 — Wait for this message in the terminal:**

```
Started MalpracticeApplication in X.XXX seconds
```

**Step 5 — Open your browser and go to:**

```
http://localhost:8080
```

You will be automatically redirected to the login page.

---

## Default User Accounts

These accounts are created automatically when the application starts for the first time:

| Role | Username | Password |
|---|---|---|
| System Admin | `admin` | `admin123` |
| NESA Officer | `nesa.officer` | `officer123` |
| District Inspector | `inspector` | `inspector123` |
| Head Teacher | `headteacher` | `teacher123` |
| Invigilator | `invigilator` | `invigilator123` |

> **Tip:** Login as `admin` first to create additional user accounts or to change passwords
> via the Manage Users page at `http://localhost:8080/admin`.

---

## User Roles and Access

| Role | Pages Accessible |
|---|---|
| `ROLE_ADMIN` | Dashboard, All Reports, Statistics, Manage Users, Submit Report |
| `ROLE_NESA_OFFICER` | Dashboard, All Reports, Report Detail (investigate/sanction), Statistics |
| `ROLE_DISTRICT_INSPECTOR` | Dashboard, Submit Report, View Reports |
| `ROLE_HEAD_TEACHER` | Dashboard, Submit Report, View Reports |
| `ROLE_INVIGILATOR` | Dashboard, Submit Report, View Reports |

---

## Application URLs

| URL | Description | Access |
|---|---|---|
| `http://localhost:8080/` | Home — redirects to dashboard | All logged-in users |
| `http://localhost:8080/login` | Login page | Public |
| `http://localhost:8080/register` | Create new account | Public |
| `http://localhost:8080/dashboard` | Role-based dashboard | All logged-in users |
| `http://localhost:8080/reports` | View all reports | All logged-in users |
| `http://localhost:8080/reports/new` | Submit new report | Invigilator, Head Teacher, District Inspector |
| `http://localhost:8080/reports/{id}` | View report detail | All logged-in users |
| `http://localhost:8080/statistics` | Statistics dashboard | NESA Officer, Admin |
| `http://localhost:8080/admin` | Manage users | Admin only |

---

## How to Stop the Application

In your VS Code terminal, press:

```
Ctrl + C
```

Then confirm by typing `Y` and pressing Enter.

---

## Google Java Style Guide

This project follows the [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html):

- Class names use **PascalCase** — e.g. `MalpracticeReport`, `ReportService`
- Method names use **camelCase** — e.g. `submitReport()`, `getAllReports()`
- Constants use **UPPER_SNAKE_CASE** — e.g. `PENDING`, `UNDER_INVESTIGATION`
- Every class has a **Javadoc comment** explaining its purpose
- Every method has a **Javadoc comment** with `@param` and `@return` tags
- Code is divided into focused classes — each class handles **one responsibility**
- No unnecessary code or over-commenting on obvious logic

---

*NESA Malpractice Reporting and Investigation Management System — AUCA, Kigali, Rwanda, 2026*
