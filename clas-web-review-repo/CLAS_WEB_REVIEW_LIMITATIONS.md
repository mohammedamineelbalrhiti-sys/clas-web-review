# CLAS — Web Review Limitations & Platform Differences

This document transparently lists every difference between the native Android application and the browser-based review prototype (`web-review/`).

## 1. Platform & Technical Differences

- **No Android Runtime / Material Ripple Engine:** Jetpack Compose's native touch ripples, predictive back gesture animations, and `enableEdgeToEdge()` system bar transparency are approximated using CSS hover/active transitions, sticky navigation chrome, and viewport safe-area padding (`env(safe-area-inset-*)`).
- **Storage Backend (`localStorage` vs DataStore / Memory):** On Android, preferences are persisted with Jetpack `DataStore` and cycle logs live in-memory inside `ClasMainViewModel`. The web prototype uses browser `localStorage` so review sessions persist across reloads on the same browser.
- **No Native Back Stack / Hardware Back Button:** The web prototype uses an internal React route stack (`routeStack` + top-bar back button). It does not bind Android's hardware back gesture or write deep URL paths per screen (though `vercel.json` is included for clean SPA hosting).
- **Icons:** Native Material Symbols (`Icons.Rounded.*` / `Icons.Outlined.*`) are mapped to visually equivalent `lucide-react` vector icons so the bundle stays crisp and dependency-free offline.

## 2. Simulated or Non-Connected Features

- **No Real Health Database / Cloud Sync:** Matching the Android app, there is no backend database, user authentication, or cloud synchronization. All records are synthetic local demo data ported from `SeededCycleRepository.kt`.
- **No Payment / Billing Integration:** The **CLAS Plus** subscription screen is a visual preview only—selecting a plan updates local state and shows a toast, with no Google Play Billing or Stripe connection.
- **No Real Push Notifications / Alarms:** The gentle reminders toggle in **Privacy** only saves the preference flag; no browser notifications or Android `WorkManager` / `AlarmManager` schedules are created.
- **No Real Export / Share Sheet:** The share icon in **Statistics & Reports** opens a local summary preview dialog, matching the Android app's `AlertDialog`.
- **No Firebase AI Logic / Live Gemini Assistant:** In an earlier turn, Firebase setup was declined and the Firebase AI Logic / App Check files (`AppCheckHelper.kt`, `ClasAiViewModel.kt`, `AiChatScreen.kt`) were removed from the Android project. Accordingly, no mock chatbot or fake AI responses are included in this web review prototype.

## 3. Medical & Wellness Disclaimer

All cycle projections, fertile window calculations, ovulation dates, insights, and pregnancy summaries are **for educational and UI review purposes only**. They are not medical advice, diagnoses, or contraception.

## 4. Deployment & External Verification Note

- This container environment can build and verify the TypeScript/Vite bundle locally, **not** deploy directly to Vercel or test a live public URL in an incognito browser.
- Follow the Vercel steps in `CLAS_WEB_REVIEW_README.md` to generate a public HTTPS URL that external reviewers (including ChatGPT) can open without Google authentication.
