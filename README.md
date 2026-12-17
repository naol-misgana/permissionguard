# PermissionGuard

```text
┌──────────────────────────────────────────────────────────────┐
│  [ PermissionGuard ]  Android Privacy & App Security Recon   │
│  SRS v1.0 · 15 Dec 2026 · local-first · evidence-only        │
└──────────────────────────────────────────────────────────────┘
```

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Backend](https://img.shields.io/badge/backend-optional%20Python-3776AB?logo=python&logoColor=white)
![Mode](https://img.shields.io/badge/mode-defensive%20%2F%20local--first-black)
![Claims](https://img.shields.io/badge/claims-evidence--backed%20only-critical)

> **Field manual:** PermissionGuard is a defensive security assistant for your own Android
> device. It maps what installed apps request, compares that request surface against an
> app's stated purpose, and reports only what the evidence supports. It does not scan
> networks, exploit targets, or test devices you do not own.

---

## `$ cat mission_brief`

PermissionGuard gives everyday Android users a clear read on the permission surface of
installed apps: which permissions each app holds, whether those permissions appear
relevant to the app's apparent purpose, and which evidence-based security signals exist —
without ever claiming certainty it does not have.

Think of it as a **permission audit console for your pocket**: enumerate the installed-app
attack surface, triage what stands out, and get a plain-language next step for each finding.

---

## `$ cat rules_of_engagement`  (SRS §2.3)

Operational principles the whole toolkit is built around:

- **Evidence before labels.** Every warning exposes the contributing signal, its source, the
  check date, and a recommended next step.
- **Local-first by default.** No APK files, personal files, contacts, messages, or location
  data leave the device. External threat lookups are opt-in only.
- **No false certainty.** "No known threats detected" is explicitly distinct from
  "verified safe." Unusual permissions never imply malware on their own.
- **User control.** Reviewing settings, revoking permissions, uninstalling apps, and
  enabling external lookups are all the user's call.
- **Clear language.** Permissions and findings are explained in plain terms, not vendor
  jargon.

---

## `$ nmap --profile modules`  →  Capability Surface

Seven modules (SRS §3) form the audit workflow:

| # | Module | Role |
| --- | --- | --- |
| 01 | **Dashboard** | Posture overview: scan status, risk distribution, and quick actions |
| 02 | **Installed Apps** | Enumerates visible packages with permission counts and risk classification |
| 03 | **App Details** | Per-app dossier: declared/granted permissions, purpose relevance, evidence trail |
| 04 | **Permission Explorer** | Reverse lookup — which apps hold a given permission and why it matters |
| 05 | **Security Check** | Opt-in threat-intelligence lookup plus Play Protect guidance and disclosures |
| 06 | **Findings & Alerts** | Prioritized review queue of signals that need a human decision |
| 07 | **Settings & Privacy** | Local history controls, lookup toggle, data-minimization disclosures |

---

## `$ cat classification_matrix`  →  4-State Risk Model (SRS §4)

Every assessed app lands in exactly one state — no ambiguity, no marketing labels:

| State | Displayed As | Meaning |
| --- | --- | --- |
| `NO_KNOWN_THREATS_DETECTED` | "No known threats detected" | States which checks ran and when — never labeled "safe" |
| `NEEDS_REVIEW` | "Needs review" | Names the exact permission or signal and why it may be unexpected |
| `KNOWN_THREAT` | "Known threat" | Requires a traceable threat-intel match: source, match type, date, confidence |
| `UNKNOWN_INSUFFICIENT_DATA` | "Unknown / insufficient data" | Explains what could not be checked — never implies safety |

---

## `$ tree -L 3 ./`  →  Recon Map

```text
permissionguard/
├── app/                                      # Native Kotlin Android app (Jetpack Compose)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml           # Package-visibility declarations & app config
│       │   ├── res/                          # Strings, themes, fonts, XML resources
│       │   └── java/com/permissionguard/app/
│       │       ├── PermissionGuardApp.kt     # Application container & manual DI
│       │       ├── MainActivity.kt           # Single-activity Compose host
│       │       ├── domain/
│       │       │   ├── model/                # 4-state RiskClassification, AppRecord, PermissionInfo
│       │       │   └── rules/                # PermissionCatalog, PurposeRelevanceRules, RiskAssessmentEngine
│       │       ├── data/
│       │       │   ├── device/               # PackageManager & Special Access data source
│       │       │   ├── threat/               # ThreatIntelligenceAdapter (minimized hash/pkg lookup)
│       │       │   ├── storage/              # LocalScanStorage (settings & optional scan history)
│       │       │   └── repository/           # ScanRepository coordinating local + threat checks
│       │       └── ui/
│       │           ├── navigation/           # AppDestination & NavHost
│       │           ├── theme/                # Material 3 color/typography theme
│       │           ├── components/           # Shared guard UI primitives & risk badge
│       │           └── screens/              # 7 SRS §3 modules (see capability table)
│       └── test/                             # Unit tests for 4-state risk model & rules
├── backend/                                  # Optional MVP backend proxy (SRS §8)
│   ├── app.py                                # Minimal HTTP proxy skeleton (stdlib only)
│   └── README.md                             # API contract, rate limits & credential protection
├── docs/
│   └── ARCHITECTURE.md                       # SRS-to-module traceability & phase roadmap
├── gradle/libs.versions.toml                 # Version catalog
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

> **Note:** This map is the public source layout of a public repository — nothing here is
> secret. Secrets never live in the tree: `local.properties`, `backend/.env`, `.idea/`,
> build outputs, and `.kotlin/` logs are git-ignored.

---

## `$ ./gradlew test`  →  Build & Deploy

**Requirements:** Android Studio (Ladybug or newer recommended), JDK 17+ (bundled with
Android Studio), Android SDK `minSdk 26`, `targetSdk 35`.

```bash
# 1. Sync / build from the project root
./gradlew build

# 2. Run the unit test suite (risk model & rules)
./gradlew test

# 3. Assemble a debug APK
./gradlew assembleDebug
```

Or open the project folder in **Android Studio**, let Gradle sync, and deploy to an
emulator or physical device (API 26+).

### Optional backend proxy (Phase 4)

```bash
cd backend
python app.py        # stdlib-only skeleton; listens locally, returns "unavailable" until an upstream provider is configured
```

The proxy keeps third-party API keys off the device, accepts only minimized identifiers
(`packageName` / `apkSha256`), applies rate limiting, and normalizes responses into a
consistent JSON schema. See [`backend/README.md`](backend/README.md).

---

## `$ cat constraints.txt`  →  Platform & Safety Notes

- **Package visibility (SRS §9).** On Android 11+ (API 30+), enumerating installed apps
  requires `QUERY_ALL_PACKAGES` (subject to Play Store policy review) or `<queries>`
  declarations. PermissionGuard discloses any resulting visibility gaps directly in the UI.
- **Unverified is not unsafe.** Missing threat-intel data produces `UNKNOWN_INSUFFICIENT_DATA`,
  not a threat label.
- **Defensive scope.** Built for auditing the device you own; findings are prompts for
  review, never automatic uninstalls or silent actions.
- **No telemetry.** No analytics, no trackers, no data upload by default.

---

## `$ ls docs/`

- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — layer map, SRS requirement traceability
  (FR-01 → FR-18), and classification model details.

---

```text
[ PermissionGuard ]  scan surface → weigh evidence → report honestly → hand control back to the user
```
