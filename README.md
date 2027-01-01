# Bank Management System

[![CI](https://github.com/gautam-parmar-ai/bank-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/gautam-parmar-ai/bank-management-system/actions/workflows/ci.yml)

> 🚧 **Still in development.** Phases 0–6 are complete: the REST API and the Angular web application. Next come the desktop application and production engineering.

A banking platform built with Java and Spring Boot. It manages customers, accounts, transactions, employees and reports through a secured REST API and an Angular web application.

This is a learning project. It uses test data only and is not intended for real banking.

## Project status

| Phase | Description | Status |
|---|---|---|
| 0 | Foundation and project setup | ✅ Complete |
| 1 | Customer management | ✅ Complete |
| 2 | Account management | ✅ Complete |
| 3 | Financial ledger and transactions | ✅ Complete |
| 4 | Security and employee management | ✅ Complete |
| 5 | Reporting and analytics | ✅ Complete |
| 6 | Web application (Angular) | ✅ Complete |
| 7 | Desktop application | Planned |
| 8 | Production engineering | Planned |

## Features

- **Customers and accounts:** register customers, and open, freeze, reactivate and close accounts
- **Transactions:** deposits, withdrawals, transfers, history and statements
- **Reports:** balances, transactions, account activity and financial statistics
- **Administration:** employee management and audit logs

### What each role can do in the web application

| Role | Screens |
|---|---|
| Customer | Sign up, see own accounts and statements, transfer money |
| Employee | Manage customers and accounts, deposit, withdraw, transfer, reports |
| Admin | Manage employees, reports, audit log |

## Security

- JWT authentication with BCrypt password hashing
- Role-based access for `ADMIN`, `EMPLOYEE` and `CUSTOMER`
- Ownership checks, so customers can view only their own accounts
- Database locking that prevents simultaneous requests from overdrawing an account

## Tech stack

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Data JPA |
| Security | Spring Security, JWT |
| Database | PostgreSQL 18, Flyway migrations |
| Testing | JUnit 5, Mockito, H2 in memory |
| Build | Maven, Docker, GitHub Actions |
| Frontend | Angular 22, Angular Material, TypeScript |
| Frontend testing | Vitest |

## Running everything with Docker

The quickest way to try the project. You only need Docker.

1. Clone the repository and create your `.env` file, as in steps 1 and 2 below.
2. Start the database, backend and website:

   ```bash
   docker compose --profile app up -d --build
   ```

3. Open `http://localhost:8000`.

To stop it, run `docker compose --profile app down`. Your data is kept.

## Running the backend for development

You need Java 21 or later, and Docker.

1. Clone the repository:

   ```bash
   git clone https://github.com/gautam-parmar-ai/bank-management-system.git
   cd bank-management-system
   ```

2. Create your local environment file:

   ```bash
   cp .env.example .env
   ```

   Open `.env` and replace the placeholder with your own random secret of at least 32 characters. You can generate one with `openssl rand -hex 32`.

   To get an admin login, also set `ADMIN_PASSWORD` (8 to 72 characters). The application creates the first admin when it starts.

3. Start the database:

   ```bash
   docker compose up -d
   ```

4. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

The API runs at `http://localhost:8080`.

## Running the web application

You need Node.js 22.22.3+, 24.15+ or 26. Keep the backend running, then open a second terminal:

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:4200`.

## Running the tests

```bash
./mvnw clean test
```

```bash
cd frontend
npm test
```

GitHub runs all tests on every push, also against PostgreSQL, and then starts the whole application with Docker.

## Main API endpoints

| Path | Access |
|---|---|
| `/api/auth/register`, `/api/auth/login` | Public |
| `/api/customer/**` | Customers, own data only |
| `/api/customers/**`, `/api/accounts/**`, `/api/transactions/**` | Employees and admins |
| `/api/employee/**` | Employees and admins |
| `/api/admin/**` | Admins |

Except for registration and login, send the token with each API request: `Authorization: Bearer <token>`.
