# Clipdeck - Product Requirements

**Status:** draft v1 · **Owner:** Sharky · **Last updated:** 2026-11-30

## 1. Summary

Clipdeck is a clipboard manager for rooted Android phones. It captures every
clip - text, links, HTML, images, intents - the instant it is copied, from any
app, in the background, with no toast, no polling and no keyboard requirement.
It stores history locally, forever, and lets you get a clip back in one tap
(copy, or copy + paste into the field you were typing in).

## 2. The problem

Android 10+ blocks background clipboard reads. Only the focused app or the
default IME may read clipboard content; Android 12+ also shows a "pasted from
clipboard" toast on every read. Existing clipboard managers work around this by:

| Workaround | Why it is not good enough |
|---|---|
| Be the keyboard (IME) | You must replace your keyboard; the app only sees reads, not writes |
| Poll every N ms | Battery cost, misses rapid successive copies, fragile |
| Overlay window grabs focus | Steals focus from what you were doing, flickers |
| Only capture while open | Misses everything, which defeats the point |

A rooted phone can do better. Clipdeck hooks the clipboard service inside
`system_server`, before the permission check, so it sees every write with zero
overhead and zero delay.

## 3. Target user

- Rooted Android users: developers, tinkerers, power users.
- Two known devices: Samsung Galaxy A07 (Android 15) and a second rooted phone.
- They are comfortable enabling a Vector module and rebooting once.
- They explicitly want "everything", including secrets - no automatic filtering.

## 4. Goals

| # | Goal | Measure |
|---|---|---|
| G1 | Never miss a clip | 100/100 copies captured in the stress test |
| G2 | Instant | Item visible in history ≤ 200 ms after copy |
| G3 | Zero idle cost | No polling; no persistent capture service; < 1 %/hr battery |
| G4 | Fast recall | Any clip reachable in ≤ 3 taps from the bubble |
| G5 | One-tap paste | Tap a clip → pasted into the previously focused field |
| G6 | Local and private | No network permission, no analytics, no sync |

## 5. Non-goals (v1)

- Cloud sync or multi-device sync.
- iOS / desktop.
- Automatic capture on non-rooted devices (Android forbids it). Non-root users get manual capture: on focus, share sheet, text selection.
- Rich previews of every MIME type (PDFs, videos).
- Automatic redaction of secrets. We flag them; the user decides.

## 6. Functional requirements

### Capture (P0)

- Capture on every `ClipboardManager.setPrimaryClip` call from any app.
- Store: plain text, HTML, link URI, image bytes, intent URI, MIME, label.
- Store source package + app label, timestamp, size, character count.
- Detect `ClipDescription.EXTRA_IS_SENSITIVE` and mark the item.
- Deduplicate: identical content copied twice in a row updates the existing
  item's timestamp instead of inserting a new row.
- Copying from inside Clipdeck bumps the item, never duplicates it.
- Work with the screen off, the app killed, and after a reboot.
- Fail soft: a hook error must never crash or ANR `system_server`.

### History (P0)

- Reverse-chronological list with sticky date headers.
- Search across text, source app and label (FTS4), debounced.
- Filter chips: All, Pinned, Text, Links, Images.
- Pin/unpin, delete, multi-select delete, clear all.
- Retention: forever by default; optional cap by age or count.
- Export/import: JSON + image zip.

### Recall (P0)

- Tap row → copy. Long-press → copy without paste.
- Detail sheet: full content, metadata, copy, paste, share, pin, delete.
- QS tile opens the app.
- Draggable bubble over other apps opens a compact paste sheet.
- Notification showing the latest clip with a copy action.

### Paste (P1)

- Tap a clip in the bubble → set clipboard, then inject paste
  (`input keyevent 279`) into the focused app via root.
- If injection fails, the clip is still on the clipboard and a toast says so.

### Settings (P1)

- Capture on/off, capture status card (root, Zygisk, Vector, module, scope).
- Excluded packages (default: none).
- Hide sensitive previews (default: on).
- Bubble on/off, bubble size/edge.
- Retention, storage used, export/import, clear history.
- Theme: Dark (default), Light, Follow system. Both modes ship in v1; all
  values come from `ui/theme/Color.kt`.

### Setup (P0)

- 3-step onboarding: root check → enable module + scope → test capture.
- Each step shows live status and a precise fix instruction.
- Test capture writes a marked clip and verifies it arrives.

## 7. Data model

See `ARCHITECTURE.md` §4. Key rule: every row has a content hash; dedupe is by
hash, not by position.

## 8. Success criteria

- 100 rapid copies across 5 apps, screen off: 100 rows, 0 duplicates, 0 ANRs.
- Reboot → copy from a fresh app → item appears without opening Clipdeck.
- 10,000 rows: search returns in < 150 ms, list scrolls at 60 fps.
- Bubble: drag, snap, tap, paste in under 2 s.
- No `READ_CLIPBOARD_IN_BACKGROUND` toast ever appears.

## 9. Risks

| Risk | Impact | Mitigation |
|---|---|---|
| One UI relocates clipboard internals | Capture dead on Samsung | Hook all overloads + nested stubs; probe class names; fail soft with a visible status |
| Vector too old for libxposed 101 | Module will not load | Detect and instruct; ship classic `assets/xposed_init` fallback |
| Binder payload > 1 MB (images) | Lost image | Write to app files / pass a `ParcelFileDescriptor` |
| Hook blocks `system_server` | Device-wide jank/ANR | Enqueue + return; single worker; try/catch everywhere |
| App force-stopped by user | Provider unreachable | Detect and show "capture interrupted"; document the fix |
| Root paste injection blocked by target app | Paste does nothing | Keep clipboard write; show a toast; never silently fail |

## 10. Open questions

- Should sensitive clips auto-expire (e.g. 10 minutes)? Default: no, flag only.
- Encrypt the database with SQLCipher? Root apps can read it either way.
