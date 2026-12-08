# Agile Retrospectives - FreelancerMoneyApp

This document records the Sprint Retrospectives, reflecting on what went well, what could be improved, and action items for the next iteration.

---

## Sprint 0 (Day 1): Foundation & CI/CD
**Goal:** Set up the Android project, MVVM package structure, Room dependencies, and a working CI pipeline.

**What Went Well?**
*   Successfully implemented the MVVM + Repository folder structure from Day 1, which prevents "God Classes" later.
*   Successfully configured Kotlin Symbol Processing (KSP) for Room database generation.
*   The Continuous Integration (CI) pipeline using GitHub Actions is fully functional and passing (Green status).

**What Didn't Go Well?**
*   Encountered dependency conflict issues (e.g., `androidx.core` version mismatches with `compileSdk 36`).
*   Struggled with Kotlin DSL syntax errors in `build.gradle.kts` due to copy-paste issues.
*   Spent too much time troubleshooting build configurations rather than writing business logic.

**Action Items for Sprint 1:**
*   **Pin all dependency versions** in `libs.versions.toml` to prevent unexpected Gradle sync errors.
*   Run `./gradlew testDebugUnitTest` locally *before* pushing to GitHub to ensure the CI pipeline stays green.
*   Focus on writing actual application code (Entities, DAOs, ViewModels).

---

## Sprint 1 (Day 2-3): Core Transactions
**Goal:** Implement Room Database, Add Transaction UI, and Transaction List (US-01, US-02, US-03).

**What Went Well?**
*   Room, `AppDatabase` (singleton), and `TransactionRepository` gave the app a clear single source of truth, matching the architecture planned in Sprint 0.
*   `DateUtils` was extracted when the Add Transaction screen was built, so date formatting was not copied across later screens.
*   `TransactionAdapter` used `ListAdapter` and `DiffUtil` rather than `notifyDataSetChanged()`, which keeps list updates efficient as the history grows.
*   Dependency versions stayed pinned in `libs.versions.toml`, following the Sprint 0 action item.

**What Didn't Go Well?**
*   The backlog's one-day sprint length did not match calendar time: US-01 and US-02 landed on 3 November 2026 (`f43c1b1`), while the transaction list (US-03) arrived on 14 November 2026 (`781d5e1`).
*   That list commit also started monthly summaries and delete (US-04 / US-05 partial), so work spilled across the planned Sprint 1 / Sprint 2 boundary.
*   Automated coverage stayed thin: `MoneyValidatorTest` existed, but it lived under `androidTest/` (instrumented) and there were still no ViewModel unit tests.

**Action Items for Sprint 2:**
*   Finish edit and the rest of delete (US-05) and complete the monthly summary (US-04).
*   Keep sharing one screen for add and edit so the form is not duplicated.
*   Plan more local unit tests for validators, formatters, and ViewModels, not only instrumented tests.

---

## Sprint 2 (Day 4-5): Summary & Editing
**Goal:** Implement monthly summaries and Edit/Delete functionality (US-04, US-05).

**What Went Well?**
*   Edit was added to the existing Add Transaction screen and ViewModel (`editingId`, `loadForEdit()`, `EXTRA_TRANSACTION_ID`) instead of a second almost-identical activity, which avoided a Duplicate Code smell (`9ce4233`, 19 November 2026).
*   `MainViewModel` already used `MediatorLiveData` for balance; the month navigator and filter chips (`045df1e`, 28 November 2026) then drove the list, totals, and balance through one `FilterState` and `switchMap`.
*   `MonthYear` was introduced as a small API 24-compatible value class so month rollover did not depend on `java.time.YearMonth` (API 26+).

**What Didn't Go Well?**
*   US-04's backlog wording is "the current month," but the shipped UI also lets the user move between months and filter by income or expense. The extra behaviour is useful, but it was not called out as a new backlog item.
*   Bad smells were still in the code at the end of this sprint: hardcoded error strings in `AddTransactionViewModel`, shared `SimpleDateFormat` / `NumberFormat` instances that froze `Locale.getDefault()` at class init, and `populateForm()` writing the amount with `toString()`.
*   Unit tests had still not caught up with the ViewModels or the new date/month helpers.

**Action Items for Sprint 3:**
*   Fix the remaining smells (typed save errors, thread-safe formatters, two-decimal form amounts) before writing the report so the report can cite real evidence.
*   Move and expand unit tests (`MoneyValidatorTest` into `app/src/test/`, plus DateUtils, CurrencyFormatter, MonthYear, and ViewModel tests).
*   US-06 (category charts) and US-07 (CSV export) were later implemented and refined.

---

## Sprint 3 (Day 6-7): Visualisation & Final Polish
**Goal:** Add pie charts, finalize refactoring, and complete the 2500-word report.

**What Went Well?**
*   On branch `submission-prep`, hardcoded save errors were replaced with a `SaveError` sealed class mapped in the Activity to `strings.xml` (`dfa656e`, 4 December 2026).
*   `DateUtils` and `CurrencyFormatter` now create formatters per call and read the locale at call time; the edit form uses `CurrencyFormatter.formatPlain()` so amounts show two decimal places (`55df83e`, 4 December 2026).
*   `MoneyValidatorTest` was moved from `androidTest/` to `test/` and expanded; `MainViewModelTest` and `AddTransactionViewModelTest` were added with `FakeTransactionDao`, `InstantTaskExecutorRule`, and `coroutines-test`.
*   US-06 implemented: donut charts for both income and expense by category, shown from a clear Charts button. Dialog content is wrapped in a `ScrollView` so it remains usable on smaller screens.
*   US-07 implemented: CSV export of the full selected month (ignores the type filter). CSV generation lives in `CsvExporter` (util) and is covered by unit tests for quotes and commas in notes.
*   Review feedback addressed: whole-month export, clearer empty-state message (“Nothing to export”), success toast removed, duplicated category logic consolidated.

**What Didn't Go Well?**
*   The 2500-word Task 2 report still needs updating — it currently describes US-06 and US-07 as deferred.
*   Chart text sizes are still in raw pixels; dark-mode centre colour is hard-coded white (noted for later polish).
*   No instrumented UI tests for the charts or export flow.

**Final Project Reflection:**
*   MoSCoW was useful: Must and Should stories (US-01 to US-05) were completed first, then the Could Haves (US-06, US-07) were added once the core was stable.
*   Moving CSV logic into a pure `CsvExporter` and unit-testing it kept the Activity thin and made the MVVM claim stronger.
*   Planned one-day sprints slipped on the calendar, but the backlog and this retrospective still show what was actually delivered in each increment. GitHub Actions CI remains configured for `main` / `develop`.

---

## UI polish: dark mode and add/edit navigation
**Date:** 4 December 2026  
**Branch:** `ui-dark-mode-and-back-nav` (from `origin/develop` at `fac7efc`)

**What was fixed?**
*   Night mode did not actually use a dark surface palette. Layouts referenced `surface_background`, `surface_card`, `text_primary`, and `text_secondary`, which only had light values, and `values-night/themes.xml` pointed `colorSurface` at the white `surface_card` while leaving `android:windowLightStatusBar` as true (dark status-bar icons on a dark bar). A `values-night/colors.xml` now overrides those colours, plus the income/expense card fills, with readable dark-indigo surfaces. The unused bright purple `surface_card_dark` was not used. The night theme now uses a real dark `colorSurface`, light `colorOnSurface` / primary text, and `windowLightStatusBar` false.
*   The add/edit screen had no visible back control. The theme is `NoActionBar` and `activity_add_transaction.xml` had no toolbar, but `AddTransactionActivity` still called `supportActionBar?.title` and the manifest already declared `parentActivityName=".MainActivity"`. The screen now has a `MaterialToolbar` with up navigation, and the toolbar title switches between "New Transaction" and "Edit Transaction". The in-layout title that always said "New Transaction" was removed so it could not disagree with edit mode.
*   List-row date and note text used `@android:color/darker_gray` instead of the themed secondary text colour; they now use `@color/text_secondary` so they follow night mode.

**What was not done?**
*   These changes were checked by inspecting the layouts and themes and by running `./gradlew testDebugUnitTest`. There is no emulator screenshot or device log in the repository for the new dark theme.
*   US-06 and US-07 are now implemented (charts + CSV export). The existing row-tap edit flow remains.
