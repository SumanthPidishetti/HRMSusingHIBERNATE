# HRMS — Hibernate Employee Management System

An upgraded **Human Resource Management System (HRMS)** built with **Java Hibernate + MySQL**, a built-in zero-dependency **HTTP REST API (`HrmsServer`)**, and a modern **React + Vite + Tailwind CSS** web frontend.

---

## What Was Upgraded

### Backend & Security Fixes
- **Singleton `SessionFactory` (`HibernateUtil.java`)** — fixed repeated unclosed `SessionFactory` leaks across every operation.
- **PBKDF2 Password Hashing (`PasswordUtil.java`)** — replaced plaintext password storage and comparison with salted `PBKDF2WithHmacSHA256` + constant-time verification.
- **Removed Hardcoded Credentials** — `hibernate.cfg.xml` no longer hardcodes a database password; override via `HRMS_DB_URL`, `HRMS_DB_USER`, and `HRMS_DB_PASSWORD`.
- **Safe `Employee` Entity & `Phone` Fix** — changed `Phone` from `double` to `String` (prevents scientific notation and type-mismatch crashes), added `Department` and `Status` columns, and removed `Password` from `toString()`.
- **Fixed Console Bugs**:
  - `LoginPage.java`: fixed missing `break;` after `case 1` fall-through.
  - `EmployeeOwnupdate.java`: fixed `String` vs `int`/`double` HQL mismatch and stopped closing `System.in`.
  - `EmployeeUpdate.java`: fixed `Phone` type mismatch, inconsistent field casing, and added Department/Designation/Status updates.
  - `EmployeeDelete.java`: added null check before `session.delete()`.
  - `EmployeeRegistration.java`: proper validation, error reporting, and transaction rollback via `EmployeeDAO`.
- **Added `schema.sql`** — clean MySQL schema matching `EmployeeInfo`.
- **Added `HrmsServer.java` + `JsonUtil.java`** — lightweight REST API (`/api/health`, `/api/auth/login`, `/api/auth/register`, `/api/employees`, `/api/stats`) using JDK's built-in `HttpServer` with CORS and static serving for `frontend/dist`.

### New Modern Frontend (`frontend/`)
- **Role-based Auth**: Sign in with Employee ID (`EMP000`) + password, or register a new employee with live validation matching the Java backend rules.
- **HR Analytics Dashboard**: KPI cards (Total Employees, Active Staff, Departments, Monthly Payroll), department headcount chart, and quick actions.
- **Employee Directory**: Live search, department/status filters, CSV export, View Profile modal (with masked Aadhaar/PAN reveal toggle), Edit, Add, and Delete confirmation modals.
- **Employee Self-Service Portal**: Personal profile overview, identity document vault, residential address, and profile editor.
- **Dual Mode**: Automatically connects to the live Java `HrmsServer` when running on port `8081`, or runs in an instant `localStorage` Demo Mode with zero MySQL setup required.

---

## Quick Start

### 1. Run the Frontend Immediately (Demo Mode)
```powershell
cd C:\Project\HibernateProj\frontend
npm install
npm run dev
```
Open http://localhost:5173 in your browser.

**Demo accounts (when MySQL / Java API is not running):**
- **HR Manager:** `EMP001` / `hr123456`
- **Employee:** `EMP002` / `emp123456`

### 2. Run with Live Hibernate + MySQL Backend
1. Create the database using `schema.sql`:
   ```sql
   mysql -u root -p < C:\Project\HibernateProj\schema.sql
   ```
2. Set environment variables:
   ```powershell
   $env:HRMS_DB_URL = "jdbc:mysql://localhost:3306/hrms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:HRMS_DB_USER = "root"
   $env:HRMS_DB_PASSWORD = "your_mysql_password"
   ```
3. Compile & start in Eclipse (or Maven):
   - Run `com.hibernate.MainPage` (option **3** starts the API server on port `8081`), **or**
   - Run `com.hibernate.HrmsServer` directly.
4. Keep the frontend running (`npm run dev`) — it automatically detects `/api/health` and switches to **Live Hibernate API** mode!

---

## Project Structure
```
C:\Project\HibernateProj\
├── pom.xml
├── schema.sql
├── .gitignore
├── src/main/java/
│   ├── hibernate.cfg.xml
│   ├── emp.hbm.xml
│   └── com/hibernate/
│       ├── Employee.java
│       ├── EmployeeDAO.java
│       ├── HibernateUtil.java
│       ├── PasswordUtil.java
│       ├── JsonUtil.java
│       ├── HrmsServer.java
│       ├── MainPage.java
│       ├── LoginPage.java
│       ├── HROperations.java
│       ├── EmployeeOperations.java
│       ├── EmployeeRegistration.java
│       ├── EmployeeUpdate.java
│       ├── EmployeeOwnupdate.java
│       ├── EmployeeDelete.java
│       ├── EmployeeList.java
│       └── SearchId.java
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── App.jsx
        ├── main.jsx
        ├── index.css
        ├── services/api.js
        └── components/
            ├── EmployeeFormModal.jsx
            └── EmployeeDetailModal.jsx
```
