# Student Management System — Project Report Outline

## 1. Problem Statement

Educational departments often track student records across disconnected spreadsheets, making updates error-prone and exposing sensitive data to unauthorized users. This project delivers a centralized, role-based web application where administrators manage student records and students self-register and maintain only their own contact information.

## 2. Objectives

- Build a clean layered Java web application combining Spring Core, Spring MVC, Jakarta Servlets, JSP/JSTL, plain JDBC, and MySQL 8.
- Separate privileges strictly between **Admin** (full student CRUD) and **Student** (self-registration, read-only profile, contact-only edit).
- Demonstrate foundational web security: BCrypt password hashing, parameterized SQL, session fixation protection, role filtering, and output escaping.
- Keep the architecture transparent and easy to trace without ORM magic or frontend frameworks.

## 3. System Design

The application follows a layered architecture separating HTTP routing, business logic, data access, and presentation:

```text
Browser
  │
  ▼
AuthFilter (/admin/*, /student/*)  ──[unauthenticated]──▶ redirect /login
  │                                ──[role mismatch]────▶ 403 error/403.jsp
  ▼
┌──────────────────────────────┬──────────────────────────────────┐
│ Exact @WebServlet mappings   │ Spring DispatcherServlet ("/")   │
│ LoginServlet  (/login)       │ AuthController    (/, /register) │
│ LogoutServlet (/logout)      │ AdminController   (/admin/**)    │
│                              │ StudentController (/student/**)  │
└──────────────┬───────────────┴──────────────────┬───────────────┘
               ▼                                  ▼
          AuthService                       StudentService
               │                                  │
               ▼                                  ▼
       AdminDao / StudentDao                  StudentDao
               └────────────────┬─────────────────┘
                                ▼
                    HikariCP DataSource → MySQL 8
```

`AppConfig` creates the `DataSource`, DAO, and service beans via explicit `@Bean` methods using constructor injection. `WebConfig` configures Spring MVC, `InternalResourceViewResolver` (`/WEB-INF/views/*.jsp`), and static resources (`/css/**`, `/js/**`). Servlets obtain `AuthService` from the Spring root context using `WebApplicationContextUtils`.

## 4. ER Diagram

```mermaid
erDiagram
    ADMINS {
        int id PK "AUTO_INCREMENT"
        varchar username UK "NOT NULL, 4-20 alphanumeric"
        varchar password_hash "NOT NULL, BCrypt"
    }

    STUDENTS {
        int student_id PK "AUTO_INCREMENT"
        varchar name "NOT NULL, max 100"
        int age "NOT NULL, CHECK 15..100"
        varchar gender "NOT NULL, Male/Female/Other"
        varchar email UK "NOT NULL, max 150"
        char mobile "NOT NULL, 10 digits"
        varchar course "NOT NULL, max 100"
        varchar address "NOT NULL, max 255"
        varchar username UK "NOT NULL, 4-20 alphanumeric"
        varchar password_hash "NOT NULL, BCrypt"
    }
```

Admins and students are intentionally stored in separate tables with no foreign key relationship between them, isolating administrative credentials from student records.

## 5. Flow Diagrams

### 5.1 Login Flow

```mermaid
flowchart TD
    A[GET /login] --> B[Read sms_user cookie & render login.jsp]
    B --> C[POST /login with role, username, password, remember]
    C --> D{Non-empty inputs & valid role?}
    D -- No --> E[Forward login.jsp with 'Invalid credentials.']
    D -- Yes --> F{Role?}
    F -- admin --> G[AuthService.authenticateAdmin]
    F -- student --> H[AuthService.authenticateStudent]
    G --> I{BCrypt match?}
    H --> I
    I -- No --> E
    I -- Yes --> J[Invalidate old session, create new session ID]
    J --> K[Store userId, username, role; 15-min timeout]
    K --> L{Remember username checked?}
    L -- Yes --> M[Set HttpOnly sms_user cookie for 7 days]
    L -- No --> N[Expire sms_user cookie]
    M --> O[Redirect to /admin/dashboard or /student/dashboard]
    N --> O
```

### 5.2 Student Registration Flow

```mermaid
flowchart TD
    A[GET /register] --> B[Render register.jsp with empty Student]
    B --> C[POST /register with form fields]
    C --> D{Bean Validation + password >= 8 chars?}
    D -- No --> E[Return register.jsp with inline field errors]
    D -- Yes --> F[StudentService.register checks username/email uniqueness]
    F --> G{Duplicate?}
    G -- Yes --> H[Catch DuplicateException, add field error, return register.jsp]
    G -- No --> I[Hash password with BCrypt & insert via StudentDao]
    I --> J[Redirect to /login?registered=1]
```

### 5.3 Admin Add / Update / Delete Flow

```mermaid
flowchart TD
    A[Admin accesses /admin/students] --> B{Action}
    B -- Add --> C[GET /admin/students/add -> studentForm.jsp]
    C --> D[POST /admin/students/add -> validate + required password]
    D --> E[StudentService.adminAdd -> BCrypt hash + INSERT]
    E --> F[Flash message + redirect /admin/students]

    B -- Edit --> G[GET /admin/students/id/edit -> studentForm.jsp without passwordHash]
    G --> H[POST /admin/students/id/edit -> validate + optional password]
    H --> I[StudentService.adminUpdate -> re-hash only if new password typed]
    I --> F

    B -- Delete --> J[POST /admin/students/id/delete after JS confirm]
    J --> K[StudentService.delete -> DELETE by ID]
    K --> F
```

## 6. Database Schema

Created by `sql/schema.sql` using MySQL 8 `InnoDB` and `utf8mb4`:

| Table | Column | Type & Constraints |
| --- | --- | --- |
| `admins` | `id` | `INT NOT NULL AUTO_INCREMENT PRIMARY KEY` |
| `admins` | `username` | `VARCHAR(20) NOT NULL UNIQUE`, `CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))` |
| `admins` | `password_hash` | `VARCHAR(100) NOT NULL` |
| `students` | `student_id` | `INT NOT NULL AUTO_INCREMENT PRIMARY KEY` |
| `students` | `name` | `VARCHAR(100) NOT NULL` |
| `students` | `age` | `INT NOT NULL`, `CHECK (age BETWEEN 15 AND 100)` |
| `students` | `gender` | `VARCHAR(10) NOT NULL`, `CHECK (gender IN ('Male', 'Female', 'Other'))` |
| `students` | `email` | `VARCHAR(150) NOT NULL UNIQUE` |
| `students` | `mobile` | `CHAR(10) NOT NULL`, `CHECK (REGEXP_LIKE(mobile, '^[0-9]{10}$'))` |
| `students` | `course` | `VARCHAR(100) NOT NULL` |
| `students` | `address` | `VARCHAR(255) NOT NULL` |
| `students` | `username` | `VARCHAR(20) NOT NULL UNIQUE`, `CHECK (REGEXP_LIKE(username, '^[A-Za-z0-9]{4,20}$'))` |
| `students` | `password_hash` | `VARCHAR(100) NOT NULL` |

## 7. Module Description

- **Admin module (`AdminController`, `/admin/**`)**
  - Displays total registered student count on the dashboard.
  - Lists all students (`ID`, `Name`, `Course`, `Email`, `Mobile`) with View, Edit, and POST-only Delete actions.
  - Adds and edits students using a shared form (`studentForm.jsp`) that leaves passwords unchanged on edit when left blank and never exposes `password_hash`.
  - Handles unknown student IDs cleanly with HTTP 404.
- **Student module (`AuthController`, `StudentController`, `/register`, `/student/**`)**
  - Allows public self-registration with inline validation and duplicate detection.
  - Provides a student dashboard, read-only profile page, and contact-only edit form (`ContactForm`: `mobile` and `address`).
  - Resolves identity strictly from `HttpSession` (`userId`), never from URL or request parameters.

## 8. Validation and Security Measures

- **Server-side validation:** Jakarta Bean Validation (`@NotBlank`, `@Min`, `@Max`, `@Email`, `@Pattern`, `@Size`) on `Student` and `ContactForm`, plus explicit password checks on create/optional edit.
- **Database integrity:** MySQL 8 `UNIQUE` and `CHECK` constraints mirror form rules; duplicate key errors (code `1062`) translate to friendly field errors.
- **Password security:** jBCrypt hashing (cost factor 10); plain passwords are held only in a `transient` field, cleared after use, and omitted from `toString()`.
- **SQL injection prevention:** Every query uses JDBC `PreparedStatement` with bound parameters inside `try-with-resources`.
- **XSS prevention:** All dynamic values rendered in JSP use `<c:out>` or `fn:escapeXml`; no raw scriptlets.
- **Session & access control:** Session ID regenerated on login, 15-minute timeout, `HttpOnly` session cookie and `sms_user` remember cookie, `Cache-Control: no-store` on protected routes, `AuthFilter` role enforcement, and generic `"Invalid credentials."` error message.
- **Error handling:** `GlobalExceptionHandler` and `web.xml` `<error-page>` rules display friendly 403, 404, and generic error views without stack traces.
- **CSRF protection:** Per-session synchronizer token generated via `SecureRandom`, included on every POST form through `common/csrf.jspf`, and verified in constant time by `CsrfInterceptor`, `LoginServlet`, and `LogoutServlet` (HTTP `403` on mismatch).

## 9. Screenshots Checklist

- [ ] Login page (`/login`) including role selector and Remember Username checkbox
- [ ] Registration page (`/register`)
- [ ] Registration inline validation errors (e.g., bad age, mobile, password < 8 chars)
- [ ] Duplicate username / email friendly error on registration
- [ ] Admin dashboard (`/admin/dashboard`) showing total student count
- [ ] Admin student list (`/admin/students`) with flash message after add/edit/delete
- [ ] Admin add student form (`/admin/students/add`)
- [ ] Admin edit student form (`/admin/students/{id}/edit`) showing blank optional password hint
- [ ] Admin delete confirmation dialog (`confirm(...)`)
- [ ] Admin student detail page (`/admin/students/{id}`) confirming no password hash is shown
- [ ] Student dashboard (`/student/dashboard`)
- [ ] Student read-only profile (`/student/profile`)
- [ ] Student edit contact details (`/student/profile/edit`) showing only mobile/address editable
- [ ] Access denied page (`403`) when a student visits `/admin/dashboard` or admin visits `/student/profile`
- [ ] Not found page (`404`) when visiting an unknown URL or `/admin/students/99999`
- [ ] Dark theme capture of login, admin dashboard, and student directory
- [ ] Light theme capture of login, admin dashboard, and student directory

## 10. Conclusion and Learning Outcomes

This project demonstrates end-to-end Java web development without high-level frameworks hiding core mechanics. Key outcomes include configuring Spring Core IoC with constructor injection, integrating real Jakarta Servlets and Filters alongside Spring MVC `DispatcherServlet`, writing resource-safe plain JDBC DAOs against MySQL 8, managing secure session/cookie lifecycles, and building clean, escaped JSP/JSTL views with server-side validation.
