# Java-End-Of-Sem
My Java Project for the End of my 2nd year 1st semester|| A pharmacy stock and Expiry track system

# MediStock — Pharmacy Stock & Expiry Management

A desktop inventory and expiry-control system for small community pharmacies.
MediStock tracks stock at **batch level**, enforces **First-Expiry-First-Out (FEFO)**
dispensing, surfaces expiry and low-stock alerts, keeps a persistent audit trail,
and ships as a **native Windows executable** with a bundled Java runtime.

Built with Java Swing + FlatLaf, Maven, and file-based persistence. No server,
no internet connection, and no database installation required.

---

## Table of Contents

1. [Features](#features)
2. [Screenshots](#screenshots)
3. [Technology Stack](#technology-stack)
4. [Project Structure](#project-structure)
5. [Architecture](#architecture)
6. [Getting Started](#getting-started)
7. [Building a Runnable JAR](#building-a-runnable-jar)
8. [Building the Native Windows App](#building-the-native-windows-app)
9. [Data Storage](#data-storage)
10. [Roles & Default Accounts](#roles--default-accounts)
11. [Usage Guide](#usage-guide)
12. [Business Rules](#business-rules)
13. [Security Notes](#security-notes)
14. [Troubleshooting](#troubleshooting)
15. [Limitations & Future Work](#limitations--future-work)
16. [Academic Disclaimer](#academic-disclaimer)

---

## Features

### Inventory
- Batch-level CRUD: add, edit (button or double-click a row), delete with confirmation.
- Duplicate batch-number rejection.
- Live search/filter across all columns; click column headers to sort.
- Colour-coded status column: `Safe`, `Warning`, `Critical`, `Expired`.

### Dispensing
- Medicine dropdown populated from current stock (no typo-driven "not found" errors).
- **FEFO preview**: shows exactly which batches will be consumed and how many units
  from each, plus a shortfall warning, *before* anything is deducted.
- Expired batches are never dispensed.
- Every successful dispense is recorded as a transaction and persisted immediately.

### Monitoring & Analytics
- Dashboard with an action-required banner (expired / critical / low-stock counts).
- Four statistic cards: total batches, safe stock, expiring soon, low stock.
- Custom-painted **pie chart** of expiry-status distribution (pure `Graphics2D`, no chart library).
- Custom-painted **bar chart** of units dispensed over the last six months.
- Dedicated Expiry Alerts panel.

### Audit & Reporting
- Transaction history with stable IDs (`TXN-<epoch>`) and timestamps that survive restarts.
- One-click **CSV export** via a Save dialog (opens cleanly in Excel).

### Security & Operations
- Sign-in with two roles: **Manager** and **Pharmacist** (role-based access control).
- Passwords stored as **SHA-256 hashes**, never plaintext.
- **Backup / Restore** to a timestamped `.zip` (Manager only), with an entry allowlist
  that prevents zip-slip path traversal.
- Light / dark clinical theme toggle.
- Data directory pinned to the user home folder, so behaviour is identical whether
  launched from a terminal, a double-click, or the packaged executable.
- Automatic save on window close and after every mutation.

---

## Screenshots

Add images to `docs/screenshots/` and reference them here:

| View | File |
|---|---|
| Dashboard (light) | `docs/screenshots/dashboard-light.png` |
| Dashboard (dark) | `docs/screenshots/dashboard-dark.png` |
| Stock inventory | `docs/screenshots/stock.png` |
| Dispense preview | `docs/screenshots/dispense-preview.png` |
| Transaction history | `docs/screenshots/history.png` |
| Sign-in | `docs/screenshots/login.png` |

---

## Technology Stack

| Component | Choice |
|---|---|
| Language | Java (source/target 17; developed and packaged on JDK 27) |
| GUI | Java Swing |
| Look & feel | FlatLaf 3.4 (`FlatLightLaf` / `FlatDarkLaf`) |
| Build | Maven + `maven-assembly-plugin` 3.6.0 (`jar-with-dependencies`) |
| Persistence | CSV files in the user home directory |
| Charts | Custom `Graphics2D` painting (no external chart dependency) |
| Packaging | `jpackage` (app-image, bundled runtime) |
| Credentials | SHA-256 via `java.security.MessageDigest` |

---

## Project Structure

```
PharmacyStockExpiryTracker/
├── src/                          # NOTE: non-standard Maven source root (see pom.xml)
│   ├── MainApp.java              # Entry point: theme, load, login, window
│   ├── MainFrame.java            # JFrame + CardLayout navigation + sidebar actions
│   ├── PharmacyTheme.java        # Central light/dark palette + UIManager defaults
│   ├── InventoryManager.java     # Domain logic: stock, FEFO, persistence, aggregation
│   ├── Batch.java                # Domain entity: name, batch no., qty, expiry
│   ├── Transaction.java          # Domain entity: audit record
│   ├── Session.java              # Signed-in user + role
│   ├── UserManager.java          # users.csv, hashing, authentication
│   ├── LoginDialog.java          # Sign-in loop
│   ├── BackupManager.java        # Zip backup/restore with allowlist
│   ├── DashboardPanel.java       # Banner, cards, charts
│   ├── StockPanel.java           # Search, CRUD dialogs, status renderer
│   ├── DispensePanel.java        # Combo box, preview, dispense
│   ├── AlertsPanel.java          # Expiry alert list
│   ├── HistoryPanel.java         # Audit table + CSV export
│   ├── PieChartPanel.java        # Custom pie chart
│   └── BarChartPanel.java        # Custom six-month bar chart
├── pom.xml
├── dist/                         # Staging folder for jpackage input
├── dist-out/                     # jpackage output (MediStock app-image)
└── README.md
```

> **Build note:** sources live directly in `src/`, so `pom.xml` declares
> `<sourceDirectory>src</sourceDirectory>`. Without this, Maven compiles nothing
> and produces an empty jar.

---

## Architecture

Three loosely-coupled layers:

```
Presentation   MainFrame + five JPanel views + two chart panels
                     |  (depends on, never owns)
Domain         InventoryManager  --owns-->  Batch, Transaction
                     |
Persistence    CSV read/write pinned to ~/MediStockData
Security       UserManager + Session + LoginDialog (cross-cutting)
Operations     BackupManager (cross-cutting)
```

- Views never talk to each other; they read from and write to `InventoryManager`.
- A single global **Refresh All Data** action re-syncs every view.
- `DashboardPanel` builds its UI through one shared `buildUI()` used by both the
  constructor and `refreshUI()`, so refresh can never drop components.

---

## Getting Started

### Prerequisites
- JDK 17 or newer (JDK 27 used for development and packaging).
- Maven 3.6+ (or the Maven bundled with IntelliJ IDEA).
- Windows 10/11 for the native packaging step.

### Run from IntelliJ IDEA
1. Open the project folder.
2. Let IntelliJ import the Maven project (click the reload icon if prompted).
3. Run `MainApp`.
4. Sign in with a default account (see below).

### Run from the command line
```bash
mvn clean package
java -jar target/pharmacy-system-1.0-jar-with-dependencies.jar
```

---

## Building a Runnable JAR

`mvn package` produces two artifacts in `target/`:

| File | Purpose |
|---|---|
| `pharmacy-system-1.0.jar` | Thin jar (project classes only) |
| `pharmacy-system-1.0-jar-with-dependencies.jar` | **Runnable fat jar** (includes FlatLaf) |

Always run the `-jar-with-dependencies` file. The thin jar will fail with
`NoClassDefFoundError` for FlatLaf unless you supply it on the classpath manually.

---

## Building the Native Windows App

**Close any running MediStock window first** — a running executable locks files
and will corrupt the rebuild.

PowerShell, from the project root:

```powershell
# 1. Build the fat jar (Maven tool window -> Lifecycle -> package, or mvn package)

# 2. Stage it
New-Item -ItemType Directory -Force dist | Out-Null
Copy-Item target\pharmacy-system-1.0-jar-with-dependencies.jar dist\ -Force

# 3. Remove the previous app-image
Remove-Item -Recurse -Force dist-out\MediStock -ErrorAction SilentlyContinue

# 4. Package a self-contained app (bundles its own Java runtime)
jpackage --input dist --name MediStock `
         --main-jar pharmacy-system-1.0-jar-with-dependencies.jar `
         --main-class MainApp --type app-image --dest dist-out

# 5. Launch
dist-out\MediStock\MediStock.exe
```

The resulting `dist-out\MediStock\` folder is fully self-contained: zip it and any
Windows machine can run `MediStock.exe` **without installing Java**.

> A proper `.msi` installer (Start-menu shortcut, Add/Remove Programs) additionally
> requires the WiX Toolset; the app-image above is sufficient for distribution and demo.

---

## Data Storage

All data lives in `%USERPROFILE%\MediStockData\` (i.e. `user.home/MediStockData`),
independent of the working directory:

| File | Columns |
|---|---|
| `stock.csv` | `medicineName,batchNumber,quantity,expiryDate` |
| `transactions.csv` | `TransactionID,MedicineName,BatchNumber,Quantity,Timestamp` |
| `users.csv` | `username,passwordHash,role` |

Dates use ISO-8601 (`YYYY-MM-DD`); timestamps use ISO-8601 local date-time.
Backups are zips containing exactly these three files.

---

## Roles & Default Accounts

| Role | View / search | Dispense | Add / edit / delete | Export | Backup / restore |
|---|---|---|---|---|---|
| Pharmacist | yes | yes | no | no | no |
| Manager | yes | yes | yes | yes | yes |

Default accounts created on first run:

| Username | Password | Role |
|---|---|---|
| `manager` | `manager123` | Manager |
| `pharmacist` | `pharma123` | Pharmacist |

**Change these before any real-world use.** Privileged buttons are disabled for
Pharmacists *and* every privileged action re-checks the role at execution time.

---

## Usage Guide

- **Sign in** at launch; Cancel exits without touching data.
- **Dashboard**: read the banner, cards and charts; scroll if the window is short.
- **Stock Inventory**: type in the search box to filter live; click headers to sort;
  double-click a row (or select + *Edit Selected*) to edit; *Add Batch* / *Delete
  Selected* are Manager-only.
- **Dispense**: pick a medicine, enter a quantity, click **Preview** to inspect the
  FEFO allocation, then **Dispense** to commit.
- **Expiry Alerts**: review expired / critical / warning batches.
- **History**: click **Refresh** after dispensing; **Export to CSV** to save a report.
- **Sidebar**: *Refresh All Data*, *Dark/Light Mode*, *Backup Data*, *Restore Data*.
- Closing the window saves all data automatically.

---

## Business Rules

| Rule | Value |
|---|---|
| Expiry band — Safe | >= 90 days remaining |
| Expiry band — Warning | 30–89 days remaining |
| Expiry band — Critical | 1–29 days remaining |
| Expiry band — Expired | expiry date before today |
| Low stock threshold | quantity < 10 units |
| Dispensing order | FEFO (earliest expiry first), expired batches skipped |
| Partial dispense | allowed with an explicit shortfall warning |
| Batch numbers | unique, case-insensitive; immutable after creation |

---

## Security Notes

- Passwords are SHA-256 hashed; `users.csv` contains no plaintext credentials.
- Role checks are enforced in the action layer, not only in the UI.
- Restore accepts only the three known filenames from a backup zip (zip-slip safe).
- All data is local; the application makes no network calls.
- Known limitation: SHA-256 without per-user salt is acceptable for a coursework
  threat model but should be replaced with a salted KDF (e.g. PBKDF2/bcrypt) for production.

---

## Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| `Could not find or load main class MainApp` from a jar | Empty jar (Maven found no sources) | Ensure `pom.xml` has `<sourceDirectory>src</sourceDirectory>`, rebuild |
| `unable to access jarfile` | Wrong working directory or filename | `cd` to the folder containing the jar, or prefix `target\`; use the exact name from `dir` |
| Jar under ~1 MB and crashes on launch | FlatLaf not bundled | Run the `-jar-with-dependencies` jar, not the thin jar |
| `jpackage: Application destination directory ... already exists` | Previous app-image not deleted (often because the app was running) | Close MediStock, `Remove-Item -Recurse -Force dist-out\MediStock`, re-run jpackage |
| `Error opening ... MediStock.cfg: No such file` | Half-deleted app-image from a locked rebuild | Same as above: kill process, delete folder, repackage |
| App shows empty data when launched from a new location | (Historic) relative-path storage | Fixed: data is pinned to `~/MediStockData`; verify the folder contains your CSVs |
| A literal `%USERPROFILE%` folder appears in the project | cmd-style variable used in PowerShell | Use `$env:USERPROFILE` in PowerShell; delete the stray folder |
| Red `artifactId`/`version` in `pom.xml` | Plugin not yet downloaded / IDE not reloaded | Click the Maven reload icon and wait for the download |

---

## Limitations & Future Work

- Single-site only; no multi-branch synchronisation.
- CSV persistence (adequate for one user; a embedded DB such as SQLite would add
  concurrency and query power).
- No change-password UI yet; defaults must be edited via `users.csv` re-provisioning.
- Theme choice is not persisted across launches.
- No barcode scanning, supplier ordering, or POS billing.
- Future: salted password KDF, per-medicine reorder levels, PDF reports,
  WiX-based `.msi` installer, JUnit test suite.

---

## Academic Disclaimer

This is a university coursework project demonstrating object-oriented design,
event-driven GUI programming, file persistence, and basic access control.
It is **not** a certified medical or pharmaceutical product and must not be used
for real clinical dispensing without independent validation and regulatory review.

---

## Author
Anthonia Araba Adams | Computer Science and Engineering Student | University of Mines and Technology 
End of Semester Project — Pharmacy Stock & Expiry Tracker (MediStock), v1.0.