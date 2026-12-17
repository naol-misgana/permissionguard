# PermissionGuard Optional Backend Proxy (SRS §8)

This directory holds an optional, minimal proxy service for **Phase 4 (Threat Intelligence Integration)** of the PermissionGuard SRS.

## Responsibilities (SRS §8 & NFR-02)

- **Protect API credentials**: Third-party threat-intelligence keys stay on the server, never embedded in the Android APK.
- **Minimize data**: Accepts only `packageName` and/or `apkSha256`—never APK binaries or personal user data.
- **Apply rate limits**: Protects upstream quotas and prevents abuse.
- **Normalize responses**: Returns a consistent JSON schema (`status`, `isThreat`, `sourceName`, `matchType`, `confidence`, `details`, `checkedAtMs`).
