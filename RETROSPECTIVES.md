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
*   [Fill in after completing Sprint 1 - e.g., "Room database integration was smooth", "RecyclerView with DiffUtil works perfectly."]

**What Didn't Go Well?**
*   [Fill in after completing Sprint 1 - e.g., "Struggled with coroutine scopes", "UI layout took longer than expected."]

**Action Items for Sprint 2:**
*   [Fill in - e.g., "Use LiveData more effectively using MediatorLiveData", "Add more unit tests for the ViewModel."]

---

## Sprint 2 (Day 4-5): Summary & Editing
**Goal:** Implement monthly summaries and Edit/Delete functionality (US-04, US-05).

**What Went Well?**
*   [Fill in after completing Sprint 2]

**What Didn't Go Well?**
*   [Fill in after completing Sprint 2]

**Action Items for Sprint 3:**
*   [Fill in - e.g., "Focus heavily on refactoring bad smells before the final submission."]

---

## Sprint 3 (Day 6-7): Visualisation & Final Polish
**Goal:** Add pie charts, finalize refactoring, and complete the 2500-word report.

**What Went Well?**
*   [Fill in after completing Sprint 3]

**What Didn't Go Well?**
*   [Fill in after completing Sprint 3]

**Final Project Reflection:**
*   [e.g., "The Agile approach allowed me to adapt when I fell behind on the chart feature. Continuous Integration saved me from submitting broken code."]