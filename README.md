<div align="center">

<img src="brand/logo/clipdeck-lockup.svg#gh-light-mode-only" alt="Clipdeck" width="460">
<img src="brand/logo/clipdeck-lockup-dark.svg#gh-dark-mode-only" alt="Clipdeck" width="460">

**Every clip. The moment it happens. Only on your phone.**

<p>
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Android 10+"></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.2.21-A97BFF?style=for-the-badge&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin 2.2.21"></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&amp;logo=jetpackcompose&amp;logoColor=white" alt="Jetpack Compose"></a>
  <a href="https://github.com/topjohnwu/Magisk"><img src="https://img.shields.io/badge/root-optional-C0392B?style=for-the-badge" alt="Root optional"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-2EA44F?style=for-the-badge" alt="License: MIT"></a>
</p>

<p>
  <a href="#introduction">Introduction</a> ·
  <a href="#highlights">Highlights</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#capture-modes">Capture modes</a> ·
  <a href="#getting-started">Getting started</a> ·
  <a href="#privacy">Privacy</a> ·
  <a href="#license">License</a>
</p>

</div>

---

## Introduction

Clipdeck keeps a private, searchable history of the things you copy on Android. On a rooted phone, its Vector/Xposed module captures clipboard writes as they happen—even with the screen off or Clipdeck closed. No polling, keyboard replacement, or capture service.

**No root? Clipdeck still works.** Android restricts background clipboard access, so the app also supports manual saves when opened, through Android's share sheet, or from the text-selection menu.

## Highlights

| | |
|---|---|
| **Capture** | Text, links, HTML, images, files, and intents, with source-app details and sensitive-content detection. |
| **Find** | Search your history, filter by type or pinned status, and browse clips by date. |
| **Keep it tidy** | Pin important clips, remove individual or selected items, and choose a retention limit. |
| **Get it back** | Copy from history, use the Quick Settings tile or bubble, or try optional root-assisted paste. |
| **Keep it yours** | Local storage and backup. No account, analytics, sync, or network permission. |

Repeated copies are deduplicated and update the existing clip instead of cluttering history.

## Screenshots

Screenshots coming soon.

## Capture modes

### Rooted: automatic capture

Clipdeck's Vector/Xposed hook observes clipboard writes in Android's
`system_server` and passes them to the app's signature-guarded provider. It
captures without polling or keeping a capture service running.

### Without root: save when you need it

Open Clipdeck to save the current clipboard, or send content to it using
**Share → Clipdeck** or **Save to Clipdeck** from Android's text-selection
menu. The Quick Settings tile is another way to open the app and save.

## Getting started

### Automatic capture

1. Use Android 10 or newer and install Clipdeck.
2. Install [Vector](https://github.com/JingMatrix/Vector) on a rooted device.
3. Enable Clipdeck as a module, include the `system` scope, and reboot.
4. Open Clipdeck to check module status and finish setup.

### Manual capture

Install Clipdeck on Android 10 or newer. Open the app with content on the
clipboard, use **Share → Clipdeck**, or choose **Save to Clipdeck** from the
text-selection menu. No root or background capture is needed.

### Optional root features

Root can also enable conveniences such as pasting a selected clip into the
previously focused app. If paste injection is unavailable, the clip remains on
the clipboard.

## Privacy

- Clipboard history is stored locally on the device.
- Clipdeck requests no network permission and has no analytics, account, or
  cloud sync.
- Automatic capture can include sensitive text such as passwords and tokens.
  Sensitive clips are flagged and previews are hidden by default; review your
  history and exports carefully.
- Backups contain clipboard data. Keep exported files private.

## License

MIT — see [LICENSE](LICENSE).

<div align="center">

**Best with root. Useful without. Always on your device.**

</div>
