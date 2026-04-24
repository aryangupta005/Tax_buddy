# TaxMate — Bills & Compliance Assistant

An Android app that helps users:

1. Remember tax / compliance deadlines (ITR, GST, Advance Tax, TDS)
2. Store bills & expenses safely for tax filing

Think of it as a **pre-CA filing helper**.

> Built for the MAD (Mobile Application Development) project by **Akshita Sehrawat (01601012025)**.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: XML layouts + Material Components
- **Storage**: SQLite (`SQLiteOpenHelper`)
- **Min SDK**: 26 (Android 8.0)  |  **Target SDK**: 34
- **Build tool**: Gradle 8.2, Android Gradle Plugin 8.2.0, Kotlin 1.9.22

---

## Feature Split (Equal — 4 sections)

| # | Section              | Work                                                                | Status |
|---|----------------------|---------------------------------------------------------------------|--------|
| 1 | Splash + Navigation  | Splash UI, "Get Started" button, navigation to Home                 | Done   |
| 2 | Home Dashboard       | UI layout, Add / View / Deadlines buttons, summary cards            | Done   |
| 3 | Add Bill             | Amount / Category / Date / Notes inputs, Save, SQLite persistence   | Done   |
| 4 | Bills List + Deadlines | List with delete, pre-loaded deadlines, Filed / Pending toggle    | Done   |

---

## Project Structure

```
tax_buddy/
├── build.gradle              # root build
├── settings.gradle
├── gradle.properties
└── app/
    ├── build.gradle          # app build (Kotlin plugin)
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/akshita/taxmate/
        │   ├── SplashActivity.kt            # Section 1
        │   ├── HomeActivity.kt              # Section 2
        │   ├── AddBillActivity.kt           # Section 3
        │   ├── BillsListActivity.kt         # Section 4 (A)
        │   ├── DeadlinesActivity.kt         # Section 4 (B)
        │   ├── db/DatabaseHelper.kt         # SQLite
        │   ├── models/Bill.kt
        │   ├── models/Deadline.kt
        │   └── adapters/
        │       ├── BillAdapter.kt
        │       └── DeadlineAdapter.kt
        └── res/
            ├── layout/       # activity_*.xml, item_*.xml, toolbar_green.xml
            ├── drawable/     # vectors, shape backgrounds, splash gradient
            ├── mipmap-anydpi-v26/  # adaptive launcher icons
            └── values/       # colors.xml, strings.xml, themes.xml, arrays.xml
```

---

## How to Run

1. Open Android Studio (Hedgehog / Iguana or newer).
2. **File → Open** and pick the `tax_buddy` folder.
3. Let Gradle sync (it will download AGP 8.2, Kotlin 1.9.22, and Material).
4. Plug in a device or start an emulator (API 26+).
5. Click ▶ **Run**.

---

## Navigation Flow

```
SplashActivity
      │  (Get Started)
      ▼
HomeActivity ──┬─► AddBillActivity
               ├─► BillsListActivity
               └─► DeadlinesActivity
```

---

## Screens

- **Splash** — app name / logo, "Get Started" button.
- **Home Dashboard** — greeting, tax-ready status pill, upcoming deadline, bill count + total this month, quick actions.
- **Add Bill** — amount, category spinner (Medical / Rent / Education / Business / Travel / Utilities / Other), date picker, notes, Save.
- **Bills List** — reverse-chronological list of saved bills. Long-press a bill to delete.
- **Deadlines** — pre-loaded ITR, GST, Advance Tax (Q1–Q3) and TDS deadlines; tap **Mark as Filed** / **Mark as Pending** to toggle status.

---

## Database

`taxmate.db` contains two tables:

- `bills (id, amount, category, date, notes)`
- `deadlines (id, name, description, date, filed)`

The deadlines table is seeded on first launch with the standard Indian compliance dates for the current year.
