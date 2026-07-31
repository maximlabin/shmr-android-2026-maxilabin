# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run a single test class
./gradlew test --tests "ru.labinmaxim.financeapp.ExampleUnitTest"

# Lint check
./gradlew lint
```

Deploy via Android Studio or `adb install app/build/outputs/apk/debug/app-debug.apk`.

## Architecture

Single-module Android app (`ru.labinmaxim.financeapp`) using MVVM + unidirectional data flow.

**Package layout:**
- `core/designsystem/component/` — shared UI components (`Heading`, `IconListItem`, `ItemsList`, `PeriodFilterBar`, `ButtonFAB`)
- `core/navigation/` — Navigation 3 setup: `AppScreen` (sealed NavKey destinations), `NavDestination` (enum for bottom nav tabs), `AppNavHost`, `AppBottomNavigationBar`
- `core/network/` — Retrofit setup: `FinanceApi` (full SHMR Finance API surface), `ApiClient` (singleton with auth/retry/logging interceptors), `dto/` (kotlinx-serialization DTOs)
- `core/util/` — `MoneyFormat.kt` (amount formatting with currency symbols)
- `feature/<name>/` — each feature is self-contained:
  - `data/repository/` — repository fetching from `ApiClient.api`, maps DTOs to domain models
  - `data/mock/` — mock data objects (still used by `@Preview`s)
  - `domain/model/` — plain data classes
  - `presentation/list/` — screen composable + ViewModel + UiState sealed interface
  - `presentation/detail/` — detail screen (stub/empty for income)
- `ui/theme/` — Material3 theme, `FontSize` scale object, `Color`, `Type`

**Navigation:** Uses **Navigation 3** (`androidx.navigation3`), not the older Navigation 2. The back stack is a `NavBackStack<NavKey>` created with `rememberNavBackStack` in `MainActivity`. Screens are `@Serializable data object`s implementing the `AppScreen : NavKey` sealed interface. Bottom nav pops to root then pushes (Expenses is always the root).

**State management:** Each screen's ViewModel exposes `StateFlow<XxxUiState>` with three states: `Loading`, `Empty`, `Content(items, totalText)`. Screens collect state via `collectAsState()`.

**Theme:** Dark theme is currently hardcoded to `false` in `Shmrandroid2026maximlabinTheme`. Dynamic color is disabled. Custom semantic color roles are mapped in `LightColorScheme` (e.g., `surfaceVariant` = bottom nav container, `secondaryContainer` = selected tab indicator).

**Features implemented:** Expenses list, Income list, Accounts list, Settings (stub). Expenses/Income/Accounts load real data from the SHMR Finance API (`https://shmr-finance.ru/api/v1`, spec at `https://shmr-finance.ru/swagger`). The `di/` package is an empty stub for future DI.

**Networking:** Retrofit 3 + OkHttp 5 + kotlinx-serialization. Bearer token is read from `API_TOKEN` in `local.properties` (not committed) and exposed via `BuildConfig.API_TOKEN`; without it the API returns 401 and screens show the Error state. Read/pull calls are wrapped in the coroutine helper `retryOn5xx { … }` (`core/network/RetryOn5xx.kt`), which re-requests up to 3 times with a 2s `delay` on 5xx — non-blocking and cancellation-aware (no `Thread.sleep` interceptor). Expenses/Income repositories load transactions for a user-chosen date range (defaulting to the current month) via `PeriodFilterBar` → `DateRangeBottomSheet`.

## Key Libraries

| Library | Version |
|---|---|
| Kotlin | 2.2.20 |
| AGP | 8.13.2 |
| Compose BOM | 2026.06.01 |
| Navigation 3 | 1.1.4 |
| Lifecycle / ViewModel | 2.10.0 |
| kotlinx-serialization | 1.9.0 |
| Retrofit | 3.0.0 |
| OkHttp | 5.1.0 |

Dependency versions are managed centrally in `gradle/libs.versions.toml`.

## Conventions

- Keep logic out of composables. UI files should only lay out state and forward events; any computation (date/calendar math, formatting, parsing, mapping, business rules) lives in ViewModels, use cases, or `core/util` helpers so it stays unit-testable. Example: the month-grid math lives in `core/util/CalendarGrid.kt`, not in the calendar composables.
- Screen composables split into a public entry-point (takes ViewModel) and a private `XxxScreenContent` (takes UiState) to enable `@Preview` without a ViewModel.
- Dimension constants are `private val` at the top of each file in `dp`/`sp`, not in a shared tokens file.
- Strings live in `res/values/strings.xml` (Russian) and `res/values-en/strings.xml` (English).
- No DI framework yet — ViewModels are created via `viewModel()` factory with no-arg constructors.