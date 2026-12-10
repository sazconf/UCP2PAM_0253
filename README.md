# TernakKU Backend API

REST API backend for **TernakKU** (Sistem Penjualan Hewan Ternak), built with **Node.js**, **Express.js**, **Sequelize ORM**, and **MySQL**, with **bcrypt** password hashing and **JWT** authentication.

The Android client is on the [`main`](../../tree/main) branch of this repository.

---

## Tech Stack

- **Runtime & Framework:** Node.js, Express (`^4.19.2`)
- **ORM & Database:** Sequelize (`^6.37.8`), `mysql2` (`^3.22.3`), MySQL (XAMPP)
- **Auth & Security:** `bcrypt` (`^5.1.1`), `jsonwebtoken` (`^9.0.2`)
- **Validation:** `express-validator` (`^7.3.2`)

---

## Architecture (`src/`)

```text
Request ──► Routes (/api/v1) ──► Middlewares (JWT Auth / Validation) ──► Controllers (req/res) ──► Services (Business Logic & Transactions) ──► Models (Sequelize / MySQL)
```

- `src/index.js` — Express entry point, JSON parser, `/health` DB check, `/api/v1` router mount.
- `src/config/database.js` — Sequelize MySQL connection using `.env`.
- `src/models/` — `Account.model.js` (UUID, unique username/email, hashed password) and `Hewan.model.js` (id, nama, jenis, tanggal_lahir, harga, status enum).
- `src/routes/v1/` — Public `/auth` routes and JWT-protected `/hewan` routes.
- `src/middlewares/` — `auth.middleware.js` (`Bearer` JWT check) & `validate.middleware.js` (`express-validator` errors).
- `src/controllers/` — HTTP status & JSON response handlers.
- `src/services/` — Business logic, `bcrypt` + `jwt`, and Sequelize DB transactions.

---

## API Endpoints

Base URL: `http://localhost:3000/api/v1`

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Public | Verify server and MySQL DB connection |
| `POST` | `/api/v1/auth/register` | Public | Register a new account |
| `POST` | `/api/v1/auth/login` | Public | Login and receive a 1-day JWT token |
| `GET` | `/api/v1/hewan` | Bearer JWT | Get all livestock records |
| `GET` | `/api/v1/hewan/:id` | Bearer JWT | Get a single livestock record by ID |
| `POST` | `/api/v1/hewan` | Bearer JWT | Create a new livestock record |
| `PUT` | `/api/v1/hewan/:id` | Bearer JWT | Update an existing livestock record |
| `DELETE` | `/api/v1/hewan/:id` | Bearer JWT | Delete a livestock record |

---

## Local Setup (XAMPP + Node.js)

1. Start **MySQL** in XAMPP Control Panel (default port `3306`) and create the database (e.g., `ternak`).
2. Copy `.env.example` to `.env` and fill in your DB credentials & `JWT_SECRET`.
3. Install dependencies and start the server:
   ```bash
   npm install
   npm run dev
   ```
4. Verify at `http://localhost:3000/health`.

---

## Postman API Test Screenshots

### 1. Login & JWT Token (`POST /api/v1/auth/login`)
![Login and JWT Token](docs/screenshots/01-auth-login.png)

### 2. Get All Livestock (`GET /api/v1/hewan`)
![Get All Hewan](docs/screenshots/02-hewan-get.png)

### 3. Update Livestock (`PUT /api/v1/hewan/:id`)
![Update Hewan](docs/screenshots/03-hewan-put.png)

### 4. Delete Livestock (`DELETE /api/v1/hewan/:id`)
![Delete Hewan](docs/screenshots/04-hewan-delete.png)
