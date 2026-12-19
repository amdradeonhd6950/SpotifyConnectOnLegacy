# Project instructions

- Increment `versionCode` by one and advance `versionName` by 0.01 (for example, `0.17 Beta` to `0.18 Beta`) in `app/build.gradle.kts` only when the app's internal code changes. Treat related edits made together as one change, and update the current version in all six README files when bumping the version. Keep the current version for documentation-only changes.

- Apply app code changes to both Legacy32 and Universal. Prefer implementing fixes in the shared `app/soloist-src` source set. When a fix requires flavor-specific code, check the equivalent path in both flavors and preserve their SDK and ABI requirements. Build both `legacy32Debug` and `universalDebug` to verify app code changes.
