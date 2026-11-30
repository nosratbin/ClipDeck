# AGENTS.md - Clipdeck

Clipdeck is a rooted-Android clipboard manager: a Vector module hooked into
`system_server` plus a Jetpack Compose app. One APK, two roles.

Read this before touching code.

## Repo layout

```
docs/        PRD, design system, architecture, roadmap
brand/       logo SVGs + generated brand board
design/      Astryx HTML mockup (web, not shipped)
android/     Gradle project (Kotlin + Compose)
```

## Toolchain (Windows)

`java` on PATH is an old JRE. Always set the toolchain:

```powershell
$env:JAVA_HOME="D:\devtools\jdk21"
$env:ANDROID_HOME="D:\devtools\android-sdk"
$env:GRADLE_USER_HOME="D:\devtools\gradle-home"
```

`android/local.properties` must contain:

```
sdk.dir=D\:/devtools/android-sdk
```

adb is not on PATH:

```powershell
$adb = "D:\devtools\android-sdk\platform-tools\adb.exe"
& $adb devices -l
& $adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

The laptop is slow (HDD, 8 GB). First build: 20-60 min. Later builds: a few
minutes. Give a time estimate and confirm before long builds.

## Signing

- Keystore: `D:\devtools\keystores\android-release.jks`, alias `release`.
- Password: `D:\devtools\keystores\android-release-INFO.txt` (`Password :` line,
  first word). **Never print, commit or paste it.**
- Never create keys or edit anything in `D:\devtools\keystores`.
- `android/keystore.properties` is gitignored. If it is missing, fall back to
  the debug key.
- **Debug builds are signed with the release key too.** Debug and release
  signatures must match or switching builds uninstalls and wipes the database.

## Build

```powershell
cd android
.\gradlew.bat :app:assembleDebug
```

Version pins live in `android/gradle/libs.versions.toml`:

- Compose BOM `2026.11.01` → Material 3 `1.5.0` (Expressive is stable here).
- Kotlin 2.x with the `org.jetbrains.kotlin.plugin.compose` plugin.
- compileSdk/targetSdk 36, minSdk 29.

## Non-negotiables

1. **Never block `system_server`.** The hook enqueues to a single-thread
   executor and returns. Every hook body is wrapped in try/catch and uses
   `ExceptionMode.PROTECTIVE`.
2. **No polling.** Capture is event-driven. No `while(true)` clipboard reads,
   no foreground service for capture.
3. **No hardcoded colors or spacing** in Compose. Use `ClipdeckTheme` tokens
   (`MaterialTheme.colorScheme`, `ClipTokens`). Hex values live in one file.
4. **The ingest provider is signature-guarded.** Never widen it.
5. **Copying a clip from inside the app must not create a duplicate.** Mark
   self-writes and bump the existing row.
6. **`docs/DESIGN.md` is the source of truth** for visual decisions. If code
   and doc disagree, fix one of them deliberately.

## Conventions

- Kotlin, 4-space indent, trailing commas, no wildcard imports.
- Compose: stateless composables + a `ViewModel` per screen; previews for every
  screen in both empty and populated states.
- One `data class` per screen UI state. No `Boolean` soup.
- Package root: `com.clipdeck.app`.
- Modules (Gradle): `:app` only. Keep the xposed hook code in `app/src/xposed/`
  as a source set so it never runs in the app process.

## Testing before claiming done

- `:app:testDebugUnitTest` green.
- `:app:assembleDebug` produces an APK.
- On device: copy 20 items from 5 different apps with the screen off, then open
  the app - all 20 present, no duplicates, source app correct.
- Reboot: capture still works without opening the app.
- Airplane mode + 100 rapid copies: nothing lost, no ANR in logcat
  (`adb logcat -b system | Select-String Clipdeck`).

## Don'ts

- Don't add a name, package id, icon or store listing without asking.
- Don't add analytics, network calls, or cloud sync. This is local-only.
- Don't uninstall the app from a phone without asking - it wipes history.
- Don't "fix" a hook failure by switching to polling.
