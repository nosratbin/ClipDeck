<div align="center">

<img src="brand/clipdeck-lockup.svg" alt="Clipdeck" width="460">

**Every clip. The moment it happens. Only on your phone.**

<p>
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Android 10+"></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.2.21-A97BFF?style=for-the-badge&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin 2.2.21"></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose"></a>
  <a href="https://github.com/topjohnwu/Magisk"><img src="https://img.shields.io/badge/root-required-C0392B?style=for-the-badge" alt="Root required"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-2EA44F?style=for-the-badge" alt="License: MIT"></a>
</p>

<p>
  <a href="#what-it-does">What it does</a> ·
  <a href="#features">Features</a> ·
  <a href="#requirements">Requirements</a> ·
  <a href="#build-and-install">Build</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="#roadmap">Roadmap</a> ·
  <a href="#license">License</a>
</p>

</div>

---

## What it does

Android 10+ stops background apps from reading the clipboard, and Android 12+ shows a *"pasted from clipboard"* toast on every read. Clipdeck goes around the restriction, not through it: a Vector/Xposed module hooks `ClipboardService.setPrimaryClip` inside `system_server`, **before** the permission check, and hands a copy to the app.

Every copy from any app lands in local history instantly — screen off, app killed, after a reboot — with:

- no keyboard replacement
- no polling and no capture service
- no overlay stealing focus
- no system paste toast

> **Root is required.** Clipdeck is a rooted-Android tool by design. There is no non-root build in v1.

## Features

| Area | What you get |
|---|---|
| **Capture** | Text, links, HTML, images and intents. Source app, label, timestamp, size and a sensitive-content flag. Hash-based dedupe: copying the same thing twice bumps the existing row instead of adding a duplicate. |
| **History** | Reverse-chronological list with date headers, full-text search, filter chips (All / Pinned / Text / Links / Images), pin, delete, multi-select and retention rules. |
| **Recall** | Tap a clip to copy, long-press to copy without pasting, detail sheet for full content, QS tile, latest-clip notification and a draggable bubble with a quick sheet. |
| **Paste** | Optional root auto-paste (`input keyevent 279`) into the field you were typing in. If injection fails, the clip is still on the clipboard. |
| **Settings** | Capture toggle with a live root / Zygisk / Vector / module / scope status card, excluded packages, hide sensitive previews, retention, theme (Dark / Light / Follow system) and JSON + image backup. |
| **Privacy** | No `INTERNET` permission, no analytics, no account and no sync. Everything stays on the device. |

## Requirements

- Rooted Android 10 or newer (API 29+). Developed and tested on Android 15.
- [Vector](https://github.com/JingMatrix/Vector) (an LSPosed fork) with libxposed API 101/102. A classic Xposed entry point ships in the same APK as a fallback.
- JDK 21, Android SDK and `adb` on your `PATH`.
- A working `su` shell for the optional auto-paste, bubble overlay and live status checks. Capture itself does not need root shell access from the app.

## Build and install

Set the toolchain, point `android/local.properties` at your SDK, then build:

```powershell
$env:JAVA_HOME="D:\devtools\jdk21"
$env:ANDROID_HOME="D:\devtools\android-sdk"

# android/local.properties (gitignored):
# sdk.dir=D\:/devtools/android-sdk

cd android
.\gradlew.bat :app:assembleDebug
```

Install from the repo root:

```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r android\app\build\outputs\apk\debug\app-debug.apk
```

Then:

1. Enable **Clipdeck** in Vector.
2. Set the module scope to `system` / uid `1000` (`system_server`). A wrong or empty scope is the usual reason nothing is captured.
3. Reboot.
4. Open Clipdeck and run the three-step onboarding check — it writes a test clip and verifies it arrived.

`android/keystore.properties` (gitignored) supplies the signing config. When present, debug builds use the same signature as release so `adb install -r` keeps your history; otherwise the Android debug key is used. **Never commit that file or a `.jks` keystore.**

Run the unit tests with:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## How it works

One APK, two roles: the Compose app, and the hook code in `app/src/xposed/` that Vector loads into `system_server` and that never runs in the app process.

```mermaid
flowchart TD
    A[Any app copies something] --> B[ClipboardService.setPrimaryClip in system_server]
    B --> C[Vector hook: enqueue to one worker, return immediately]
    C --> D[Signature-guarded ingest provider]
    D --> E[Repository: hash, dedupe, copy images, apply retention]
    E --> F[(Room + FTS4 index)]
    F --> G[Compose UI · QS tile · notification · bubble]
```

The hook only observes the `ClipData` argument — it never reads the clipboard, never blocks `system_server`, and every path is wrapped so a hook failure cannot crash the device. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full design.

## Privacy

- Clipdeck has no network permission. Nothing is uploaded, synced or analysed.
- It captures **everything** you copy, including passwords and tokens copied from other apps. Sensitive clips are flagged and previews are hidden by default, but nothing is filtered or auto-deleted — you decide what to keep.
- Export produces a plain JSON + images zip. Treat that archive like the clipboard itself and keep it local.

## Project layout

```text
android/   Gradle app, Compose UI, Room, provider, and the Xposed hook source set
brand/     Canonical SVG mark, icon, wordmark and lockup
design/    Astryx/React mockup of the interface — web only, not shipped
docs/      PRD, design system, architecture and roadmap
```

Visual decisions live in [docs/DESIGN.md](docs/DESIGN.md); repository rules live in [AGENTS.md](AGENTS.md).

## Roadmap

**Built:** capture hook and signature-guarded ingest · dedupe and retention · search, history, pinned and settings · onboarding · QS tile, notification and bubble · export/import · classic Xposed fallback.

**Next:** reduced-motion pass, TalkBack and contrast audit · 100-copy stress test and 10k-row search benchmark · second-device validation · v1.1 fallbacks (priv-app module, opt-in root poller).

See [docs/ROADMAP.md](docs/ROADMAP.md) for the full list.

## License

MIT — see [LICENSE](LICENSE). Bundled third-party assets keep their own licenses; the Material Symbols font is Apache 2.0 (`android/MATERIAL_SYMBOLS_LICENSE.txt`).

<div align="center">

Built for rooted Android. No account, no cloud, no telemetry.

</div>
