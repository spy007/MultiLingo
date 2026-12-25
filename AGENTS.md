# MultiLingo Project Instructions

## Build & Verification Commands
- Build debug APK: `./gradlew assembleDebug`
- Run unit tests: `./gradlew testDebugUnitTest`
- Run lint checks: `./gradlew lintDebug`
- Always verify changes compile cleanly before finishing a task.

## Tech Stack & Dependencies
- UI: Jetpack Compose with Material 3 (`androidx.compose.material3`). Do not introduce XML layouts.
- State Management: Jetpack ViewModel (`androidx.lifecycle:lifecycle-viewmodel-compose`) with unidirectional data flow. Hoist UI state out of composables.
- Local Database: Room (`androidx.room`) using KSP (`com.google.devtools.ksp`) for annotation processing. Never use `kapt`.
- Translation Engine: On-device Google ML Kit Translate (`com.google.mlkit:translate`) with `kotlinx-coroutines-play-services` (`.await()`).
- Dependency Management: Strictly use versions defined in `gradle/libs.versions.toml`. Ask before adding new libraries.

## Android CLI & Documentation
- Use `android docs search` to verify modern Jetpack Compose, Room, or AGP 9 APIs before writing code.
- Use `android preview render` to visually inspect Compose UI changes without needing a full device boot.

## UI Preview Verification (Headless)
- Render Jetpack Compose previews without an emulator:
  `android preview render --daemon --fqn com.kirillex.multilingo.presentation.translator.TranslatorScreenKt.TranslatorScreenPreview --component-tree --output build/preview/translator_preview.png :app`
- Inspect the generated `.json` component tree to verify bounds, text truncation, and layout structure.

## CI/CD Pipeline (GitHub Actions)
- Workflow file: `.github/workflows/android-ci.yml`
- Automatically runs `./gradlew testDebugUnitTest`, `./gradlew lintDebug`, and `./gradlew assembleDebug` on every push and PR to `master`.
- Check CI status from CLI: `gh run list --limit 3`

## Headless Emulator Execution (WSL2)
- Always boot the emulator in headless mode without GUI dialogs:
  `nohup emulator -avd Medium_Phone_API_37.0 -no-window -no-audio -no-boot-anim -no-snapshot-save > /tmp/emulator.log 2>&1 &`
- Wait for boot completion before running `adb` or `android` commands:
  `adb wait-for-device && while [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]; do sleep 2; done`
- Always shut down the emulator after verification to free WSL2 RAM:
  `adb emu kill`

## Headless Emulator Execution (WSL2)
- Always boot the emulator in headless mode without GUI dialogs:
  `nohup emulator -avd Medium_Phone_API_37.0 -no-window -no-audio -no-boot-anim -no-snapshot-save > /tmp/emulator.log 2>&1 &`
- Wait for boot completion before running `adb` or `android` commands:
  `adb wait-for-device && while [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]; do sleep 2; done`
- Run commands step-by-step (do not chain build, emulator boot, and adb into one giant command) and always shut down the emulator afterward:
  `adb emu kill`
- Main Activity FQN: `com.kirillex.multilingo/.presentation.main.MainActivity`
- Note for CLI agents: Run the headless emulator via your tool's native background task runner (rather than `nohup ... &` inside a short-lived subshell, which gets reaped on exit).
