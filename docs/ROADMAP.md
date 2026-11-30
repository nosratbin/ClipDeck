# Clipdeck - Roadmap

## Phase 0 - Brand and design

- [x] Decisions: name, package, capture scope, retention, paste behaviour
- [x] Brand mark, icon, wordmark, lockup (`brand/*.svg`), Google Sans Code outlines
- [x] Vector mark + adaptive icon. Android uses `res/drawable/ic_launcher_foreground.xml` (vector, not raster) plus `mipmap-anydpi-v26/ic_launcher.xml`. `brand/clipdeck-brand-board.png` was never generated; the SVG sources are canonical.
- [x] Astryx HTML mockup of 8 screens, dark + light (`design/`)
- [ ] Sign-off on the look (still outstanding from the user)

## Phase 1 - Scaffold (built)

- [x] Gradle project, version catalog, signing from `D:\devtools\keystores`
- [x] Theme: color (dark + light), type, shape, motion tokens
- [x] Room schema + DAOs + FTS4, v1 to v2 migration without data loss
- [x] AppContainer, navigation, screens
- [x] `:app:testDebugUnitTest` green, `:app:assembleDebug` APK, `adb install` on `SM_A075F`

Actual toolchain: AGP 9.2.1, Gradle 9.4.1, Kotlin 2.2.21, KSP 2.2.21-2.0.4, Compose BOM 2026.11.01, compileSdk 37 + compileSdkMinor 1, targetSdk 36, minSdk 29. `android.builtInKotlin=false` and `android.newDsl=false` are required by KSP on AGP 9. `gradlew.bat` calls the cached Gradle because `services.gradle.org` is unreachable here.

## Phase 2 - Capture (built)

- [x] Ingest provider + signature permission (`com.clipdeck.app.permission.INGEST`)
- [x] Room repository: sha-256 hash, dedupe, self-write bump, `Forever`/`MaxAge`/`MaxCount` retention with pinned exclusion
- [x] Vector (libxposed API 101/102) entry, `onSystemServerStarting`, `setPrimaryClip` + `setPrimaryClipAsPackage` + nested binder stubs + OEM candidates
- [x] Image/URI handling: grant, stream copy, 512 px thumbnail, `file://` and >1 MB via `ParcelFileDescriptor`
- [x] Status card: root, Zygisk, Vector, module, scope
- [x] Test capture on device and reboot test (boot completed, app reopened, captured clip still visible)
- [x] Classic Xposed entry (`ClipInterceptorLegacy`, `assets/xposed_init`) in the same APK

## Phase 3 - Core UI (built)

- [x] History list, Today/Yesterday/Earlier headers, swipe right to copy/paste, swipe left to pin
- [x] Detail sheet with copy/paste, pin, share, delete
- [x] Search with FTS `MATCH` + 200 ms debounce
- [x] Pinned screen with tap to copy and unpin
- [x] Settings: theme, capture, retention preset and value, excluded packages
- [x] Onboarding 3 steps
- [x] Empty and loading states; error text from ingest is logged, not yet surfaced in UI

Android UI uses official `androidx.compose.material:material-icons-extended` glyphs, not the Material Symbols Rounded font and not emoji. `docs/DESIGN.md` still specifies Material Symbols Rounded as the target; the font bundling is outstanding.

## Phase 4 - System surfaces

- [x] Root auto-paste (`input keyevent 279`) from the detail sheet and rows
- [x] QS tile (`ClipTileService`, shows clip count, opens History)
- [x] Notification with latest clip (`ClipNotifier`, channel `clipdeck_capture`, POST_NOTIFICATIONS requested at first launch)
- [x] Bubble overlay (`BubbleService`, Settings toggle, overlay permission request, tap opens History)

## Phase 5 - Polish

- [x] Export/import (JSON + image zip) through `ExportManager`, Settings -> Backup
- [ ] Motion pass (press, stagger, sheet, reduced motion)
- [x] Material Symbols Rounded variable font bundled with animated `FILL` on nav selection and state changes
- [ ] TalkBack labels, dynamic type clamp, contrast audit
- [ ] 100-copy stress test, 10k-row search benchmark
- [ ] Second phone validation

## Phase 6 - Fallbacks (v1.1)

- [x] Classic Xposed entry in the same APK (moved into Phase 2)
- [ ] Priv-app Magisk module build flavour
- [ ] Optional root poller, off by default
- [ ] Optional sensitive auto-expiry

## Review fixes (all 11)

- Bounded capture queue is now a real `ThreadPoolExecutor` with `ArrayBlockingQueue(128)` and drop-oldest rejection.
- Full clipboard text is stored in `Clip.text`; self copies carry `clipdeck_id` in ClipData extras and bump that row.
- Status checks run `su` off the main thread and report unknown when no root shell exists.
- Retention input is clamped to non-negative values.
- Thumbnail output stream is closed. Ingest uses atomic SQL bump plus IGNORE insert. Deletes remove image and thumbnail files.
- Classic Xposed entry uses the system classloader and logs failures. Search catches collection errors.

## Phase 4 notes

- `res/font/material_symbols_rounded.ttf` is converted from the npm `material-symbols` 0.49.0 woff2. Apache 2.0 license at `android/MATERIAL_SYMBOLS_LICENSE.txt`.
- `ui/icons/Symbols.kt` renders ligature names with `FILL`, `wght`, `opsz` variation settings. `AnimatedSymbol` springs FILL and tint on state change only.
- QS tile, notification and bubble services are declared in `AndroidManifest.xml`. Bubble needs `SYSTEM_ALERT_WINDOW` granted by the user; notification needs POST_NOTIFICATIONS on Android 13+.

## Second review fixes

- Bubble checks saved state on sticky restart, persists only after a successful start, supports drag and edge snap, and opens a quick sheet with the last 8 clips.
- Onboarding step 1 can request POST_NOTIFICATIONS. A capture before the first app launch is still silent.
- Detail sheet Pin action shows FILL 1 for pinned clips. Symbol font families are cached in 0.05 steps.
- Header and onboarding logo use a Compose `Mark` drawn from the approved SVG geometry with theme colors instead of a scaled launcher asset.

## Phase 5 notes

- Capture failure fixed: Vector scope for `com.clipdeck.app` was empty. Set to `android/1000` with `vector-cli scope set` and rebooted. Status card now reads real Vector paths under `/data/adb/lspd`.
- Export writes `clipdeck-<timestamp>.zip` to external files dir with `clips.json` plus image and thumbnail files. Import reads a chosen zip and reingests clips.
- Still outstanding: full reduced-motion pass, TalkBack and contrast audit, stress and 10k benchmark, second phone validation.
