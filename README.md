# SubTracker - Subscription Tracker Android App

A modern Android app built with **Kotlin + Jetpack Compose** to help users track
all their recurring subscriptions in one place.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Database**: Room
- **Background Tasks**: WorkManager
- **Preferences**: DataStore
- **Navigation**: Navigation Compose

## Features
- Dashboard with spending summary, upcoming bills, category breakdown
- Add/edit subscriptions (name, cost, currency, billing cycle, category, due date)
- Calendar view of upcoming charges
- 50+ currency support
- Push notifications 3 days before bills (WorkManager)
- CSV export for budgeting
- Free tier (3 subs) / Pro tier (unlimited + notifications + export)
- 7-day free trial for Pro

## Building
Open in Android Studio and sync Gradle. Run on an emulator or device.

```bash
./gradlew assembleDebug
```

## Project Structure
```
app/src/main/java/com/subtracker/app/
├── MainActivity.kt
├── SubTrackerApp.kt
├── data/
│   ├── db/         (Room database, DAO, entity)
│   ├── model/      (Domain models)
│   └── repository/ (Repository pattern)
├── ui/
│   ├── theme/      (Colors, typography, Material theme)
│   ├── screens/    (Dashboard, List, Calendar, AddEdit, Settings)
│   ├── components/ (StatsCard, SubscriptionCard, UpgradeDialog)
│   └── navigation/ (NavGraph with bottom bar)
├── viewmodel/      (SubscriptionViewModel with DataStore)
├── worker/         (NotificationWorker via WorkManager)
└── util/           (CurrencyUtil, CsvExporter, NotificationHelper)
```
