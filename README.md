# Student Management System

A role-based Student Management System built as a Java web course project using Spring Framework 6 (Core + MVC), Jakarta Servlet 6, JSP/JSTL, plain JDBC (no JPA/Hibernate ORM, no `JdbcTemplate`), jBCrypt, MySQL 8, and Apache Tomcat 10.1. Admins can log in to view, add, update, and delete student records, while students can self-register, log in, view their profile, and update only their mobile number and address.

## Quick Start (Windows — Zero Dependencies Required)

If the computer does **not** have Java, Maven, MySQL, or Tomcat installed, just double-click **`run.bat`** (or run `.\run.ps1` in PowerShell):

```powershell
.\run.ps1
```

What `run.bat` / `run.ps1` does automatically (no admin rights or global installs — everything stays inside the gitignored `.tools/` folder):
1. Detects JDK 17, Maven, MySQL 8, and Tomcat 10.1 — or downloads portable official archives into `.tools/`.
2. Initializes a local MySQL 8 database on `127.0.0.1:3306` and imports `sql/backup.sql` (if present) or `sql/schema.sql` + `sql/sample_data.sql` on the first run (if MySQL is already running on port `3306` and requires a password, press **Enter** to skip it and run a separate passwordless portable MySQL on port `3307`, or enter that `root` password to reuse it).
3. Builds `target/student-management-system.war`, deploys it to portable Tomcat 10.1 with a local `db.properties` copy (leaving `src/main/resources/db.properties` untouched at `CHANGE_ME`), and opens `http://localhost:8080/student-management-system/login` in your browser.

To stop the portable Tomcat and MySQL servers when done, double-click **`stop.bat`** (or run `.\stop.ps1`).

> **Note:** First run requires an internet connection and downloads ~350 MB of official runtime archives into `.tools/`. Subsequent runs start in a few seconds.

## Prerequisites (Manual Setup)

- JDK 17
- Apache Maven 3.9+
- MySQL 8.0+
- Apache Tomcat 10.1 (Jakarta EE 10 / Servlet 6.0)

## Setup

1. **Initialize the database** (creates `student_management`, tables including `created_at`, constraints, and the seeded admin account, then loads 5 sample students):
   ```sql
   SOURCE sql/schema.sql;
   SOURCE sql/sample_data.sql;
   ```
   Or from the shell:
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/sample_data.sql
   ```
   *(If upgrading an older database created before the UI update, run `ALTER TABLE students ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;`.)*

2. **Configure database credentials** in `src/main/resources/db.properties`:
   - `db.url` — MySQL 8 JDBC URL (default points to `localhost:3306/student_management`)
   - `db.username` — your MySQL user
   - `db.password` — replace `CHANGE_ME` with your MySQL password

3. **Build the WAR and deploy manually to Tomcat 10.1**:
   ```bash
   mvn clean package
   ```
   Copy `target/student-management-system.war` into `<TOMCAT_HOME>/webapps/` and start Tomcat.

4. **Open the application**:
   ```
   http://localhost:8080/student-management-system/
   ```
   (Visiting `/` redirects to `/login`.)

## Default Credentials

> **Security note:** Change the default admin password hash in MySQL after your first login.

| Role | Username | Password | Source |
| --- | --- | --- | --- |
| Admin | `admin` | `Admin@123` | `sql/schema.sql` |
| Student | `aarav01` | `Student@123` | `sql/sample_data.sql` |
| Student | `priya02` | `Student@123` | `sql/sample_data.sql` |
| Student | `rohan03` | `Student@123` | `sql/sample_data.sql` |
| Student | `meera04` | `Student@123` | `sql/sample_data.sql` |
| Student | `alexj05` | `Student@123` | `sql/sample_data.sql` |

## Project Structure

```text
src/main/java/com/sms/
  config/      Spring Java config (AppConfig, WebConfig, WebAppInitializer)
  model/       Domain POJOs and validation DTOs (Student, Admin, ContactForm)
  dao/         Plain JDBC interfaces, implementations, DataAccessException
  service/     Business logic (StudentService, AuthService, DuplicateException)
  controller/  Spring MVC controllers and GlobalExceptionHandler
  servlet/     Real Jakarta Servlets (LoginServlet, LogoutServlet)
  filter/      Access-control filter (AuthFilter)
  util/        Shared helpers/constants (PasswordUtil, SessionKeys, NotFoundException)

src/main/resources/
  db.properties

src/main/webapp/
  css/style.css
  WEB-INF/web.xml
  WEB-INF/views/
    common/    header.jspf, footer.jspf
    admin/     dashboard.jsp, students.jsp, studentDetail.jsp, studentForm.jsp
    student/   dashboard.jsp, profile.jsp, editProfile.jsp
    error/     403.jsp, 404.jsp, error.jsp
    login.jsp, register.jsp

sql/
  schema.sql
  sample_data.sql

docs/
  project-report.md
  demo-checklist.md
```

## Technology Map

| Technology | Where used | Files |
| --- | --- | --- |
| JDBC | Plain `PreparedStatement` CRUD, generated keys, `ResultSet` mapping, and `SQLException` wrapping using connections from an injected `DataSource` (no ORM, no `JdbcTemplate`) | `src/main/java/com/sms/dao/StudentDao.java`, `src/main/java/com/sms/dao/StudentDaoImpl.java`, `src/main/java/com/sms/dao/AdminDao.java`, `src/main/java/com/sms/dao/AdminDaoImpl.java`, `src/main/java/com/sms/dao/DataAccessException.java` |
| Java Servlet | Authentication endpoints (`/login`, `/logout`) implemented as real `@WebServlet` classes fetching `AuthService` from Spring's root context via `WebApplicationContextUtils`; access-control `@WebFilter` | `src/main/java/com/sms/servlet/LoginServlet.java`, `src/main/java/com/sms/servlet/LogoutServlet.java`, `src/main/java/com/sms/filter/AuthFilter.java` |
| HttpSession / Cookies | Session ID regeneration on login, 15-min timeout, HttpOnly `JSESSIONID` cleared on logout, and 7-day HttpOnly username-only `sms_user` remember cookie | `src/main/java/com/sms/util/SessionKeys.java`, `src/main/java/com/sms/servlet/LoginServlet.java`, `src/main/java/com/sms/servlet/LogoutServlet.java`, `src/main/java/com/sms/filter/AuthFilter.java`, `src/main/java/com/sms/config/WebAppInitializer.java`, `src/main/webapp/WEB-INF/web.xml` |
| JSP | Server-rendered views using JSTL 3 (`jakarta.tags.core`, `jakarta.tags.functions`), Spring form tags, `<c:out>`/`fn:escapeXml` escaping, shared header/footer fragments, zero raw scriptlets | `src/main/webapp/WEB-INF/views/common/header.jspf`, `src/main/webapp/WEB-INF/views/common/footer.jspf`, `src/main/webapp/WEB-INF/views/login.jsp`, `src/main/webapp/WEB-INF/views/register.jsp`, `src/main/webapp/WEB-INF/views/admin/dashboard.jsp`, `src/main/webapp/WEB-INF/views/admin/students.jsp`, `src/main/webapp/WEB-INF/views/admin/studentDetail.jsp`, `src/main/webapp/WEB-INF/views/admin/studentForm.jsp`, `src/main/webapp/WEB-INF/views/student/dashboard.jsp`, `src/main/webapp/WEB-INF/views/student/profile.jsp`, `src/main/webapp/WEB-INF/views/student/editProfile.jsp`, `src/main/webapp/WEB-INF/views/error/403.jsp`, `src/main/webapp/WEB-INF/views/error/404.jsp`, `src/main/webapp/WEB-INF/views/error/error.jsp` |
| Spring Core | Java `@Configuration` root context loading `db.properties` via `@PropertySource`, defining HikariCP `DataSource`, DAO, and service beans with constructor injection (no `new` for DAOs/services in web layer) | `src/main/java/com/sms/config/AppConfig.java`, `src/main/resources/db.properties`, `src/main/java/com/sms/service/StudentService.java`, `src/main/java/com/sms/service/AuthService.java`, `src/main/java/com/sms/util/PasswordUtil.java` |
| Spring MVC | `DispatcherServlet` mapped to `/`, `InternalResourceViewResolver`, static resource handler, `@Controller` routes with `@Valid`/`BindingResult`, `RedirectAttributes` flash messages, and `@ControllerAdvice` error handling | `src/main/java/com/sms/config/WebConfig.java`, `src/main/java/com/sms/config/WebAppInitializer.java`, `src/main/java/com/sms/controller/AuthController.java`, `src/main/java/com/sms/controller/AdminController.java`, `src/main/java/com/sms/controller/StudentController.java`, `src/main/java/com/sms/controller/GlobalExceptionHandler.java` |
| MySQL | Relational schema with InnoDB tables, `UNIQUE` constraints on username/email, `CHECK` constraints for age/gender/mobile/username format, and BCrypt-seeded admin plus sample students | `sql/schema.sql`, `sql/sample_data.sql`, `src/main/resources/db.properties` |

## Role-Based Access Control

- `AuthFilter` intercepts `/admin`, `/admin/*`, `/student`, and `/student/*` before `DispatcherServlet`.
- Every protected response receives `Cache-Control: no-store, no-cache, must-revalidate, max-age=0` so the browser Back button cannot redisplay protected pages after logout.
- Missing session or missing `userId` attribute redirects to `/login`.
- Role mismatch (`/admin/*` requested by `student`, or `/student/*` requested by `admin`) returns HTTP `403` and forwards to `/WEB-INF/views/error/403.jsp`.
- `StudentController` reads the student's ID exclusively from `session.getAttribute(SessionKeys.USER_ID)` and binds self-edits strictly to `ContactForm` (`mobile` and `address` only).

## Features

- Dark-first UI with persistent light/dark theme toggle (`localStorage`, applied before paint), responsive admin sidebar, stacked mobile tables, inline SVG icons, and Inter typography.
- Split login screen with segmented role toggle, show/hide password, and username-only remember cookie.
- Grouped two-column registration and admin add/edit forms with live password length feedback and inline validation errors.
- Admin dashboard with total students, course count, newest registration date, CSS-bar charts (per course and gender split), and 5 recent students.
- Admin student directory with search (name/email/course), course filter dropdown, whitelisted column sorting, pagination (10/page), styled delete modal, and auto-dismissing toast messages.
- Per-session CSRF synchronizer token included on every POST form and verified by `CsrfInterceptor`, `LoginServlet`, and `LogoutServlet` (rejects mismatches with HTTP `403`).
- Course-wise and subject-wise **Attendance** tracking with admin marking sheets, student grouped history, and attendance graphs on both dashboards.
- Admin **Technologies Used** tab (`/admin/technologies`) listing exact stack versions from `pom.xml` and source file mappings.
- Note: the `sms/` subfolder contains a separate, in-progress REST API + React SPA monorepo; the main runnable course project lives at the repository root.

## Known Limitations

- **No password reset / forgot-password flow** (an admin can set a new student password on edit).
- **No admin management UI** (admin accounts are managed directly in the `admins` table via SQL).
- **No CSV/PDF export** for student directory reports.
