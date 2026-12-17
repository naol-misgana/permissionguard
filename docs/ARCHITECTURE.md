# Architecture & SRS Traceability

This document maps the **PermissionGuard SRS v1.0** requirements to the codebase modules.

## 1. Layered Architecture (SRS §8)

| SRS Layer | Package / Directory | Responsibility |
| --- | --- | --- |
| **Android UI (Kotlin)** | `ui/screens/*`, `ui/navigation/` | Dashboard, Installed Apps, App Details, Permission Explorer, Security Check, Findings & Alerts, Settings & Privacy |
| **Device data layer** | `data/device/` | Queries `PackageManager` for visible packages, declared/granted permissions, installer source, and special access states |
| **Rule-based analysis** | `domain/rules/`, `domain/model/` | Evaluates sensitivity, purpose relevance, special access, and evidence confidence; assigns 4-state `RiskClassification` |
| **Threat intelligence adapter** | `data/threat/` | Sends minimized identifiers/hashes only when enabled; normalizes results and preserves unavailable/unknown states |
| **Local storage** | `data/storage/` | Stores user preferences and optional local scan history with user-controlled clear-history |
| **Backend (optional for MVP)** | `backend/` | Optional proxy for third-party threat-intelligence APIs, credential protection, and rate limiting |

## 2. Four-State Risk Classification Model (SRS §4)

Every assessed app is assigned exactly one of:
1. `NO_KNOWN_THREATS_DETECTED` — "No known threats detected" (must state which checks ran and when; never labeled "safe").
2. `NEEDS_REVIEW` — "Needs review" (identifies the exact permission or signal and why it may be unexpected).
3. `KNOWN_THREAT` — "Known threat" (requires strong, traceable threat-intelligence match with source, match type, date, and confidence).
4. `UNKNOWN_INSUFFICIENT_DATA` — "Unknown / insufficient data" (explains what could not be checked; never implies safety).

## 3. Functional Requirements Coverage (SRS §5)

- **FR-01 / FR-02**: `DevicePackageDataSource` + `InstalledAppsScreen` + `AppDetailsScreen`
- **FR-03 / FR-04 / FR-05**: `PermissionCatalog` + `PermissionExplorerScreen`
- **FR-06 / FR-07 / FR-08**: `PurposeRelevanceRules` + `RiskAssessmentEngine`
- **FR-09 / FR-10**: `ThreatIntelligenceAdapter` + `SecurityCheckScreen`
- **FR-11 / FR-12**: `AppDetailsScreen` (store metadata disclosure) & `SecurityCheckScreen` (Play Protect guidance)
- **FR-13**: `AndroidSettingsNavigator` (deep links to App Info & App Permissions)
- **FR-14 / FR-15 / FR-16 / FR-17 / FR-18**: `ScanRepository`, `LocalScanStorage`, `FindingsAlertsScreen`, `SettingsPrivacyScreen`
