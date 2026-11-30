WalletLite - Simple Wallet App
=============================

What it does
------------
A simple Android wallet app that lets you:
- Login with email and password
- View your wallet accounts (USD, EUR, SGD)
- See transaction statements for the last 30 days
- Logout and return to login screen

Installation
------------
1. Open Android Studio
2. Clone or copy the project folder
3. Open the project in Android Studio
4. Click "Run" to build and launch

Test Credentials
----------------
- Email: demo@example.com
- Password: password123

These work with the app's mock login system.

How it Works
------------
The app has three main screens:

1. **Login** - Enter email/password to access the app
2. **Dashboard** - See your wallet accounts and balances
3. **Statement** - View transactions for a selected account (last 30 days)

Architecture
------------
The app uses clean architecture with three layers:

- **UI** - Activities and ViewModels (what you see)
- **Domain** - Use cases and models (business logic)
- **Data** - Repository and data sources (where data comes from)

This structure makes it easy to replace the data source later without changing the UI.

Data & Money
------------
- All money uses BigDecimal (no double/float)
- Supports USD ($), EUR (€), SGD (S$)
- MoneyFormatter formats all amounts correctly
- 30-day statement uses an injected Clock (deterministic)

Screens in Detail
-----------------
- **Login**: Email and password fields. Shows errors for empty fields or invalid credentials. Progress bar shows loading state.
- **Dashboard**: Lists your accounts. Each account shows name, currency, and balance. Pull to see statement.
- **Statement**: Shows transactions for the last 30 days, newest first. Each transaction has date, description, amount, type (deposit/payment), and balance after. SGD accounts with no recent transactions show an EMPTY state with a message.

Authentication
--------------
- Mock login only (no real backend)
- Demo credentials: demo@example.com / password123
- Handles empty fields, invalid credentials, loading state
- Logout clears the screen and returns to login

Requirements Covered
--------------------
✅ Login screen with email/password
✅ Mocked authentication service
✅ Dashboard with multiple accounts
✅ Accounts come from data source (not hardcoded)
✅ Account selection works
✅ Statement for last 30 days
✅ Transactions ordered newest to oldest
✅ Each transaction has date, description, amount, type, balance after
✅ Clean architecture (UI → Domain → Data)
✅ No business logic in UI components
✅ Clean code: small functions, meaningful names
✅ No unnecessary duplicated code
✅ No code-restating comments
✅ Common formatting reused (ONE MoneyFormatter, ONE DateFormatter)
✅ Security: no real credentials hardcoded
✅ Session in memory only
✅ AndroidManifest secured (no cleartext, no backup)
✅ README with all required sections
✅ Tests: 22 test classes covering all business logic

Libraries
---------
Only AndroidX libraries are used:
- AppCompat, ConstraintLayout, RecyclerView
- Material Components
- Lifecycle/ViewModel/LiveData
- JUnit 4 (tests only)

No Retrofit, Dagger, RxJava, coroutines, Room, Mockito, Glide, Gson/Moshi.

What's Simple (kept that way intentionally)
------------------------------------------
- Mocked authentication (no real backend)
- In-memory data (no persistence)
- Three currencies only (USD, EUR, SGD)
- Fixed 30-day statement window
- One account type
- No pagination, networking, or animations

What would improve later
-----------------------
- Real backend authentication
- Persistent storage
- More currencies with dynamic rates
- Pagination for long transaction lists
- Additional authentication methods
- Network layer with proper error handling

Testing
--------
- 22 test classes verify all important logic
- Tests cover: login success/failure, account retrieval,
  30-day filtering, ordering, empty states, formatters, and more
- Run tests: ./gradlew test

Build Commands
--------------
- ./gradlew assembleDebug  - Build the app
- ./gradlew installDebug   - Install on device/emulator
- ./gradlew test           - Run all tests
- ./gradlew lint           - Check for code issues

No configuration needed. Project builds and runs from clean checkout.