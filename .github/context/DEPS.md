# KIỂM TOÁN PHỤ THUỘC (DEPENDENCY AUDIT)

_Last Updated: 2026-08-07_
_Scope: `:app` module_

## Dependencies Summary (from gradle/libs.versions.toml)

| Category | Library / Package | Version | Status |
|----------|-------------------|---------|--------|
| Build | AGP | 8.7.3 | Configured |
| Language | Kotlin | 2.1.10 | Configured |
| Language | KSP | 2.1.10-1.0.29 | Configured |
| DI | Hilt | 2.55 | Active |
| UI | AndroidX AppCompat | 1.7.0 | Active |
| UI | AndroidX ConstraintLayout | 2.1.4 | Active |
| UI | Google Material Design | 1.12.0 | Active |
| UI | MPAndroidChart | v3.1.0 | Active |
| Arch | Navigation Component | 2.7.7 | Active |
| Arch | Activity KTX | 1.9.0 | Active |
| Arch | Fragment KTX | 1.8.9 | Active |
| Storage | Room Database | 2.6.1 | Active |
| Storage | DataStore Preferences | 1.1.1 | Active |
| Storage | Cloud Firestore | Firebase BOM 33.9.0 | Active |
| Network | Retrofit / Gson Converter | 2.11.0 / 2.10.1 | Active |
| Network | OkHttp | 4.6.0 | Active |
| Media | Coil / UCrop / Glide | 2.6.0 / 2.2.8 / 4.16.0 | Active |
| Payment | ZaloPay SDK | 2.7.1 | Active |

## Vulnerability & Status

- No HIGH or CRITICAL security vulnerabilities flagged in direct dependencies.
- All core dependencies synced with Gradle 8.7.3 / Kotlin 2.1.10.

## Action Items

- [ ] Optional: Add `com.github.ben-manes.versions` plugin to run automated dependency update checks (`./gradlew dependencyUpdates`).
