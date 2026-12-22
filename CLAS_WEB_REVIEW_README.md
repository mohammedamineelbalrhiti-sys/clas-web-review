# CLAS — Web Review Prototype

An interactive React + TypeScript + CSS browser-based review environment reproducing the current native Android **CLAS** application (`app/src/main/java/com/example/`) without modifying the Android project.

## Directory Structure

```text
web-review/
├── index.html                  # RTL Arabic shell
├── package.json                # React 18, TypeScript, Vite, lucide-react
├── tsconfig.json               # Strict TypeScript config
├── vite.config.ts              # Vite build config
├── vercel.json                 # SPA rewrite configuration for Vercel
├── public/
│   ├── assets/                 # Copied verbatim from app/src/main/res/drawable/
│   │   ├── clas_icon_fg.png
│   │   ├── img_article_cycle.jpg
│   │   ├── img_learn_hero.jpg
│   │   ├── img_pregnancy_bloom.jpg
│   │   └── img_profile_avatar.jpg
│   └── fonts/                  # Copied verbatim from app/src/main/res/font/
│       ├── amiri.ttf
│       └── tajawal.ttf
└── src/
    ├── main.tsx
    ├── App.tsx                 # Route stack, ViewModel-equivalent state, toast & persistence
    ├── styles/
    │   ├── tokens.css          # Exact hex palette (Light/Dark), typography, radii
    │   └── global.css          # Responsive RTL layout, NavigationBar/Rail, M3 components
    ├── data/
    │   ├── models.ts           # Port of ClasModels.kt
    │   ├── seededRepository.ts # Port of SeededCycleRepository.kt
    │   └── storage.ts          # localStorage wrapper for prototype durability
    ├── components/
    │   ├── ClasComponents.tsx  # Cards, TopBar, Buttons, Switches, Dialogs, Disclaimers
    │   ├── CycleProgressRing.tsx # SVG port of Jetpack Compose Canvas CycleProgressRing
    │   └── NavigationChrome.tsx  # Responsive BottomNavigationBar (<600px) & NavigationRail (>=600px)
    └── screens/
        ├── TodayScreen.tsx
        ├── CalendarScreen.tsx
        ├── LogScreen.tsx
        ├── LearnScreen.tsx     # LearnScreen + ArticleDetailScreen
        ├── ProfileScreens.tsx  # ProfileScreen + PrivacyScreen + SubscriptionScreen
        └── WellnessSubScreens.tsx # Fertility + Insights + Statistics + Pregnancy
```

## Local Run Instructions

1. Open a terminal inside the `web-review` directory:
   ```bash
   cd web-review
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run dev
   ```
   Open the local URL printed in the terminal (default: `http://localhost:5173`).
4. Build and preview the production bundle:
   ```bash
   npm run build
   npm run preview
   ```

## Deploy Publicly on Vercel (Simplest Method)

1. Push this repository (including `web-review/`) to GitHub (or upload `web-review/` as its own repository).
2. Go to [vercel.com/new](https://vercel.com/new) and import the repository.
3. Configure the project:
   - **Root Directory:** `web-review`
   - **Framework Preset:** `Vite`
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
4. Click **Deploy**.
5. Vercel will generate a public HTTPS URL (e.g., `https://clas-web-review.vercel.app`) accessible directly in any browser without Google authentication.

Alternatively, using the Vercel CLI from inside `web-review/`:
```bash
npx vercel --prod
```

## Prototype Data Notice

- All sample cycle records, wellness metrics, insights, and articles are **synthetic local demo data** ported directly from `SeededCycleRepository.kt`.
- Changes you make (daily logs, bookmarks, theme, pregnancy mode/week, milestones, reminders, selected subscription preview plan) are persisted in browser `localStorage` only.
- To test empty states or reset data, go to **حسابي (Profile) → الخصوصية وإدارة البيانات (Privacy)**.
