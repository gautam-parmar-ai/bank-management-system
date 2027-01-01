# Bank Management System

[![CI](https://github.com/gautam-parmar-ai/bank-management-system/actions/workflows/ci.yml/badge.svg)](https://github.com/gautam-parmar-ai/bank-management-system/actions/workflows/ci.yml)

**[Open the live demo](https://bank-management-system-five.vercel.app)**. After a quiet period, the server needs up to 30 seconds to wake up. You can sign up as a customer, but please don't enter real personal details.

A banking platform built with Java and Spring Boot. It manages customers, accounts, transactions, employees and reports through a secured REST API and an Angular web application.

This is a learning project. It is not intended for real banking.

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
| 7 | Production engineering | 🚧 Docker, automated checks and hosting are done. Monitoring and backups come next |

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
- After 5 failed logins, a username has to wait a minute
- Database locking that prevents simultaneous requests from overdrawing an account

## Tech stack

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Data JPA |
| Security | Spring Security, JWT |
| Database | PostgreSQL 18, Flyway migrations |
| Testing | JUnit 5, Mockito, H2 in memory |
| Build | Maven, Docker, GitHub Actions |
| Hosting | Vercel (website and backend), Neon (PostgreSQL) |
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

## Hosting

The live demo runs on Vercel, with a PostgreSQL database on Neon.

- `vercel.json` sends requests under `/api` to the backend and all others to the website.
- `Dockerfile.vercel` builds a backend that starts quickly, because Vercel stops it when nobody uses it.

To host your own copy, import the repository in Vercel and set these environment variables:

| Name | Value |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://<host>/<database>?sslmode=require`, using Neon's address without `-pooler` |
| `DATABASE_USERNAME`, `DATABASE_PASSWORD` | The database login |
| `JWT_SECRET` | A random secret of at least 32 characters |
| `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | The first admin, created when the backend starts |
| `PORT` | `8080` |

## Main API endpoints

| Path | Access |
|---|---|
| `/api/auth/register`, `/api/auth/login`, `/api/health` | Public |
| `/api/customer/**` | Customers, own data only |
| `/api/customers/**`, `/api/accounts/**`, `/api/transactions/**` | Employees and admins |
| `/api/employee/**` | Employees and admins |
| `/api/admin/**` | Admins |

Except for the public paths, send the token with each API request: `Authorization: Bearer <token>`.
