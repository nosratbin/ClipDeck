# Clipdeck - Architecture

## 1. Shape

One APK, two roles:

- **App** (`com.clipdeck.app`) - Compose UI, Room database, provider, tile,
  bubble service.
- **Vector module** - code in `app/src/xposed/`, loaded by Vector into
  `system_server`. Never executed in the app process.

```
┌──────────────────────────────────────────────────────────┐
│ system_server                                            │
│                                                          │
│  ClipboardService.setPrimaryClip(ClipData, ...)          │
│        │  (hooked before the permission check)           │
│        ▼                                                 │
│  ClipInterceptor  ──►  single-thread executor            │
│        │                    │                            │
│        │                    ├─ resolve source package    │
│        │                    ├─ extract items             │
│        │                    ├─ grant URI to app          │
│        │                    └─ ContentResolver.call()    │
└────────┼─────────────────────────────────────────────────┘
         │ content://com.clipdeck.app.ingest  (signature)
         ▼
┌──────────────────────────────────────────────────────────┐
│ app process                                              │
│  IngestProvider.call("ingest")                           │
│        ▼                                                 │
│  ClipRepository.ingest()  → hash, dedupe, copy image     │
│        ▼                                                 │
│  Room (clips + clips_fts)                                │
│        ▼                                                 │
│  Compose UI · QS tile · notification · bubble service    │
└──────────────────────────────────────────────────────────┘
```

No foreground service is required for capture. The provider call starts the app
process on demand; it may die afterwards. The only long-lived service is the
optional bubble overlay.

## 2. Capture hook

Entry: modern libxposed API (`META-INF/xposed/java_init.list`,
`module.prop`, `scope.list` with `system`). Fallback: classic
`assets/xposed_init` with `XposedBridge.hookAllMethods`.

```kotlin
override fun onSystemServerStarting(param: SystemServerStartingParam) {
    val cl = param.classLoader
    val cls = Class.forName("com.android.server.clipboard.ClipboardService", false, cl)
    cls.declaredMethods
        .filter { it.name == "setPrimaryClip" || it.name == "setPrimaryClipAsPackage" }
        .forEach { m ->
            hook(m).setExceptionMode(ExceptionMode.PROTECTIVE).intercept { chain ->
                runCatching {
                    val clip = chain.getArg(0) as? ClipData
                    if (clip != null) Capture.enqueue(clip, Binder.getCallingUid())
                }
                chain.proceed()
            }
        }
}
```

Also hook the nested Binder stub class if present
(`ClipboardService$ClipboardImpl` / OEM equivalent) so calls that bypass the
service method are still seen.

Rules:

- `enqueue` returns immediately. One worker thread, bounded queue (drop oldest
  with a log entry, never block).
- Every path is `runCatching`. `PROTECTIVE` exception mode.
- Never call `chain.proceed()` twice.
- Never read the clipboard from the hook; only observe the argument.

### Extraction

For each `ClipData.Item`:

| Item | Stored as |
|---|---|
| `text` | TEXT (and HTML if `htmlText` present) |
| `uri` | LINK if http(s); IMAGE if mime starts `image/`; FILE otherwise |
| `intent` | INTENT (uri + description) |
| `htmlText` | HTML |

Source package: `AppGlobals.getPackageManager().getNameForUid(uid)`, or the
`pkg` argument of `setPrimaryClipAsPackage`. Label resolved app-side via
`PackageManager` (cached).

Sensitive: `clip.description.extras.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE)`
plus `ClipDescription.EXTRA_IS_SENSITIVE` string key fallback.

### Images and large payloads

- Hook calls `context.grantUriPermission("com.clipdeck.app", uri, FLAG_GRANT_READ_URI_PERMISSION)`.
- App copies the stream immediately into `files/clips/<hash>.<ext>` and writes a
  512 px thumbnail to `files/thumbs/`.
- If the URI cannot be read, fall back to passing a `ParcelFileDescriptor` in
  the bundle (pipe) - never exceed the 1 MB binder limit.
- `file://` URIs are read in `system_server` and streamed the same way.

### Self-writes

When `sourcePackage == com.clipdeck.app`, the provider receives `self=true` and
bumps the matching row's `createdAt` instead of inserting. Copy from the detail
sheet and the bubble both go through this path.

## 3. Ingest provider

```
authority: com.clipdeck.app.ingest
method:    ingest
permission: com.clipdeck.app.permission.INGEST (protectionLevel=signature)
```

`system_server` (uid 1000) is granted component permissions by
`ActivityManager.checkComponentPermission`, so the signature guard is safe and
no other app can write.

Bundle keys: `sourcePackage`, `label`, `timestamp`, `sensitive`, `self`,
`items` (ArrayList<Bundle>), each item with `type`, `text`, `html`, `uri`,
`mime`, `pfd`.

## 4. Data model

```kotlin
@Entity(tableName = "clips", indices = [Index("hash"), Index("createdAt")])
data class ClipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hash: String,              // sha-256 of canonical content
    val type: ClipType,            // TEXT, HTML, LINK, IMAGE, FILE, INTENT, MIXED
    val text: String?,
    val html: String?,
    val uri: String?,
    val mime: String?,
    val imagePath: String?,
    val thumbPath: String?,
    val label: String?,
    val sourcePackage: String?,
    val sourceLabel: String?,
    val createdAt: Long,
    val isPinned: Boolean = false,
    val isSensitive: Boolean = false,
    val sizeBytes: Long = 0,
    val charCount: Int = 0,
)
```

Dedupe: `hash` of the canonical payload. If the newest row has the same hash,
update `createdAt` only. Pinned rows never expire.

FTS4 virtual table `clips_fts(text, sourceLabel, label)` with triggers.

Retention: `Forever` (default), `MaxAge(days)`, `MaxCount(n)`. Pruning runs on
ingest and on app start, on a background dispatcher.

## 5. App structure

```
com.clipdeck.app
├─ ClipdeckApp.kt              Application, AppContainer
├─ data/
│  ├─ db/                      Room, DAOs, migrations
│  ├─ repo/ClipRepository.kt
│  ├─ ingest/IngestProvider.kt
│  ├─ prefs/SettingsStore.kt   DataStore
│  └─ export/ExportManager.kt
├─ ui/
│  ├─ theme/                   Color.kt, Type.kt, Shape.kt, Motion.kt
│  ├─ components/              ClipRow, FilterChips, StatusCard, EmptyState
│  ├─ history/ search/ pinned/ settings/ onboarding/
│  └─ quick/                   bubble + quick sheet
├─ system/
│  ├─ tile/ClipTileService.kt
│  ├─ notify/ClipNotifier.kt
│  ├─ bubble/BubbleService.kt
│  └─ root/RootShell.kt        libsu: appops, keyevent 279
└─ xposed/                     hook only (separate source set)
```

DI: hand-rolled `AppContainer` (no Hilt) to keep the build fast and the graph
obvious.

## 6. Permissions

| Permission | Why |
|---|---|
| `POST_NOTIFICATIONS` | Quick-access notification |
| `SYSTEM_ALERT_WINDOW` | Bubble (granted via `appops` as root) |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Bubble service |
| `RECEIVE_BOOT_COMPLETED` | Restore bubble/capture status after reboot |
| `QUERY_ALL_PACKAGES` | Resolve source app labels/icons (sideloaded, no Play policy) |
| `com.clipdeck.app.permission.INGEST` | Signature guard on the provider |

No `INTERNET`.

## 7. Root usage

Only for conveniences, never for capture:

- Grant `SYSTEM_ALERT_WINDOW`: `appops set com.clipdeck.app SYSTEM_ALERT_WINDOW allow`.
- Auto-paste (bubble quick sheet only): write the clip, `moveTaskToBack`, wait 400 ms for the previous app to regain focus, then `input keyevent 279`. In-app copies never paste: Clipdeck itself has focus.
- Read copied images the app may not open itself: `content read --uri` or `cat`, URI allow-listed to shell-inert characters (`IngestProvider.rootReadCommand`), killed after 5 s.
- Read Vector/module state for the status card (`ls /data/adb/modules`,
  `getprop`, `pm list packages`).

All root calls go through `RootShell` with timeouts and are skipped gracefully
when `su` is absent.

## 8. Build and release

- `android/keystore.properties` (gitignored) drives `signingConfigs.release`.
- Debug uses the same signing config, so `adb install -r` never wipes data.
- `./gradlew :app:assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
- Vector metadata lives in `app/src/main/resources/META-INF/xposed/`.
- Version: `versionCode` increments per install; `versionName` semantic.

## 9. Failure modes

| Symptom | Cause | Behaviour |
|---|---|---|
| No new clips | Module disabled / wrong scope | Status card red, exact fix |
| No new clips after update | Vector did not hot-reload | Prompt "restart system UI" |
| Only last clip | Provider dropped under load | Log + "capture interrupted" banner |
| Duplicates | Self-write not marked | Dedupe by hash catches it |
| Crash loop in system_server | Hook threw | `PROTECTIVE` mode swallows it; module logs |
| Image missing | URI revoked before copy | Retry once, then store URI only |

## 10. Fallbacks

1. Classic Xposed entry in the same APK.
2. **Non-root manual capture (built).** Android lets only the focused app read
   the clipboard, so `MainActivity.captureClipboard()` runs on window focus
   (app, QS tile, bubble). It reads the free `primaryClipDescription` first and
   only reads the content (which shows Android's paste toast) when the
   timestamp is newer than `lastLocalClipAt` and no clip at least that new is
   stored, after a 1.5 s grace so the hook wins on rooted phones.
   `ingest/SaveActivity` handles `ACTION_SEND` (text, image) and
   `ACTION_PROCESS_TEXT`. Both go through `LocalCapture.save`, which dedupes by
   text across sources: focus reads skip known text, explicit saves bump it.
   No background work, no polling.
3. Priv-app Magisk module with `READ_CLIPBOARD_IN_BACKGROUND`.
4. Root poller (last resort; explicitly not the default).

## 10. Built deltas (Phase 1 to 3)

- Framework is Vector (JingMatrix LSPosed fork), not original LSPosed. Modern entry uses libxposed API 102 (`XposedModule`, `META-INF/xposed/java_init.list`) and classic fallback uses `assets/xposed_init` + `ClipInterceptorLegacy`.
- `app/src/xposed/` is a separate source directory added to main `java.srcDirs`; AGP 9 cannot `create("xposed")` source set and the app is a single `:app` module. Hook classes are never called from app code.
- Room v2 adds fields for uri, mime, html, imagePath, thumbPath, label, sourceLabel, sizeBytes, charCount via `Migration(1,2)`; no data loss. FTS4 stays at title/preview so the virtual table does not need rebuild. Unique index on hash.
- Image copy writes `files/clips/<hash>.<ext>` and 512 px `files/thumbs/<hash>.jpg`. `file://` and payloads over 1 MB use `ParcelFileDescriptor` in the ingest bundle.
- Settings are in `SettingsStore` (SharedPreferences), not DataStore. Retention is selected in Settings and applied at app start and on change.
- Ingest errors are logged with `clipdeck` tag in logcat and returned in the provider bundle; system_server is never blocked and no exception propagates to it.

## 11. Post review notes

- Room is version 3. Migration 2 to 3 adds `Clip.text` and backfills from `preview`. FTS4 stays at title and preview.
- Canonical dedupe uses full text, uri and source package. Self writes carry the source clip id and bump it directly.
- Retention deletes files on disk as well as rows, and input values are clamped.
