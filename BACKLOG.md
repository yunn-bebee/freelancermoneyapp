# Product Backlog - FreelancerMoneyApp

**Product Vision:** A mobile application for freelancers to easily track variable income streams and business expenses, providing a clear overview of their financial health.
**Product Owner:** Yunn Thu Thu
**Development Team:** Yunn Thu Thu (Solo Developer)
**Sprint Length:** 1 Day (Timeboxed for rapid iteration)

## User Stories (Product Backlog Items)

| ID | User Story | Priority (MoSCoW) | Estimate (Story Points) | Status |
| :--- | :--- | :--- | :--- | :--- |
| **US-01** | As a freelancer, I want to add an income transaction (amount, category, date, note) so that I can record when I get paid. | Must Have | 3 | Done |
| **US-02** | As a freelancer, I want to add an expense transaction so that I can track my business spending. | Must Have | 3 | Done |
| **US-03** | As a freelancer, I want to view a list of all my transactions sorted by date so that I can review my history. | Must Have | 5 | Done |
| **US-04** | As a freelancer, I want to see my total income, total expenses, and net balance for the current month. | Should Have | 3 | Done |
| **US-05** | As a freelancer, I want to edit or delete a transaction so that I can fix mistakes. | Should Have | 3 | Done |
| **US-06** | As a freelancer, I want to see a pie chart of my expenses by category so that I can understand where my money goes. | Could Have | 5 | Done |
| **US-07** | As a freelancer, I want to export my transactions to a CSV file so that I can share them with my accountant. | Could Have | 5 | Done |

---

## Sprint Planning

### Sprint 0: Foundation & Architecture (Day 1)
*   **Sprint Goal:** Establish a clean MVVM architecture, configure Room database dependencies, and set up the CI/CD pipeline.
*   **Items Included:** Project setup, Git initialization, GitHub Actions CI setup, JUnit `MoneyValidator` test.
*   **Status:** ✅ Completed (See Sprint 0 Retrospective)

### Sprint 1: Core CRUD & Transactions (Day 2-3)
*   **Sprint Goal:** Allow users to add and view income and expense transactions.
*   **Items Included:** US-01, US-02, US-03
*   **Velocity Target:** 11 Story Points
*   **Status:** ✅ Completed

### Sprint 2: Summaries & Editing (Day 4-5)
*   **Sprint Goal:** Provide users with monthly financial summaries and the ability to manage existing records.
*   **Items Included:** US-04, US-05
*   **Velocity Target:** 6 Story Points
*   **Status:** ✅ Completed (month navigation and type filters were added on top of the original "current month" wording of US-04)

### Sprint 3: Visualisation & Polish (Day 6-7)
*   **Sprint Goal:** Add visual financial insights and prepare the final submission and report.
*   **Items Included:** US-06 (Optional depending on time), Refactoring review, Report writing.
*   **Velocity Target:** 5+ Story Points
*   **Status:** Completed — US-06 (donut charts for income and expense by category) and US-07 (CSV export of the full month) implemented and unit-tested. Review fixes applied (ScrollView, whole-month export, CsvExporter). Task 2 report still needs updating to reflect the new features.

---

## Definition of Done (DoD)
A Product Backlog Item is considered "Done" when:
1. The code is written and follows the MVVM architecture.
2. The code compiles and the app builds successfully.
3. Unit tests are written and pass locally.
4. The CI pipeline (GitHub Actions) is green.
5. The feature has been manually tested on an Android Emulator without crashing.