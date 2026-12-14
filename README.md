# My Budget — Android project

This is a fresh Android Studio / GitHub Actions project for the offline-first My Budget app.

## Included
- Android WebView dashboard with the dark charcoal / orange-gradient visual direction.
- Native Android home-screen widget (`AppWidgetProvider`) with balance, budget warning, recent transactions, and an **Add Expense** action.
- Native quick-entry screen launched by the widget. Saving an expense updates the shared local state and refreshes the widget.
- Local-only persistence using Android SharedPreferences. No account, server, or network permission is used.
- GitHub Actions workflow at `.github/workflows/build.yml`.

## Build with GitHub Actions
1. Upload the entire contents of this folder to the root of a GitHub repository (keep hidden `.github` folder).
2. Open **Actions**. The workflow runs on pushes to `main` and can also be started manually.
3. Download the `MyBudget-Debug-APK` artifact from a successful workflow run.

The workflow installs Gradle 8.9 and uses JDK 17. Android Gradle Plugin 8.7.3 is configured to use Gradle 8.9.

## Build locally
Open this folder in Android Studio with JDK 17 and Android SDK Platform 35 installed, then build the `app` debug variant.

## Important
This is a debug build intended for testing. Before public release, test on physical devices (especially widget resize / launcher behavior), review accessibility, and create a signed release build. The widget's Add Expense action opens a native quick-entry screen because Android home-screen widgets cannot safely host a full editable form.
