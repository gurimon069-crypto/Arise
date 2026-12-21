# SYSTEM: ARISE (Focus & Life-Leveling System App)

Pure **Kotlin + Jetpack Compose + Material 3 foundation + custom Canvas** native Android app engineered specifically for **Termux + GitHub Actions CI** (zero Android Studio required, zero third-party chart libraries, zero KSP/Room annotation processors).

## Features Included
- **6 Core Attributes:** `[INT]`, `[VIT]`, `[DIS]`, `[FOC]`, `[CRE]`, `[SOC]` with independent levels, XP bars, weekly deltas, and trend arrows (`↑` / `↓` / `▸`).
- **Balanced Rank Progression:** `E-RANK ▸ INITIATE` → `D` → `C` → `B` → `A` → `S` → `SS` → `MONARCH`, scaling on Total XP + Active Streak + Study×Life balance.
- **6 Dedicated Holographic Windows:**
  1. `[STATUS]` — Hero Status Card, tappable Hex Rank Crest, Global Multiplier badge, 6-Stat grid, Crimson `[WARNING]`, Amber `[DAILY QUEST]`, Quick-Launch bar.
  2. `[STUDY HUB]` — Focus Timer (Pomodoro / Deep Work / Stopwatch + Fullscreen Mode), Subject Mastery, Recall Vault flashcards (`AGAIN` / `HARD` / `GOOD` / `EASY`).
  3. `[DAILY LIFE]` — 5-Step Energy Check-In, Morning / Afternoon / Night routines with scanline sweep completion, Habits Matrix, Life Quests.
  4. `[GROWTH & ANALYTICS]` — Native Canvas 6-Stat Radar Chart, Trend Bars (`7D` / `30D` / `90D` / `ALL`), Consistency Heatmap Calendar, `[IMPROVEMENT AREAS]` diagnostic with one-tap Recovery Quests, Multiplier Breakdown table.
  5. `[QUESTS]` — Filterable Quest Board (`E`–`S` ranks), Quest Creator, `[SYSTEM ACHIEVEMENTS]` modal, `[SKILL & GROWTH TREE]` constellation canvas modal.
  6. `[SYSTEM]` — Live HUD customization (`BLUE`, `MONARCH`, `AMBER`, `CRIMSON`, `SLATE`), `TEXT GLOW`, `CARD GLOW`, `CARD OPACITY`, `GLITCH LEVEL`, `ANIM SPEED`, Particles, Compact Mode, Haptics, JSON Backup Import/Export, 2-step Reset, and collapsible `[HOW TO]` manual.
- **7-Layer `SystemWindowBlueprint`:** Strict `0dp` sharp corners, 2D elliptical radial blooms, obsidian-sapphire void glass, 6-segment asymmetric glitch side rails, 8-facet counter-flowing plasma rails, distressed hairline + L-brackets.
- **Unified `SystemOverlayBox`:** In-window scrim host with exit-latch blade open/close animation and Android `BackHandler`.

## Build via Termux + GitHub Actions
1. Unzip into Termux:
   ```bash
   unzip SystemArise_App.zip -d SystemArise && cd SystemArise
   ```
2. Push to a new GitHub repository:
   ```bash
   git init && git add . && git commit -m "Initial System: Arise app"
   git branch -M main
   git remote add origin https://github.com/<YOU>/<REPO>.git
   git push -u origin main
   ```
3. Open **GitHub → Actions → Build SystemArise APK** and download the `SystemArise-debug-apk` artifact.
4. *(Optional Signed Release)* Add repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. The workflow automatically builds and uploads a signed release APK.
