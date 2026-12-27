<p align="center">
  <img src="store_assets/play_store_icon_512.png" width="110" alt="MoyTun Icon" />
</p>

<h1 align="center">MoyTun</h1>

<p align="center">
  <b>100% offline Android study app for Tunisian high school students (1ère – 4ème Bac)</b><br />
  FR • EN • العربية (RTL) &nbsp;|&nbsp; Light / Dark / System Theme &nbsp;|&nbsp; Zero Ads &nbsp;|&nbsp; Zero Internet Required
</p>

<p align="center">
  <img src="store_assets/play_store_feature_graphic_1024x500.png" width="100%" alt="MoyTun Banner" />
</p>

## Download

Go to the **[Releases](https://github.com/ahmedrekik000-ux/MoyTun/releases/latest)** page on this repository, download the latest `.apk` file, and install it on any Android 7.0+ phone.

## Features

- **Moyennes (Grade Calculator):** Official Tunisian coefficients for **1ère** (Tronc Commun), **2ème** (5 sections), **3ème** (7 sections), and **4ème Bac** (7 sections). Supports `DC + 2×DS`, `TP/Oral + DC + 2×DS`, and `Direct` modes, Target Synthèse (`10` / `14`), Sport exemption, optional subject bonus (`> 10`), annual average `(T1 + 2×T2 + 2×T3) ÷ 5`, Bac Simulator, and saved history with notes.
- **Programme (Yearly School Program):** Trimester-by-trimester progression (T1 / T2 / T3) for every year and section, with revision checkboxes, progress bars, and a short summary paragraph for every lesson in the lesson's own language (Arabic / English / French).
- **Calendrier (Tunisian School Calendar):** Official 2026–2027 Ministry vacation dates, fixed national holidays, approximate lunar/Islamic holidays, and automatic display of scheduled classes for the selected day.
- **Emploi (Weekly Timetable + AR/FR OCR):** Fast 1-tap adding (subject, duration `1h/1h30/2h`, start time, room, *Add & next* skipping lunch), edit/copy/delete, plus on-device Tesseract OCR (`ara` + `fra`) with Tunisian RTL grid detection and 1-tap subject picking.

## Screenshots

<p align="center">
  <img src="store_assets/screenshot_1_moyennes.jpg" width="30%" alt="Moyennes" />
  <img src="store_assets/screenshot_2_programme.jpg" width="30%" alt="Programme" />
  <img src="store_assets/screenshot_3_emploi_ocr.jpg" width="30%" alt="Emploi OCR" />
</p>

## Tech Stack

- **Kotlin 2.0**, **Jetpack Compose**, **Material 3** (`minSdk 24`, `targetSdk 34`)
- **Offline Storage:** Local `SharedPreferences` (JSON) — no internet permissions
- **On-device OCR:** `tesseract4android:4.9.0` with bundled `ara.traineddata` & `fra.traineddata`
