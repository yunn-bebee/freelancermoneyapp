# Refactoring Log - FreelancerMoneyApp

This log records design decisions and smell fixes that are evidenced in the repository (commit messages, source comments, and the current code). It does not describe work that is not in the project.

---

## 1. Earlier refactors (on `develop` and before)

### 1.1 DateUtils extracted (commit `f43c1b1`, 3 Nov 2026)

The Add Transaction work (US-01, US-02) introduced `DateUtils` so date formatting was not copied across screens. The commit message states it was "extracted to prevent duplicate date-formatting code." The object still uses `java.util.Calendar` rather than `java.time`, which needs API 26, because `minSdk` is 24.

### 1.2 Repository, database singleton, and manual composition root (`f43c1b1`)

The same commit added `TransactionRepository` as the single source of truth over `TransactionDao`, and `AppDatabase` as a singleton. Comments in `AppDatabase.kt` record two design notes:

- Creating a Room database is expensive, so a single instance is reused (Singleton).
- No class outside the data layer should touch the DAO; the UI talks to the repository (Repository pattern).

`FreelancerMoneyApp` is the composition root. Its comment explains that Hilt/Dagger was not added for a project of this size; the graph is built by hand with `by lazy` so tests can construct their own repository.

### 1.3 CurrencyFormatter extracted (commit `781d5e1`, 14 Nov 2026)

When the transaction list and monthly summary cards were added (US-03, US-04 partial), `CurrencyFormatter` was extracted so list rows and summary totals shared one formatting path. The class comment still calls this out as a "Duplicate Code" prevention, and mentions a future CSV exporter that is not implemented (see US-07 in `BACKLOG.md`).

### 1.4 ListAdapter and DiffUtil (`781d5e1`)

`TransactionAdapter` uses `ListAdapter` with `DiffUtil` rather than `notifyDataSetChanged()`. The commit message records this choice explicitly.

### 1.5 Single Add / Edit screen (commit `9ce4233`, 19 Nov 2026)

Edit support (US-05) was added to the existing Add screen and ViewModel (`editingId`, `loadForEdit()`, `EXTRA_TRANSACTION_ID`) instead of a second nearly identical screen. `AddTransactionViewModel` documents this as removing a "Duplicate Code" smell: add and edit share the same fields, validation, and layout.

### 1.6 MonthYear and range queries (commit `045df1e`, 28 Nov 2026)

Month navigation and filter chips introduced an immutable `MonthYear` value class (`previous()` / `next()` with year rollover) because `java.time.YearMonth` requires API 26. `MainViewModel` holds a `FilterState` and uses `switchMap` so the list, totals, and `MediatorLiveData` balance all follow the selected month and filter type. `TransactionDao` / `TransactionRepository` gained range-based queries to support that.

---

## 2. Smell fixes on `submission-prep`

### 2.1 Hardcoded save-error strings → `SaveError` + `strings.xml` (commit `dfa656e`, 4 Dec 2026)

**Smell:** Magic strings / hardcoded UI text in the ViewModel. `AddTransactionViewModel.saveTransaction()` posted `SaveResult.Error` with English literals:

- `"Enter a valid amount between 0.01 and 1,000,000"`
- `"Please select a category"`
- `"Could not save: ${e.message}"`

**Fix:** A sealed class `SaveError` (`InvalidAmount`, `MissingCategory`, `SaveFailed(causeMessage)`) is carried by `SaveResult.Error`. `AddTransactionActivity` maps each variant to string resources:

- `error_invalid_amount`
- `error_missing_category`
- `error_could_not_save`
- `error_could_not_save_with_reason`

The ViewModel no longer owns user-facing copy, and the error type is unit-testable without Android resources.

### 2.2 Thread-unsafe, locale-frozen formatters (commit `55df83e`, 4 Dec 2026)

**Smell:** `DateUtils` kept shared `SimpleDateFormat` instances, and `CurrencyFormatter` kept a shared `NumberFormat`, both built once with `Locale.getDefault()` at class initialisation. `SimpleDateFormat` and `NumberFormat` are not thread-safe, and a frozen locale would ignore a later device locale change.

**Fix:** Both objects create a formatter on each call and take an optional `Locale` that defaults to `Locale.getDefault()` at call time. Call sites were unchanged.

### 2.3 Two-decimal amount in `populateForm()` (`55df83e`)

**Smell:** `AddTransactionActivity.populateForm()` used `transaction.amount.toString()`, which can show `10.5` or `10.0` instead of two decimal places.

**Fix:** `CurrencyFormatter.formatPlain()` formats with `String.format(Locale.US, "%.2f", amount)` so the field always shows two decimals and a `.` separator that `MoneyValidator` / `String.toDouble()` can parse. The activity now calls `formatPlain()` when pre-filling the edit form.

---

## 3. Test moves and expansion

### 3.1 `MoneyValidatorTest` moved to unit tests (`dfa656e`)

The original `MoneyValidatorTest` (five cases: valid amount, zero, negative, non-numeric, empty) lived under `app/src/androidTest/`, so it ran as an instrumented test. It was moved to `app/src/test/` and expanded with integer amounts, the inclusive `0.01`–`1000000` boundaries, values just outside those bounds, blank input, and comma-formatted `"1,000"`.

### 3.2 Formatter, month, and ViewModel tests (`55df83e`)

Unit-test dependencies `kotlinx-coroutines-test` and `androidx.arch.core:core-testing` were added, with `unitTests.isReturnDefaultValues = true`.

New tests under `app/src/test/`:

- `DateUtilsTest` — locale-aware formatting, start/end of month, leap and common February
- `CurrencyFormatterTest` — US/UK currency format and `formatPlain()`
- `MonthYearTest` — previous/next and year rollover
- `FakeTransactionDao` — in-memory `TransactionDao` that refreshes `LiveData` after writes
- `MainViewModelTest` and `AddTransactionViewModelTest` — `InstantTaskExecutorRule` plus a `MainDispatcherRule` (`UnconfinedTestDispatcher`)

`./gradlew testDebugUnitTest` on this branch reported 48 tests, 0 failures (including the existing `ExampleUnitTest` and the expanded `MoneyValidatorTest`).

---

## 4. Dark theme resources and add/edit toolbar (`ui-dark-mode-and-back-nav`)

Dark mode was already declared (`Theme.Material3.DayNight.NoActionBar`), but it did not work in practice:

- Layouts hard-coded `@color/surface_background`, `@color/surface_card`, `@color/text_primary`, and `@color/text_secondary`, which existed only as light-theme values in `values/colors.xml`. There was no `values-night/colors.xml`.
- `values-night/themes.xml` set `colorSurface` to `@color/surface_card` (white) and left `android:windowLightStatusBar` as true.
- `surface_card_dark` (`#6D69E1`, a bright purple) was defined but unused, and would have failed contrast if used as a card colour.

The fix was to add `values-night/colors.xml` that overrides the same colour names the layouts already use, with a dark indigo background, a slightly lifted dark card (`#1B1448`, not the unused purple), light primary/secondary text, a darker divider, and muted income/expense card fills. The night theme now points `colorSurface` at that dark card, sets `colorOnSurface` and `android:textColorPrimary` to the light text colours, and sets `windowLightStatusBar` to false.

The add/edit screen also gained a `MaterialToolbar` with `setDisplayHomeAsUpEnabled(true)` and `onSupportNavigateUp()`, because the `NoActionBar` theme meant the existing `supportActionBar?.title` calls had no bar to show a title or a back arrow. The form's always-visible "New Transaction" heading was removed so the toolbar can be the single add-vs-edit title.
