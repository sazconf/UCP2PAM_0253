# TernakKU (Android App)

**TernakKU** is an Android livestock management application built with **Kotlin**, **Jetpack Compose**, and **MVVM** architecture. It connects to an Express.js + Sequelize + MySQL REST API (located on the [`backend`](../../tree/backend) branch of this repository).

---

## Features

- **User Authentication:** Register and Login with client-side & server-side validation.
- **Encrypted Session Persistence:** Stores the JWT token encrypted with **AES-256-GCM** backed by **Android KeyStore** (`KeystoreCryptoManager` + `SecureSessionManager`).
- **Auto Auth-Gate & Session Expiry:** Automatically routes between Auth screens and the Livestock catalog based on session state and token expiration (`401`/`403` handling via `AuthInterceptor`).
- **Livestock (Hewan) CRUD:**
  - View catalog with pull-to-refresh and summary stats (Total, Tersedia, Terjual).
  - Real-time search by name/type and filter chips by status (`Semua`, `Tersedia`, `Terjual`) and animal type (`jenis`).
  - View detailed animal information and quick-toggle status (`Tersedia` ↔ `Terjual`).
  - Create and Edit livestock with `DatePicker`, type suggestion chips, and Rupiah formatting.
  - Delete confirmation dialog.

---

## Tech Stack

- **Language:** Kotlin (`2.2.10`)
- **UI:** Jetpack Compose (Material 3), Navigation Compose (`2.10.2`)
- **Architecture:** MVVM + Repository Pattern + Manual DI (`AppContainer`)
- **Concurrency & State:** Kotlin Coroutines, `StateFlow`, `collectAsStateWithLifecycle()`
- **Networking:** Retrofit (`3.0.0`), OkHttp (`5.5.1`), Gson
- **Security:** Android KeyStore (`AES/GCM/NoPadding`), `NetworkSecurityConfig` (cleartext HTTP restricted to local dev hosts)
- **Min / Target SDK:** `24` / `37`

---

## Architecture Overview

```text
Compose Screens (View)
       │  observes StateFlow<UiState> & sends UI events
       ▼
ViewModels (LoginViewModel, HewanListViewModel, HewanDetailViewModel, HewanFormViewModel)
       │  calls suspend functions returning AppResult<T>
       ▼
Repositories (AuthRepository, HewanRepository)
       │  coordinates remote API + local session storage
       ├──► Remote: Retrofit (AuthApiService, HewanApiService) + OkHttp (AuthInterceptor)
       └──► Local:  SecureSessionManager + KeystoreCryptoManager + JwtExpiryParser
```

### Package Structure (`app/src/main/java/com/example/ternakku/`)

- `di/AppContainer.kt` — Manual dependency injection container initialized in `TernakKuApplication`.
- `domain/model/` — Clean Kotlin domain models (`User`, `AuthSession`, `Hewan`, `HewanInput`, `HewanStatus`).
- `domain/validation/` — Pure Kotlin input validators (`InputValidators`).
- `data/local/` — Encrypted session storage (`SecureSessionManager`, `KeystoreCryptoManager`, `JwtExpiryParser`).
- `data/remote/` — Retrofit setup, `AuthInterceptor`, `ApiErrorParser`, API interfaces, and DTOs.
- `data/repository/` — `AuthRepository`, `HewanRepository`, and `AppResult`.
- `ui/auth/` — `LoginScreen`, `LoginViewModel`, `RegisterScreen`, `RegisterViewModel`.
- `ui/hewan/` — `HewanListScreen`, `HewanDetailScreen`, `HewanFormScreen`, `HewanFilterBar`, and their ViewModels.
- `ui/navigation/` — `Routes` and `TernakKuNavHost` (including the reactive Auth Gate).
- `ui/common/` — Reusable Compose states/components and `Formatters`.

---

## API Endpoints Used

Default emulator base URL: `http://10.0.2.2:3000/api/v1/`

| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Public | Register a new user account |
| `POST` | `/auth/login` | Public | Authenticate and receive JWT token |
| `GET` | `/hewan` | Bearer JWT | Get all livestock records |
| `GET` | `/hewan/{id}` | Bearer JWT | Get livestock details by ID |
| `POST` | `/hewan` | Bearer JWT | Create a new livestock record |
| `PUT` | `/hewan/{id}` | Bearer JWT | Update an existing livestock record |
| `DELETE` | `/hewan/{id}` | Bearer JWT | Delete a livestock record |

---

## Running Locally (XAMPP + Node.js Backend + Android Emulator)

1. **Start XAMPP MySQL:**
   - Open XAMPP Control Panel and start **MySQL** (default port `3306`).
   - Ensure the target database (e.g., `ternak`) exists in phpMyAdmin.

2. **Start the Backend Server (`backend` branch):**
   - Configure `.env` in the backend directory (see `.env.example`), then run:
     ```bash
     npm install
     npm run dev
     ```
   - Verify it is running at `http://localhost:3000/health`.

3. **Run the Android App:**
   - Open this project in Android Studio and run on an **Android Emulator** (`10.0.2.2` automatically routes to your PC's `localhost`).
   - To test on a **physical device** over the same Wi-Fi, pass your PC's LAN IP via Gradle property:
     ```bash
     ./gradlew assembleDebug -PTERNAKKU_API_BASE_URL=http://<YOUR_PC_IP>:3000/api/v1/
     ```
     *(Remember to also permit `<YOUR_PC_IP>` in `app/src/main/res/xml/network_security_config.xml` for HTTP development.)*

---

## Running Unit Tests

```bash
./gradlew testDebugUnitTest
```

---

## App Screenshots

| Catalog Screen | Add Livestock Form | Added Confirmation |
| :---: | :---: | :---: |
| ![Catalog Screen](docs/screenshots/01-hewan-catalog.png) | ![Tambah Hewan Form](docs/screenshots/02-tambah-hewan-form.png) | ![Hewan Added Success](docs/screenshots/03-hewan-added-success.png) |

