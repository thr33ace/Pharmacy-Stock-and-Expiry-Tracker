# MediStock — Pharmacy Stock & Expiry Management

A desktop inventory and expiry-control system for small community pharmacies.
MediStock tracks stock at **batch level**, enforces **First-Expiry-First-Out (FEFO)**
dispensing, surfaces expiry and low-stock alerts, keeps a persistent audit trail,
and ships as a **native Windows executable** with a bundled Java runtime.

Built with Java Swing + FlatLaf, Maven, and file-based persistence. No server,
no internet connection, and no database installation required.

**Version 1.1** — refined clinical UI, change-password flow, animated analytics,
toast feedback with undo, and hardened persistence.

---

## Features

### Inventory
- Batch-level CRUD: add, edit (button or double-click a row), delete with confirmation.
- Duplicate batch-number rejection (case-insensitive); batch numbers immutable after creation.
- Live search across all columns; click headers to sort; zebra-striped rows.
- Soft colour-coded status pills: `Safe`, `Warning`, `Critical`, `Expired`.
- **Undo** after deleting a batch, via a toast action.

### Dispensing
- Medicine dropdown populated from current stock, with a live availability hint
  (usable units, batch count, earliest expiry).
- Quantity stepper; **FEFO preview** shows exactly which batches will be consumed
  and how many units from each, plus a shortfall warning, before anything is deducted.
- Expired and empty batches are never dispensed.
- Every consumed batch is recorded as its own transaction with the real quantity;
  all views refresh automatically after a dispense.

### Monitoring & Analytics
- Dashboard action banner (expired / critical / low-stock counts).
- Four statistic cards with count-up animation.
- Custom-painted **animated donut chart** of expiry-status distribution with centre
  total and percentage legend (pure `Graphics2D`, no chart library).
- Custom-painted **animated bar chart** of units dispensed over the last six months,
  with hover tooltips and an explicit empty-state message.
- Dedicated Expiry Alerts panel grouped by urgency with count chips and days-left labels.

### Audit & Reporting
- Transaction history with stable unique IDs and timestamps that survive restarts.
- Live search/filter and sorting on the history table.
- One-click **CSV export** via a Save dialog (Manager only).

### Security & Accounts
- Sign-in with two roles: **Manager** and **Pharmacist** (role-based access control,
  re-checked at execution time, not only in the UI).
- Passwords stored as **SHA-256 hashes**, never plaintext.
- **Change-password dialog** for any signed-in user: verifies the current password,
  enforces policy (minimum 8 characters, at least one letter and one number),
  confirms the new password, and shows a live strength meter and requirement checks.
- First-login reminder while a default password is still in use.
- **Backup / Restore** to a timestamped `.zip` (Manager only), with an entry allowlist
  that prevents zip-slip path traversal.

### Experience
- Gradient sidebar with active-page indicator, eased hover feedback, grouped sections
  and an account card (initials avatar, username, role).
- **In-place light/dark theme switching** that preserves the current page and window state.
- Toast notifications for saves, dispenses, restores and deletions (with undo actions).
- Status bar showing the data directory and live batch/transaction counts.
- Keyboard shortcuts: **Ctrl+1…Ctrl+5** switch pages, **F5** refreshes all views.
- Custom vector icon set painted in code (no icon dependency); themed scrollbars.
- Automatic save on window close and after every mutation.

---

## Technology Stack

| Component | Choice |
| --- | --- |
| Language | Java (source/target 17) |
| GUI | Java Swing |
| Look & feel | FlatLaf 3.4 (`FlatLightLaf` / `FlatDarkLaf`) |
| Build | Maven + `maven-assembly-plugin` 3.6.0 (`jar-with-dependencies`) |
| Persistence | CSV files in the user home directory |
| Charts & icons | Custom `Graphics2D` painting (no external chart or icon dependency) |
| Packaging | `jpackage` (app-image, bundled runtime) |
| Credentials | SHA-256 via `java.security.MessageDigest` |

---

## Project Structure

```
PharmacyStockExpiryTracker/
├── src/                          # NOTE: non-standard Maven source root (see pom.xml)
│   ├── MainApp.java              # Entry point: theme, load, login, window
│   ├── MainFrame.java            # Shell: gradient sidebar, CardLayout, status bar, shortcuts
│   ├── PharmacyTheme.java        # Light/dark palettes + UIManager defaults
│   ├── UiUtil.java               # Shared UI helpers: buttons, cards, headers, chips, easing
│   ├── Icons.java                # Custom vector icon set (Graphics2D)
│   ├── Toast.java                # Fade-in/out notifications with optional action (undo)
│   ├── InventoryManager.java     # Domain logic: stock, FEFO, persistence, aggregation
│   ├── Batch.java                # Domain entity: name, batch no., qty, expiry
│   ├── Transaction.java          # Domain entity: audit record with unique ID
│   ├── CsvUtil.java              # RFC-4180-style CSV escaping/parsing
│   ├── Session.java              # Signed-in user + role
│   ├── UserManager.java          # users.csv, hashing, authentication, password change
│   ├── LoginDialog.java          # Branded sign-in dialog
│   ├── ChangePasswordDialog.java # Password change with strength meter and live validation
│   ├── BackupManager.java        # Zip backup/restore with allowlist
│   ├── DashboardPanel.java       # Banner, count-up cards, animated charts
│   ├── StockPanel.java           # Search, CRUD dialogs, status pills, undo delete
│   ├── DispensePanel.java        # Combo, availability hint, stepper, preview, dispense
│   ├── AlertsPanel.java          # Urgency-grouped expiry alerts
│   ├── HistoryPanel.java         # Audit table with search + CSV export
│   ├── PieChartPanel.java        # Animated donut chart
│   └── BarChartPanel.java        # Animated six-month bar chart with tooltips
├── pom.xml
├── dist/                         # Staging folder for jpackage input (git-ignored)
├── dist-out/                     # jpackage output (git-ignored)
└── README.md
```

> **Build note:** sources live directly in `src/`, so `pom.xml` declares
> `<sourceDirectory>src</sourceDirectory>`. Without this, Maven compiles nothing
> and produces an empty jar.

---

## Getting Started

### Prerequisites
- JDK 17 or newer.
- Maven 3.6+ **or** the Maven bundled with IntelliJ IDEA (no PATH install required).
- Windows 10/11 for the native packaging step.

### Run from IntelliJ IDEA
1. Open the project folder and let IntelliJ import the Maven project.
2. Maven tool window → `pharmacy-system → Lifecycle → package` (double-click).
3. Run `MainApp`, or from the terminal:
   `java -jar target\pharmacy-system-1.0-jar-with-dependencies.jar`
4. Sign in with a default account (see below).

### Run from the command line
```
mvn clean package
java -jar target\pharmacy-system-1.0-jar-with-dependencies.jar
```
Always run the `-jar-with-dependencies` file; the thin jar lacks FlatLaf.

### Building the Native Windows App
Close any running MediStock window first. PowerShell, from the project root
(single-line commands — safe to paste):

```
New-Item -ItemType Directory -Force dist | Out-Null
Copy-Item target\pharmacy-system-1.0-jar-with-dependencies.jar dist\ -Force
Remove-Item -Recurse -Force dist-out\MediStock -ErrorAction SilentlyContinue
jpackage --input dist --name MediStock --main-jar pharmacy-system-1.0-jar-with-dependencies.jar --main-class MainApp --type app-image --dest dist-out
.\dist-out\MediStock\MediStock.exe
```

The resulting `dist-out\MediStock\` folder is fully self-contained: zip it and any
Windows machine can run `MediStock.exe` **without installing Java**.

---

## Data Storage

All data lives in `%USERPROFILE%\MediStockData\` (i.e. `user.home/MediStockData`),
independent of the working directory:

| File | Columns |
| --- | --- |
| `stock.csv` | `medicineName,batchNumber,quantity,expiryDate` |
| `transactions.csv` | `TransactionID,MedicineName,BatchNumber,Quantity,Timestamp` |
| `users.csv` | `username,passwordHash,role` |

Dates use ISO-8601 (`YYYY-MM-DD`); timestamps use ISO-8601 local date-time.
Fields containing commas or quotes are escaped per RFC-4180.
On first run, legacy CSVs found in the working directory are migrated into
`MediStockData` automatically (never overwriting newer files).
Backups are zips containing exactly these three files.

---

## Roles & Default Accounts

| Action | Pharmacist | Manager |
| --- | --- | --- |
| View / search | yes | yes |
| Dispense | yes | yes |
| Add / edit / delete batches | no | yes |
| Export history | no | yes |
| Backup / restore | no | yes |
| Change own password | yes | yes |

Default accounts created on first run:

| Username | Password | Role |
| --- | --- | --- |
| `manager` | `manager123` | Manager |
| `pharmacist` | `pharma123` | Pharmacist |

The app reminds you to change a default password at sign-in; use the sidebar's
**Change password** action. Change these before any real-world use.

---

## Business Rules

| Rule | Value |
| --- | --- |
| Expiry band — Safe | >= 90 days remaining |
| Expiry band — Warning | 30–89 days remaining |
| Expiry band — Critical | 1–29 days remaining |
| Expiry band — Expired | expiry date before today |
| Low stock threshold | quantity < 10 units |
| Dispensing order | FEFO (earliest expiry first), expired batches skipped |
| Partial dispense | allowed with an explicit shortfall warning |
| Batch numbers | unique, case-insensitive; immutable after creation |
| Password policy | >= 8 characters, at least one letter and one number |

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
| --- | --- | --- |
| `mvn` not recognized in terminal | Maven not on PATH | Use IntelliJ's Maven tool window → Lifecycle → package |
| `Could not find or load main class MainApp` | Empty jar (Maven found no sources) | Ensure `pom.xml` has `<sourceDirectory>src</sourceDirectory>`, rebuild |
| `NoClassDefFoundError` for FlatLaf | Thin jar launched | Run the `-jar-with-dependencies` jar |
| `jpackage: destination directory already exists` | Previous app-image not deleted (app was running) | Close MediStock, re-run the `Remove-Item` line, repackage |
| Mangled PowerShell errors after pasting | Backtick line-continuations broken by paste | Use the single-line commands above |
| App shows empty data after moving locations | Legacy relative-path storage | Fixed in v1.1: data pinned to `~/MediStockData`; legacy files migrated on first run |
| A literal `%USERPROFILE%` folder appears | cmd-style variable used in PowerShell | Use `$env:USERPROFILE` in PowerShell |

---

## Limitations & Future Work

- Single-site only; no multi-branch synchronisation.
- CSV persistence (adequate for one user; an embedded DB such as SQLite would add
  concurrency and query power).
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
End of Semester Project — Pharmacy Stock & Expiry Tracker (MediStock), v1.1.