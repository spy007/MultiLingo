---
name: multilingo-hilt-di
description: Step-by-step procedure for wiring Hilt dependency injection in MultiLingo using KSP and libs.versions.toml.
---

# MultiLingo Hilt DI Procedure

When configuring or adding Hilt dependency injection in MultiLingo, follow these exact steps:

1. **Gradle & Version Catalog:**
   - Ensure `hilt`, `hilt-android`, `hilt-compiler`, and `androidx-hilt-navigation-compose` are declared in `gradle/libs.versions.toml`.
   - Declare `alias(libs.plugins.hilt) apply false` in root `build.gradle.kts`, and apply `alias(libs.plugins.hilt)` in `app/build.gradle.kts`.
   - Always wire `ksp(libs.hilt.compiler)` (never `kapt`).

2. **Application & Entry Points:**
   - Annotate the custom `Application` class with `@HiltAndroidApp` and register it in `AndroidManifest.xml`.
   - Annotate `MainActivity` with `@AndroidEntryPoint`.

3. **Modules & ViewModels:**
   - Place Hilt `@Module` classes in `com.kirillex.multilingo.di` (e.g., `DatabaseModule`, `RepositoryModule`).
   - Annotate `TranslatorViewModel` with `@HiltViewModel` and `@Inject constructor(...)`, and retrieve it in Compose via `hiltViewModel()`.

4. **Verification:**
   - Run `./gradlew assembleDebug` and verify zero compilation or KSP errors before finishing.
