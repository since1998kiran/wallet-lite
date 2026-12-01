# WalletLite - Simple Wallet Application

## 1. Overview
A simple Android wallet app demonstrating clean architecture. Login → view multi-currency accounts → tap an account to see its 30-day transaction statement.

## 2. Requirements
- **Android Gradle Plugin**: 9.4.1
- **Compile SDK**: 37 | **Min SDK**: 26 (Android 8.0) | **Target SDK**: 37
- **Java**: 17 (source/target compatibility)
- **Gradle**: 9.6.0 (wrapper included)
- **IDE**: Android Studio Quail 4 (2026.1.4 Patch 1) or IntelliJ with Android plugin

## 3. How to Run
```bash
git clone <repository-url>
cd WalletLite
./gradlew assembleDebug      # Build APK
./gradlew installDebug       # Install on device/emulator
./gradlew test               # Run unit tests (14 test classes)
./gradlew lint               # Static analysis / security check
```
No extra config needed. Builds from clean checkout.

## 4. Test Credentials
| Email | Password |
|-------|----------|
| `demo@example.com` | `password123` |

## 5. Architecture
**Clean Architecture**: UI → Domain → Data

| Layer | Components |
|-------|------------|
| **UI** | Activities (`Login`, `Dashboard`, `Statement`), ViewModels, `LiveData` state |
| **Domain** | UseCases (`Login`, `GetAccounts`, `GetTransactions`, `Logout`), Models (`Account`, `Transaction`, `Money`), Repository interfaces |
| **Data** | Repository implementations, in-memory mock data sources |

**Key decisions**: Dependency inversion (UI depends on Domain interfaces), `BigDecimal` for money, injected `Clock` for testable 30-day filter, single `MoneyFormatter`/`DateFormatter` shared across app.

## 6. Dependencies
Only AndroidX libraries (AppCompat, Material, ConstraintLayout, RecyclerView, Lifecycle ViewModel/LiveData, Activity, JUnit, Arch Core Testing). No Retrofit, Dagger, Room, Coroutines, Mockito, or third-party networking/DI/image libraries.

## 7. Security
- **Lint**: `./gradlew lint` — **PASSED**, no findings
- No hardcoded real credentials/secrets
- Mock credentials are test-only
- No logging of passwords
- Session in memory only (ViewModel)
- `allowBackup="false"`, `usesCleartextTraffic="false"` in Manifest
- **Known issues**: None

## 8. Trade-offs
- **Kept simple**: Mock auth, in-memory data, 3 fixed currencies, fixed 30-day window, no pagination, basic error handling, minimal UI polish.
- **Would improve for production**: Real backend (JWT/OAuth2), Room persistence, pagination, multi-currency with rates, biometric auth, retry/offline logic, accessibility, CI/CD.
- **Considered but not implemented**: Coroutines/Flow, Hilt/Koin, Jetpack Compose, Room, Retrofit, Mockito, Paging 3 — omitted per "less is more" guideline.

---

**Tests**: 14 classes covering login (success/failure/empty), accounts, transactions (30-day filter, ordering), formatters, edge cases. Run with `./gradlew test`.