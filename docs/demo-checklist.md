# Live Demo Checklist

Use this script to demonstrate every functional and security requirement in order during evaluation.

## Pre-Demo Setup
1. Confirm MySQL 8 is running and `sql/schema.sql` + `sql/sample_data.sql` have been executed.
2. Confirm `src/main/resources/db.properties` contains valid local MySQL credentials.
3. Confirm `target/student-management-system.war` is deployed to Tomcat 10.1 and Tomcat is running.
4. Open `http://localhost:8080/student-management-system/` and verify it redirects to `/login`.

## 1. Access Control & Error Pages (Unauthenticated)
- [ ] Visit `/admin/dashboard` while logged out → redirects to `/login`.
- [ ] Visit `/student/profile` while logged out → redirects to `/login`.
- [ ] Visit `/does-not-exist` → shows styled `404` page with no stack trace.

## 2. Student Self-Registration & Validation
- [ ] Click **Create Student Account** (`/register`).
- [ ] Submit with invalid inputs (blank name, age `12`, mobile `12345`, username `ab`, password `short`) → inline red errors appear under each invalid field; password field stays empty.
- [ ] Submit with an existing username (`aarav01`) → friendly duplicate username error appears inline.
- [ ] Submit with an existing email (`aarav.sharma@example.edu`) → friendly duplicate email error appears inline.
- [ ] Submit a valid new student (e.g., username `demo01`, password `Password@123`) → redirects to `/login?registered=1` with success banner.

## 3. Login, Session, Cookie & Generic Errors
- [ ] Try logging in as Student `demo01` with a wrong password → shows generic `"Invalid credentials."` (username kept, password cleared).
- [ ] Log in as Student `demo01` with **Remember username** checked → redirects to `/student/dashboard`.
- [ ] Open DevTools → Application → Cookies: verify `sms_user` contains only the username (`demo01`) with `HttpOnly` checked, and no password cookie exists.

## 4. Student Module & Role Isolation
- [ ] On `/student/dashboard`, verify greeting, initials avatar, course badge, and profile summary.
- [ ] Click the **theme toggle** button → switches cleanly between dark and light themes; refresh the page and verify preference persists without flash.
- [ ] Open `/student/profile` → verify all student fields match registration and no password/hash is shown.
- [ ] While logged in as Student, visit `/admin/dashboard` → returns HTTP `403` and shows the styled Access Denied page.
- [ ] Open `/student/profile/edit` → verify only `mobile` and `address` are editable; all other fields are read-only.
- [ ] Submit invalid mobile (`999`) → inline validation error shown.
- [ ] Submit valid new mobile and address → redirects to `/student/profile` with flash success banner and updated values.
- [ ] Click **Logout** → redirects to `/login?logout=1`; verify username `demo01` is pre-filled from `sms_user`.
- [ ] Click the browser **Back** button → protected page is not served from cache (`Cache-Control: no-store`).

## 5. Admin Module & CRUD
- [ ] Select **Admin** radio button, log in with `admin` / `Admin@123` → redirects to `/admin/dashboard`.
- [ ] Verify stat cards show total students (`6`), active courses count, and newest registration date.
- [ ] Verify CSS-bar charts render **Students per Course** and **Gender Split**, plus the **Recent Registrations** table.
- [ ] While logged in as Admin, visit `/student/profile` → returns HTTP `403`.
- [ ] Open **Students** (`/admin/students`) → verify toolbar (search box, course filter dropdown), pagination bar, and icon row actions.
- [ ] Search by partial name/email/course → filters results accurately; click **Reset** to clear.
- [ ] Filter by a specific course → narrows results and updates total count.
- [ ] Click column headers (**ID**, **Student**, **Course**, **Email**) → sorts ascending/descending while keeping active search and course filters.
- [ ] When more than 10 students exist, verify pagination links move across pages while keeping active filters and sort order.
- [ ] Click **View** on `demo01` → verify profile card, initials avatar, badges, and no password hash.
- [ ] Visit `/admin/students/99999` → shows styled `404` page.
- [ ] Click **Add Student** (`/admin/students/add`), test show/hide password toggle and live length hint, add a valid student → redirects to list with toast notification and incremented count.
- [ ] Click **Edit** on that student, change course, leave password **blank** → saves with toast notification; verify student can still log in with the original password.
- [ ] Click **Edit** again, type a new valid password (8+ chars) → saves; verify old password fails and new password works (or verify in DB that `password_hash` changed).
- [ ] Click the trash **Delete** icon on the test student → styled confirmation modal opens (Cancel and Escape close it); confirm **Delete** → POST request with CSRF token deletes row, shows toast notification, and decrements dashboard count.
- [ ] Verify CSRF enforcement: submit a POST form with a missing or altered `_csrf` token → returns HTTP `403`.
- [ ] Toggle between **dark** and **light** themes on admin dashboard and student list → check contrast and readability.
- [ ] Click **Logout** → redirects to `/login?logout=1`.

## 6. Database Verification (MySQL)
- [ ] Run `SELECT username, LEFT(password_hash, 7) FROM admins;` → confirms `$2a$10$` BCrypt prefix.
- [ ] Run `SELECT student_id, username, LEFT(password_hash, 7) FROM students;` → confirms every student password is BCrypt-hashed.
