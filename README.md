# Centinel: The Wallet Watcher

Centinel is a minimal, habit-forming personal finance app built with **Kotlin + Jetpack Compose (Material 3)**. It focuses on fast logging, budget visibility, and simple insights—without the bloat.

> **Status:** This repository contains the **front-end/UI only**. No backend, cloud sync, or persistent storage is wired yet. All data flows are locally managed UI state intended to be connected to services later.

---

## Why Centinel?

Managing money should be quick and obvious—not a chore. Many finance apps are either too complex (steep learning curve) or too bare-bones (little value). Centinel aims for the sweet spot: **friction-light logging**, **gentle accountability**, and **clean, readable screens**.

**Core problems addressed:**
- Repetitive manual entry and high friction  
- Lack of accountability (no reminders or streaks)  
- Hard-to-read spending overviews  
- Mixing personal and business transactions

**How Centinel helps:**
- Fast, minimal input flows for adding income/expenses  
- Optional reminders and streaks to build consistency  
- Simple, focused summaries that make totals and trends easy to scan  
- Multiple wallets to separate personal, business, and savings

---

## Key Features (Front-End Prototype)

| Feature                    | Details                                                                                           |
|---------------------------|----------------------------------------------------------------------------------------------------|
| Quick transaction logging | FAB-triggered flow with reusable inputs (date, time, amount, dropdowns, notes).                   |
| Multi-wallet management   | Create/update wallets; each wallet has its own transaction history.                                |
| Budgets with progress     | Create budgets by period/category; visual progress bars for spent vs. remaining.                  |
| Templates                 | Save recurring transaction skeletons; apply with one tap.                                          |
| Categories                | Create/update categories; pick icons/colors.                                                       |
| Histories                 | Wallet & budget transaction lists using consistent cards and dividers.                             |
| Authentication            | Sign Up, Sign In, Forgot Password, Biometric/PIN.                                        |
| Settings                  | Manage preferences, user account, categories, templates, default wallet/currency (bottom sheets).       |
| Dialogs & safety          | Styled confirmation dialogs for destructive actions to prevent mistakes.                           |

---

## Screens & Navigation

Routes are represented by a sealed `Screen` class for type-safe navigation.

- **Authentication:**
  `SignIn`, `SignUp`, `ForgotPassword`, `ScreenLock`
- **Main graph** (with bottom navigation bar):
  `Home`, `Transactions`, `Budgets`, `Settings`
- **Detail/full-screen routes** (no bottom navigation bar):  
  `CreateTransaction`, `Wallets`, `WalletTransactions`, `UpdateTransaction`,  
  `CreateWallet`, `UpdateWallet`, `CreateBudget`, `UpdateBudget`, `BudgetTransactions`,  
  `Templates`, `CreateTemplate`, `UpdateTemplate`, `Categories`, `CreateCategory`, `UpdateCategory`

---

## Architecture & Tech

| Aspect        | Details                                                                                 |
|---------------|------------------------------------------------------------------------------------------|
| Language      | Kotlin                                                                                   |
| UI            | Jetpack Compose, Material 3                                                              |
| Navigation    | Navigation-Compose                                                                       |
| Design system | Plus Jakarta Sans, rounded surfaces, outline borders, consistent spacing                 |
| State         | `remember` / `rememberSaveable` with **state-hoisted** inputs                            |
| Theming       | Light/Dark, edge-to-edge, transparent system bars                                        |

> **Front-end only:** No repositories, DAOs, or network modules yet. All inputs are prepared for future data binding.

---

## Reusable UI Building Blocks

- **Inputs:** `InputCard`, `InputDropdownCard`, `InputNumberCard`, `InputDateCard`, `InputTimeCard`, `InputEmailCard`, `InputPasswordCard`  
- **Cards & Lists:** `TransactionCard`, `WalletCard`, `BudgetItemCard`, `TemplateCard`  
- **CTAs & Controls:** `SaveButton`, `UpdateCTAButton`, `DeleteCTAButton`, `CreateBoxCTA`, `PrimaryAuthButton`, `GoogleButton`  
- **Sections & Headers:** `SectionContainer`, `SectionHeader`, `TopBoxLabel`  
- **Dialogs & Sheets:** `ConfirmDeleteDialog`, `ConfirmDeleteDialogStyled`, bottom-sheet pickers (wallet/currency)

> These components standardize layout, spacing, and typography for quick screen composition.

---

## Setup & Run

1. Open in **Android Studio Narwhal**.  
2. Build & run on **Android 10+ (API 29+)** device/emulator.  
3. The app starts in the **auth flow** (Sign In/Sign Up).

---

## Roadmap

- Wire **auth** (email/Google), **biometrics**, and **secure storage**
- Add **filters** & **notifications**
- **Receipt OCR** for faster logging
- **Data export** with date range for backup
- **Charts** backed by real data
- **Firebase** + repository layer + tests
