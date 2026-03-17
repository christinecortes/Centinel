# Centinel: The Wallet Watcher

> **Financial clarity through minimal, intentional design.**

Centinel is a modern Android personal finance tracker designed to help users monitor expenses, manage budgets, and understand their spending habits through a clean and intentional interface. Built using Kotlin, Jetpack Compose, Room, and Firebase, the app follows a scalable MVVM architecture that combines reliable local data storage with optional cloud synchronization.

---

## Features

### Core Finance
| Feature | Details |
|---|---|
| Transaction logging | Record income, expenses, and transfers with amount, date, time, category, wallet, and notes |
| Multi-wallet support | Separate wallets for personal, business, savings, etc. — each with its own transaction history |
| Budget tracking | Create budgets by period and category; visual progress bars for spent vs. remaining |
| Templates | Save recurring transaction skeletons and apply them with one tap |
| Categories | User-defined categories with custom icons |
| Data export | Export transactions by date range in **CSV**, **JSON**, or **PDF** format |

### Home Dashboard
| Feature | Details |
|---|---|
| Balance summary | Live net balance, total income, and total expenses pulled from the local DB |
| Donut chart | Income and expense overview |
| Wallet overview | Quick-access of wallet cards from the home screen |

### Platform & Security
| Feature | Details |
|---|---|
| Firebase Authentication | Email/password sign-in and Google Sign-In |
| Cloud sync | Full Firestore-backed sync — restore all data on a new device, or manually sync across multiple devices |
| Local persistence | Room DB as the single source of truth; Firestore is the cloud backup |
| Dark / Light Theme | System-based (inherits device theme) |

---

## Screens & Navigation

> Routes use a type-safe sealed `Screen` class with Navigation Compose.

- **Auth Flow** — Sign In · Sign Up · Forgot Password

- **Main Tabs (Bottom Nav)** — Home · Transactions · Budgets · Settings

- **Full-Screen Routes** — Create & Update flows for Transactions, Wallets, Budgets, Templates, and Categories

---

## Architecture

Centinel follows **MVVM Architecture** with a strict separation between data and presentation layers.

```
app/src/main/java/com/example/centinel
├── data/
│   ├── local/
│   │   ├── dao/            # Room data access objects
│   │   ├── entity/         # Room entities (1-to-1 with DB tables)
│   │   ├── view/           # Room database views (pre-joined detail views)
│   │   └── database/       # AppDatabase (Room)
│   ├── remote/
│   │   ├── datasource/     # Firestore remote data source
│   │   ├── dto/            # Firestore data transfer objects
│   │   └── mapper/         # Local entity <-> Remote DTO mappers
│   ├── repository/
│   │   ├── interfaces/     # Repository contracts
│   │   └── implementation/ # Concrete repositories (Room + Firestore)
│   └── sync/               # CloudSyncManager — restore & manual sync logic
│
├── di/                     # Hilt modules (Auth, Database, Firestore, Repository, Coroutines)
│
├── ui/
│   ├── pages/              # All Compose screens
│   ├── model/              # UI-layer models
│   └── theme/              # Color, Typography, Theme
│
├── viewmodel/              # Manage UI state and interact with repositories
│
├── util/                   # Formatters, ID generators, data seeders, icon mappers
│
├── CentinelApp.kt          # Application class; initializes global app configuration
└── MainActivity.kt         # App entry point; hosts the Compose UI and navigation
```

**Data flow:** Compose screen → ViewModel (`StateFlow`) → Repository → Room DB (local) / Firestore (remote)

---

## Tech Stack

| Category | Library / Tool | Version |
|---|---|---|
| Language | Kotlin | 2.0.21 |
| UI | Jetpack Compose + Material 3 | BOM 2024.09 |
| Navigation | Navigation Compose (type-safe) | 2.9.7 |
| DI | Dagger Hilt | 2.57.1 |
| Local DB | Room | 2.6.1 |
| Cloud DB | Firebase Firestore | 26.1.1 |
| Auth | Firebase Authentication | 23.2.1 |
| Google Sign-In | Google Identity / Play Services Auth | 1.1.0 / 21.2.0 |
| Charts | YCharts | 2.1.0 |
| Serialization | Kotlinx Serialization JSON | 1.6.3 |
| Concurrency | Kotlin Coroutines + Flow | — |
| Splash screen | AndroidX Core Splashscreen | 1.0.1 |
| Min SDK | Android 10 | API 29 |
| Target / Compile SDK | Android 16 | API 36 |

---

## Getting Started

### Prerequisites

- **Android Studio Narwhal** (or later)
- **JDK 11**
- A **Firebase project** with Authentication and Firestore enabled

### Setup & Run

1. Open in **Android Studio Narwhal**.  
2. Build & run on **Android 10+ (API 29+)** device/emulator.  
3. The app launches into the **Sign In** screen. Create a new account via **Sign Up** or use Google Sign-In.

---

## Reusable UI Components

Centinel ships a library of standardized building blocks that keep every screen consistent:

- **Inputs** — `InputCard`, `InputDropdownCard`, `InputNumberCard`, `InputDateCard`, `InputTimeCard`, `InputEmailCard`, `InputPasswordCard`

- **Cards & Lists** — `TransactionCard`, `WalletCard`, `BudgetItemCard`, `TemplateCard`

- **Buttons & CTAs** — `SaveButton`, `UpdateCTAButton`, `DeleteCTAButton`, `CreateBoxCTA`, `PrimaryAuthButton`, `GoogleButton`

- **Layout** — `SectionContainer`, `SectionHeader`, `TopBoxLabel`

- **Dialogs** — `ConfirmDeleteDialog`, `ExportDataDialog`, `SyncDataDialog`, `SignOutDialog`, `DeleteAccountDialog`


---

## Team Members

- Christine Joy Cortes
- Eldan Eunice Sinsuan
- Sarah Nicole Hular
- Mara Julienne Cervantes
- Denise Claire Monghit
