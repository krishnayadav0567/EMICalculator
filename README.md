# EMI Calculator — Loan Manager & Financial Planner

A premium, **fully offline** Android EMI calculator and loan management app built with
Kotlin, Jetpack Compose, Material 3, and Clean Architecture (MVVM + Hilt).

## Features

- **EMI Calculator** — 6 loan types (Home, Property, Car, Personal, Education, Business)
  and 4 modes (Monthly EMI, Loan Amount, Interest Rate, Loan Tenure)
- **Amortization Schedule** — month-wise breakdown with search, jump-to-month, CSV export
- **Part Payment Analysis** — interest saved, months reduced, new tenure/EMI
- **Loan Comparison** — side-by-side with winner card
- **My Loans** — save, track, mark-paid, payment history, progress
- **History** — every calculation, searchable + clearable
- **EMI Reminders** — WorkManager notifications (monthly/weekly/custom)
- **PDF Export** — premium report with donut chart (offline, no server)
- **Backup & Restore** — local JSON export/import
- **AdMob** — banner + interstitial + rewarded, Remote Config controlled
- **Firebase Analytics** — calculations, loans, reminders, exports, ad clicks
- **Premium** — one-time "remove ads" unlock
- **Dark/Light theme** + 6 currencies (INR, USD, EUR, GBP, AED, SAR)

## Architecture

```
presentation/  → Compose UI + ViewModels (MVVM)
domain/        → Use cases + models (pure Kotlin, unit-tested)
data/          → Room + repositories + PDF/backup/remote
core/          → DI (Hilt), theme, analytics, utilities
```

### Centralized theme (single source of truth)

All colors live in **one file**: `core/theme/Color.kt` → `AppPalette` object.
Both Dark and Light `ColorScheme`s are derived from it. Change a color once and
the whole app updates. Shapes (`24dp` cards, `20dp` buttons) and typography are
centralized the same way in `Shape.kt` and `Type.kt`.

## EMI Formula

```
EMI = P × R × (1+R)^N / ((1+R)^N − 1)
```
`P` = principal, `R` = monthly rate (annual/12/100), `N` = months.

Rate is solved via bisection; tenure via logarithms; amount via direct algebra.
All in `domain/usecase/LoanMath.kt` (pure Kotlin, fully unit-tested).

## Build

1. Open in Android Studio (or run `./gradlew assembleDebug`).
2. Requires JDK 17 and Android SDK 35.

## Before release — replace these placeholders

| Item | Location |
|---|---|
| AdMob App ID | `AndroidManifest.xml` (meta-data) |
| AdMob unit IDs | `data/remote/AdConfig.kt` (currently Google **test** IDs) |
| Firebase config | `app/google-services.json` (currently a placeholder) |
| App icon / branding | `res/drawable/ic_launcher_foreground.xml` |

## Tests

```
./gradlew test
```
`LoanMathTest` validates the EMI formula, amortization invariants, and the
inverse amount/tenure/rate solvers.
