<div align="center">

<img src="docs/assets/ponjika-icon.png" alt="Ponjika App Icon" width="120" height="120" />

<h1>Ponjika &bull; পঞ্জিকা</h1>

<p>
  <strong>Offline-first Bengali Calendar, Sanatan Hindu Panchang &amp; Astronomical Ephemeris for Android</strong><br/>
  Built with Kotlin, Jetpack Compose &amp; Material 3 under the <em>Frosted Sage &amp; Luminous Emerald</em> design system.
</p>

<p>
  <a href="https://github.com/CodeByArnob/Ponjika/releases/latest">
    <img src="https://img.shields.io/badge/Release-v1.0.1-128250?style=for-the-badge&logo=android&logoColor=white" alt="Release v1.0.1" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-0F5C3A?style=for-the-badge" alt="Min SDK 24" />
  <img src="https://img.shields.io/badge/100%25%20Offline-Zero%20Ads%20%26%20Trackers-E59F2D?style=for-the-badge" alt="100% Offline" />
</p>

<p>
  <a href="#-screenshots">Screenshots</a> &bull;
  <a href="#-core-features">Core Features</a> &bull;
  <a href="#-architecture--tech-stack">Architecture</a> &bull;
  <a href="#-astronomical-ephemeris--methodology">Methodology</a> &bull;
  <a href="#-build--run">Build &amp; Run</a> &bull;
  <a href="https://github.com/CodeByArnob/Ponjika/releases/latest">Download APK</a>
</p>

</div>

---

## 📱 Screenshots

All screenshots below are captured directly from production release builds running on Android (Pixel 7).

### Core Experience (Dark &amp; Light Themes)

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/screenshots/dashboard-dark.png" alt="Dashboard Dark Mode" width="200" /><br/>
      <sub><strong>এক নজরে (Dark Mode)</strong><br/>Live Celestial Arc &amp; Tithi</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/dashboard-light.png" alt="Dashboard Light Mode" width="200" /><br/>
      <sub><strong>এক নজরে (Light Mode)</strong><br/>Frosted Sage High-Contrast</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/bengali-calendar.png" alt="Bengali Calendar" width="200" /><br/>
      <sub><strong>বাংলা ক্যালেন্ডার</strong><br/>Synced Dual-Date Grid</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/gregorian-converter.png" alt="Gregorian Calendar & Converter" width="200" /><br/>
      <sub><strong>ইংরেজী ও রূপান্তর</strong><br/>Bidirectional Date Converter</sub>
    </td>
  </tr>
</table>

### Panchang Details, Utilities &amp; Onboarding

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/screenshots/panchang-sheet.png" alt="Panchang Detail Sheet" width="200" /><br/>
      <sub><strong>দৈনিক পঞ্জিকা বিবরণ</strong><br/>Muhurta, Rahu Kalam &amp; Notes</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/utilities-directory.png" alt="Utilities Directory" width="200" /><br/>
      <sub><strong>বিবিধ সেবা ও সরঞ্জাম</strong><br/>Festivals, Holidays, Japa &amp; More</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/onboarding-guide.png" alt="In-App Onboarding" width="200" /><br/>
      <sub><strong>অনবোর্ডিং টিউটোরিয়াল</strong><br/>4-Step Interactive Walkthrough</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/screenshots/settings.png" alt="Settings & Backup" width="200" /><br/>
      <sub><strong>সেটিংস ও ব্যাকআপ</strong><br/>Offline JSON Export &amp; Restore</sub>
    </td>
  </tr>
</table>

---

## ✨ Core Features

- **এক নজরে (Dashboard):**
  - Six-season atmospheric `Canvas` backdrops (গ্রীষ্ম, বর্ষা, শরৎ, হেমন্ত, শীত, বসন্ত) with adaptive animation quality and reduced-motion accessibility.
  - Today's **Bangladesh Revised Civil Date (Bangla Academy 2019)** and **Traditional Sanatan Solar Date**, Gregorian date, Tithi, Nakshatra, and real-time Lunar Phase.
  - Animated **Sun &amp; Moon Trajectory Arc** with Sunrise, Sunset, Moonrise, and Moonset times computed for Bangladesh Standard Time (BST, UTC+6) or your selected city/GPS coordinates.
  - Quick date switcher (`গতকাল` / `আজ` / `আগামীকাল` / `পরশু`), Next Ekadashi countdown with Smarta &amp; Vaishnava Parana windows, upcoming festivals, and optional cached Open-Meteo weather.
- **বাংলা (Bengali Calendar):**
  - Edge-to-edge 7-column grid with Bengali numerals, synchronized Gregorian dates, Purnima/Amavasya/Ekadashi/Holiday markers, month/year jump dialog, and Spotlight Filter (`সম্পূর্ণ মাস` vs `বিশেষ দিন সমূহ`).
  - Tap any day to open the full **Panchang Detail Sheet** with Amrita Yoga, Abhijit Muhurta, Brahma Muhurta, Rahu Kalam, Gulika, Yamaganda, personal notes, and custom reminders.
- **ইংরেজী (Gregorian Calendar &amp; Date Tools):**
  - Synchronized Gregorian grid, bidirectional **Bengali &harr; Gregorian Date Converter** (supporting both Bangladesh Revised and Traditional Solar conventions), and date-difference calculator.
- **বিবিধ (Utilities &amp; Cultural Directory):**
  - Sanatan Festival Directory, Bangladesh Government Holidays (2025–2027), Solar &amp; Lunar Eclipses with Bangladesh visibility (2025–2028), Coastal Harmonic Tide Estimator, 108-bead Digital Japa Mala with haptic feedback &amp; mantra audio, Rashi Explorer, Age Calculator, and Sensor-Based Digital Compass.
- **সেটিংস &amp; সিস্টেম (Settings, Notifications &amp; Widget):**
  - System / Light / Dark themes, bundled Bengali fonts (`Noto Sans Bengali`, `Hind Siliguri`, `Noto Serif Bengali`), dynamic font scaling, Ayanamsha &amp; Ekadashi school selectors, local JSON backup/restore via Storage Access Framework, in-app tutorial replay, offline WorkManager reminders, and a live Android Home-Screen Widget (`PonjikaWidgetProvider`).

---

## 🏗 Architecture &amp; Tech Stack

Ponjika follows **Clean Architecture + Unidirectional Data Flow (MVVM)** with zero external analytics or backend dependencies.

| Layer | Technologies &amp; Responsibilities |
| :--- | :--- |
| **UI &amp; Design System** | Jetpack Compose, Material 3, Custom `PonjikaGlass` token system (independently tuned Light &amp; Dark palettes), `Canvas` seasonal &amp; celestial engines, Navigation Compose, Haptics |
| **State Management** | `PonjikaViewModel` (`AndroidViewModel`), Kotlin `StateFlow` / `Flow`, reactive calendar &amp; Panchang recomputation |
| **Domain &amp; Ephemeris** | Pure-Kotlin `BengaliCalendarEngine`, `PanchangEngine` (VSOP87/ELP-2000 truncated series), `FestivalDatabase`, `BangladeshHolidayDatabase` |
| **Local Persistence** | Room SQLite (`reminders`, `personal_notes`, `weather_cache`), Jetpack DataStore Preferences (`PonjikaSettings`, `JapaProgress`) |
| **Background &amp; System** | `WorkManager` / `AlarmManager` (`NotificationScheduler`), `AppWidgetProvider` (`PonjikaWidgetProvider`), Optional `ACCESS_COARSE_LOCATION` + cached Open-Meteo client |

---

## 🔭 Astronomical Ephemeris &amp; Methodology

- **Dual Bengali Calendars:** Strictly separates the **Official Bangladesh Revised Civil Calendar (Bangla Academy 2019)** from the **Traditional Sanatan Solar Sankranti Calendar**.
- **Astronomical Ephemeris:** Pure-Kotlin implementation of Jean Meeus (*Astronomical Algorithms*) truncated VSOP87 solar and ELP-2000/82 lunar series with $\Delta T$ correction, configurable Ayanamsha (Lahiri Chitrapaksha, B.V. Raman, KP), and root-finding for Tithi, Nakshatra, Sunrise, Sunset, Moonrise, and Moonset.
- **Known Tolerances:** Compared against full JPL DE440 ephemerides, truncated analytical series carry a typical &plusmn;1–3 minute tolerance on Tithi/Nakshatra boundary crossings. Coastal tide tables are astronomical harmonic estimates rather than official BIWTA hydrographic tables.

---

## 🔒 Offline &amp; Privacy Policy

- **Zero Ads, Zero Trackers, Zero Accounts:** No ad SDKs, no analytics, no Firebase/cloud telemetry, and no sign-in required.
- **100% On-Device:** All calendar math, Panchang timings, reminders, notes, and Japa counts are computed and stored locally on your device.

---

## 🛠 Build &amp; Run

### Prerequisites
- Android Studio Ladybug / Meerkat+ (AGP 8.x / 9.x)
- **JDK 17+**
- **Android SDK 36** (Min SDK 24)

### Commands

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

---

## 📦 Download

Grab the latest signed release APK from [**GitHub Releases**](https://github.com/CodeByArnob/Ponjika/releases/latest).

---

<div align="center">
  <sub>Built with care by <a href="https://github.com/CodeByArnob"><strong>Arnobrazz (CodeByArnob)</strong></a></sub>
</div>
