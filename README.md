<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="brand/logo/clipdeck-lockup-dark.svg">
  <img src="brand/logo/clipdeck-lockup.svg" alt="Clipdeck" width="460">
</picture>

**Every clip. The moment it happens. Only on your phone.**

<p>
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Android 10+"></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.2.21-A97BFF?style=for-the-badge&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin 2.2.21"></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose"></a>
  <a href="https://github.com/topjohnwu/Magisk"><img src="https://img.shields.io/badge/root-optional-C0392B?style=for-the-badge" alt="Root optional"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-2EA44F?style=for-the-badge" alt="License: MIT"></a>
</p>

<p>
  <a href="#what-it-does">What it does</a> ·
  <a href="#features">Features</a> ·
  <a href="#requirements">Requirements</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="#privacy">Privacy</a> ·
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

> **No root? It still works, by hand.** Android only lets the focused app read the clipboard, so without root Clipdeck saves what you copied when you open it, tap its Quick Settings tile or tap the bubble. You can also use **Share → Clipdeck**, or **Save to Clipdeck** in the text-selection menu. Same APK, nothing runs in the background.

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

- Android 10 or newer (API 29+). Developed and tested on Android 15.
- For automatic capture: root and [Vector](https://github.com/JingMatrix/Vector) (an LSPosed fork) with libxposed API 101/102. A classic Xposed entry point ships in the same APK as a fallback.
- Optional `su` shell for auto-paste and the live status checks. Capture itself does not need root shell access from the app.
- To build: JDK 21, Android SDK and `adb` on your `PATH`.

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
brand/     Brand kit: logo versions, app and web icons, fonts, board and usage guide
docs/      PRD, design system and architecture
```

Visual decisions live in [docs/DESIGN.md](docs/DESIGN.md); repository rules live in [AGENTS.md](AGENTS.md).

## License

MIT — see [LICENSE](LICENSE).
<div align="center">

Best with root, works without. No account, no cloud, no telemetry.

</div>
