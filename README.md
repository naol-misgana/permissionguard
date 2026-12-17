# PermissionGuard

**Android Privacy & App Security Assistant** (SRS v1.0 — 15 December 2026)

PermissionGuard helps everyday Android users understand what permissions installed apps request and hold, whether those permissions appear relevant to an app's apparent purpose, and what evidence-based security signals are available—without making false claims of safety or malware certainty.

## Product Principles (SRS §2.3)

- **Evidence before labels**: Every warning shows the contributing signal, source, check date, and recommended next step.
- **Privacy by design**: Local-first processing; no APK files, personal files, contacts, messages, or location data uploaded by default.
- **No false certainty**: "No known threats detected" is explicitly distinguished from "verified safe," and unusual permissions never imply malware on their own.
- **User control**: Users decide whether to review settings, revoke permissions, uninstall apps, or enable external threat lookups.
- **Clear language**: Plain-language explanations for permissions and findings.

## Project Structure

```text
permissionguard/
├── app/                                      # Native Kotlin Android application (Jetpack Compose)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           # Package-visibility declarations & app config
│       │   ├── res/                          # Strings, themes, XML resources
│       │   └── java/com/permissionguard/app/
│       │       ├── PermissionGuardApp.kt     # Application container & manual DI
│       │       ├── MainActivity.kt           # Single-activity Compose host
│       │       ├── domain/
│       │       │   ├── model/                # 4-state RiskClassification, AppRecord, PermissionInfo
│       │       │   └── rules/                # PermissionCatalog, PurposeRelevanceRules, RiskAssessmentEngine
│       │       ├── data/
│       │       │   ├── device/               # Android PackageManager & Special Access data source
│       │       │   ├── threat/               # ThreatIntelligenceAdapter (minimized hash/pkg lookup)
│       │       │   ├── storage/              # LocalScanStorage (settings & optional scan history)
│       │       │   └── repository/           # ScanRepository coordinating local + threat checks
│       │       └── ui/
│       │           ├── navigation/           # AppDestination & NavHost
│       │           ├── theme/                # Material 3 color/typography theme
│       │           └── screens/              # 7 SRS §3 modules:
│       │               ├── dashboard/        # Dashboard
│       │               ├── apps/             # Installed Apps
│       │               ├── details/          # App Details
│       │               ├── explorer/         # Permission Explorer
│       │               ├── security/         # Security Check
│       │               ├── findings/         # Findings & Alerts
│       │               └── settings/         # Settings & Privacy
│       └── test/                             # Unit tests for 4-state risk model & rules
├── backend/                                  # Optional MVP backend proxy (SRS §8)
│   ├── app.py                                # Minimal FastAPI/HTTP proxy skeleton
│   └── README.md                             # API contract, rate limits & credential protection
├── docs/
│   └── ARCHITECTURE.md                       # SRS-to-module traceability & phase roadmap
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

## Opening & Running

1. Open `C:\Users\Hp\.gemini\antigravity\scratch\permissionguard` in **Android Studio** (Ladybug or newer recommended).
2. Let Android Studio sync Gradle (it will provision the Gradle wrapper if needed, or run `gradle wrapper` in a terminal with Gradle installed).
3. Run unit tests (`./gradlew test`) or deploy to an Android emulator / device (minSdk 26, targetSdk 35).

> **Note on Platform Constraints (SRS §9)**: On Android 11+ (API 30+), querying installed apps requires `<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />` (subject to Google Play policy review) or `<queries>` intents. PermissionGuard explicitly discloses any package-visibility limitations in the UI.
