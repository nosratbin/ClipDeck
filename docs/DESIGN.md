# Clipdeck - Design System

**Look:** dark by default, light on paper, dense, instrument-like. **Motion:**
Material 3 Expressive, restrained by Emil Kowalski's rules. **Rule:**
expressiveness lives in motion and emphasis, not in color.

## 1. Brand

- **Name:** Clipdeck. Lowercase wordmark `clipdeck` in Fredoka Bold, outlined.
- **Mark:** *The Fold, inked* - a paper card with the clip slot in its top edge
  and a dog-eared corner, drawn as hand-inked line art with a vermilion
  screentone on the fold. Its palette (paper, ink, vermilion) is separate from
  the UI's cyan accent on purpose: the logo is the paper, the UI is the tool.
  Spec, palette and files: `brand/README.md`.
- **Personality:** precise, fast, understated; the logo adds a hand-made warmth.
- **Never:** gradients as decoration, glow, glassmorphism, emoji labels,
  rounded-everything, purple.

## 2. Color

Two modes, dark by default. All values live in `ui/theme/Color.kt`; nothing
else may contain a hex literal. The mockup and the app read the same tokens.

### Dark

| Role | Hex | Use |
|---|---|---|
| `surface` | `#0B0B0C` | App background |
| `surfaceContainerLowest` | `#0E0E10` | Inset wells |
| `surfaceContainerLow` | `#141416` | Rows, cards |
| `surfaceContainer` | `#18181B` | Sheets |
| `surfaceContainerHigh` | `#1F1F23` | Raised controls |
| `surfaceContainerHighest` | `#26262B` | Menus, dialogs |
| `onSurface` | `#F2F2F0` | Primary text |
| `onSurfaceVariant` | `#A0A0A6` | Meta text |
| `outline` | `#3A3A40` | Field borders |
| `outlineVariant` | `#26262B` | Dividers |
| `primary` | `#00B7C9` | Signal cyan: active, selected, capture |
| `onPrimary` | `#111113` | Text on accent |
| `primaryContainer` | `#06363E` | Tonal accent fills |
| `onPrimaryContainer` | `#A5F3FC` | Text on tonal accent |
| `secondary` | `#B8C4A8` | Sage, secondary emphasis |
| `tertiary` | `#F0B37E` | Amber, warnings |
| `error` | `#FF6B6B` | Errors, destructive |

### Light

Warm paper, not grey. The accent stays `#00B7C9` but accent *text* darkens to
`#005E68` so it passes 4.5:1 on paper; a fill always carries `onPrimary` ink.
Elevation is a soft neutral shadow plus a hairline border: the shadow gives
depth, the outline keeps the edge crisp. Never a tinted or colored shadow.

| Role | Hex | Use |
|---|---|---|
| `surface` | `#F6F6F1` | App background |
| `surfaceContainerLowest` | `#FFFFFF` | Inset wells, rows |
| `surfaceContainerLow` | `#FFFFFF` | Rows, cards |
| `surfaceContainer` | `#EEEEE7` | Sheets |
| `surfaceContainerHigh` | `#EEEEE7` | Raised controls |
| `surfaceContainerHighest` | `#FFFFFF` | Menus, dialogs |
| `onSurface` | `#16160F` | Primary text |
| `onSurfaceVariant` | `#5E5E57` | Meta text |
| `outline` | `#DEDED4` | Dividers |
| `outlineVariant` | `#C6C6BA` | Field and card borders |
| `primary` | `#00B7C9` | Signal cyan (same chip, same toast) |
| `onPrimary` | `#111113` | Text on accent |
| `primaryContainer` | `#CFFAFE` | Tonal accent fills |
| `onPrimaryContainer` | `#0C6F78` | Text on tonal accent |
| `accentText` | `#005E68` | Accent as *text/icon* on paper |
| `tertiary` | `#A86400` | Amber, warnings |
| `error` | `#CE3B3B` | Errors, destructive |
| `success` | `#4F7A46` | Capture ok |

**60/30/10:** 60 % surface, 30 % text, 10 % accent. The accent is only for:
active nav item, selected chip, capture-success, pin dot, bubble ring. Never
for large fills except the primary action. An accent fill always carries
`onPrimary` ink - never white text. Accent used as *text* on paper uses
`accentText`, not `primary`.

System mode follows the OS; the in-app switch offers System / Dark / Light and
defaults to Dark.


## 3. Typography

Two families, four sizes, static Regular and Bold font files. No network.

- **Nunito:** Regular and Bold cuts, bundled from `brand/fonts` into `res/font`
and exposed as `ClipdeckFonts.Nunito` (`ui/theme/Type.kt`). Weight 500 renders
as Regular and 600 as Bold. Every timestamp, URL, code body, count and meta
line uses it.
- **Sans:** Fredoka (SIL OFL), the wordmark's family: Regular and Bold only,
bundled as `res/font/fredoka_regular.ttf` / `fredoka_bold.ttf` from
`brand/fonts` and exposed as `ClipdeckFonts.Sans`. Weight 500 renders as
Regular and 600 as Bold. `ClipdeckTypography` applies it to every Material 3 text
style, so plain `Text` gets it too.

| Token | Family | Size / line | Weight | Use |
|---|---|---|---|---|
| `display` | Fredoka | 28 / 34 | 600 | Screen titles, counts |
| `title` | Fredoka | 17 / 24 | 600 | Row headline, section |
| `body` | Fredoka | 14 / 20 | 400 | Content, descriptions |
| `label` | Fredoka | 12 / 16 | 500 | Chips, buttons, meta |
| `meta` | Nunito | 12 / 16 | 400 | Timestamps, URLs, code, counts |

Rules: never more than two lines in a row preview. Truncate with ellipsis at the
end, never in the middle. Numbers in the display style use Nunito figures.

## 4. Icons

The icon family is **Material Symbols Rounded**, the variable font that ships
in Material 3. Bundled as an asset (`res/font/material_symbols_rounded.ttf`) so
it works offline. The Insights nav icon is the outlined `equalizer` vector in
`res/drawable/equalizer_24.xml`. Google's icon set is the source; nobody draws
icons by hand and no emoji ever stands in for an icon - not in rows, not in
toasts, not in settings, not in the empty states.

| Where | Glyph | Notes |
|---|---|---|
| Row type | `description`, `link`, `image`, `code`, `open_in_new` | 20 dp, `onSurfaceVariant` |
| Nav | `schedule` (History), `equalizer` (Insights), `push_pin` (Pinned), `settings` | 22 dp; variable-font icons fill when active |
| Actions | `content_copy`, `content_paste`, `ios_share`, `push_pin`, `delete` | 18 dp |
| Status | `check_circle`, `warning`, `error`, `lock`, `wifi_off` | 16 dp |
| Bubble / tile | `content_copy`, `add` | 24 dp |

Rules:

- The `FILL` axis *is* the state axis for variable-font icons: `0` default,
  `1` for active nav, pinned, and a successful capture. Never fake fill with a
  different asset.
- Weight 400; 600 only where an icon sits next to semibold text at 20 sp+.
- Optical size (`opsz`) equals the rendered dp size. Grade 0.
- Every icon has a `contentDescription`; decorative ones use `null`.
- Icon-only buttons need a 48 dp touch target even when the glyph is 20 dp.

## 5. Spacing and shape

8-point grid: `4, 8, 12, 16, 24, 32, 48`.

| Token | dp |
|---|---|
| `xs` | 4 |
| `sm` | 8 |
| `md` | 12 |
| `lg` | 16 |
| `xl` | 24 |
| `xxl` | 32 |

Radii: `8` chips, `12` row tiles and controls, `16` buttons/fields, `20`
dashboard cards, `28` sheets and the floating bottom bar, `full` pills and the
bubble.

Density: row min-height 64 dp, 16 dp horizontal padding, 8 dp vertical gap
between rows. Touch targets ≥ 48 dp.

Elevation (`ClipTokens.Elevation*`):

| Token | dp | Use |
|---|---|---|
| `ElevationNone` | 0 | flat surfaces, disabled buttons |
| `ElevationRow` | 1 | clip and pinned rows |
| `ElevationCard` | 2 | every `SectionCard`, stat tile, sheet card |
| `ElevationRaised` | 6 | primary buttons (onboarding CTA, Save) |
| `ElevationBar` | 10 | floating bottom bar, open sheet |

Shadows never carry accent color and never replace the hairline border. On
paper they are ambient black (`LightShadowAmbient` / `LightShadowSpot`); on
near-black a black shadow is invisible, so dark mode uses the same geometry
with a low-alpha light halo (`DarkShadowAmbient` / `DarkShadowSpot`). Use
`Modifier.raised(elevation, shape)` so both modes are handled in one place. A
surface that is disabled or static stays at `ElevationNone`, so depth always
means "this sits above the page".

## 6. Motion

Material 3 Expressive `MotionScheme.expressive()` for hero moments,
`MotionScheme.standard()` for list rows. Emil's rules on top:

| Interaction | Motion |
|---|---|
| Button / row press | `scale 0.97`, 160 ms, ease-out, via `Modifier.pressScale` |
| Copy a clip | Swipe / list tap: **no animation**, haptic + toast. Detail sheet: Copy button swaps to "Copied" + `check` for 1.2 s, then back; the sheet stays open and no toast is shown |
| Label / icon / count change (Copy → Copied, Pin ↔ Unpin, onboarding step and icon, header counts, pill text, stat values, settings status and toggle detail) | `SwapText` / `SwapIcon` (`ui/components/ActionSwap.kt`): letters roll up one at a time (25 ms stagger, 280 ms enter, exits at half stagger, 160 ms), icon rolls as one; width glides on a critically damped spring. No blur (API 29 has none) |
| Nav item becomes active | symbol `FILL` 0 → 1 + colour, 160 ms, one spring |
| Pin / unpin | symbol `FILL` 0 → 1, 120 ms + tick haptic |
| Capture lands | single 240 ms pulse on the bubble icon, never a loop |
| Row enter / reorder (list) | `animateItem()`: rows fade in and slide to their new slot on pin, delete or capture; never on scroll |
| Detail sheet | spring, 320 ms spatial; shared element from the tapped row |
| Detail sheet dismiss | drag down, fling, spring back or spring out |
| Bottom sheet | spring open; drag-to-dismiss with spring back; scrim fades in sync |
| Swipe action (copy / pin) | tracks finger 1:1, 0.3x resistance past the threshold; arms at 40 % of row width or a flick (average > 0.11 dp/ms over at least 32 dp); one `GestureThresholdActivate` haptic on arming; tonal reveal bed whose glyph fills and takes the accent once armed; on release the action fires and the row springs home with `MotionScheme.standard()` fast spatial |
| Copied / saved toast | spring enter + spring exit, content-swap not re-layout |
| Filter chip / segmented control | fill and ink cross-fade on the fast effects spring, no layout shift |
| Capture-ok checkmark | draw-on, 160 ms, then settle; not a pop |
| Bubble snap | spring, low bounce (0.15) |
| Onboarding success | expressive spring, one-time only |
| Reduced motion | opacity and colour only, no transforms, no FILL morphs |

**Inspiration: 60fps.design.** Motion language is informed by the 60fps
reference catalog (real apps, frame by frame). We borrow its principles -
spring physics, shared element, sheet morph, staged reveal, press feedback,
state-driven icon morph - and nothing else. What we explicitly do NOT take from
60fps, per this app's restraint and unslop rules: particle disintegration,
confetti, gamification, looping idle animation, parallax, glow, or any motion
on copy / paste / search / scroll. The 60fps site catalogs iOS apps; we ship
Material 3 Expressive on Android, so the mapping is principle, not pixel.
Frame-level timings are not copied; our M3 `MotionScheme` values are the spec.
(Cite: https://60fps.design/)

Never animate: copy, paste, search keystrokes, scroll. Swaps never play on first show (switching tabs), only when a value changes in place. These are 100+ times/day.
Icon animation is a state change, not decoration: if a glyph is not changing
state, it does not move.

## 7. Components

Dashboard screens are **data-first**: a header, then raised cards holding a
chart, a headline metric, or a list. Card surfaces are `surfaceContainerLow`
at `20` dp with a hairline `outlineVariant` border - structure comes from the
card edge, never from a shadow, gradient wash or glow. Spacing between cards
is `8` dp; inside a card `16` dp.

### SectionCard / StatTile
- `SectionCard`: `20` dp radius, `surfaceContainerLow`, hairline border,
  `ElevationCard` shadow, `16` dp inner padding. Every settings group and
dashboard block sits in one.
- `StatTile`: `display` number in semibold, `body` label, `meta` caption. Two
  per row with `8` dp between them.
- `SectionLabel`: uppercase `label` in `onSurfaceVariant`, optional `meta`
  trailing count.

### Week chart
Seven columns, one per day, labelled with the weekday initial and the date.
Every column draws a full-height `surfaceContainerHighest` track, so a quiet
week still reads as seven slots. The fill inside the track is proportional to
that day's captures: `primary` for today, `onSurfaceVariant` for the rest, with
a 14 % floor so a single capture is visible. A day with no captures shows the
bare track.

### MetricBar
Kind label and meta count over an `8` dp `full`-radius track;
the filled portion is `primary`. One row per clip kind that appeared this week.

### ClipRow
- 16 dp horizontal padding, 12 dp radius, `surfaceContainerLow`, hairline
  `outlineVariant` border, `ElevationRow`.
- Leading 20 dp type glyph (text, link, image, code, intent) in a 36 dp
  `surfaceContainerHigh` tile with an 8 dp radius. Image clips show their
  thumbnail cropped into that tile instead, titled `Image · W×H`, with no
  char count in the meta. The detail sheet shows the full image (fit width,
  `RadiusCard`) in place of the text card, and has no Edit action. Copy and
  Share send the stored picture, not the source app's URI.
- Preview: `title` for one line, `body` for the second; `meta` if the content
  is a URL or code.
- Meta: `meta` 12 sp, `onSurfaceVariant`: `app · 2m ago · 240 B`.
- Trailing: pin dot (accent, 6 dp) when pinned; sensitive lock glyph.
- Swipe right → copy; swipe left → pin / unpin. Delete is not on a swipe: it
  lives in the detail sheet, one deliberate tap away. Threshold and motion as
  in section 6. Copy and Pin are also TalkBack custom actions, so nothing is
  swipe-only.
- Press: `scale 0.97`, 160 ms ease-out.
- Multi-select: long-press enters selection; the title row becomes a bar:
  `close` (clears), "N selected", an `All` / `None` pill for the visible
  list, and an error-ink Delete pill. Delete takes two taps like the sheet
  ("Confirm", disarms after 3 s) and reads "Delete all" when every clip is
  selected; pinned clips in the selection are deleted too. While selecting,
  a tap toggles a row, swiping is off, the leading tile shows
  `check_circle` / `radio_button_unchecked`, and a checked row gets
  `surfaceContainerHigh` with a 2 dp primary border. Back clears the selection.

### Choice chip
Pill, `surfaceContainerHigh` → `primary` fill with `onPrimary` ink when
selected. Used for the history filters, theme and retention. Horizontally
scrollable; never wraps to a second line.

### Search bar
M3 Expressive search bar, 56 dp, `surfaceContainerHigh`, hairline
`outlineVariant` border that becomes a 2 dp `primary` ring on focus.
Debounce 200 ms. Recent queries as suggestion chips when empty.

### Detail sheet
28 dp top corners, drag handle, app background so the cards inside keep the
dashboard elevation step. Opens fully expanded. Order:
1. Header: kind tile, `meta` "KIND" + "2h ago · source", pin pill if pinned.
2. Title, `title` size, `meta` when the clip is a link or code.
3. Body: the only scrolling region, height capped by the sheet. Selectable text
   with no line limit, so a 1000-line clip scrolls inside the card while the
   header and actions stay put. Hidden when the content equals the title.
4. Metrics card: Characters, Size (binary clips only), Source, Captured -
   label left, `meta` value right, hairline dividers.
5. Pinned action bar: a full-width filled Copy button, then four equal tonal
   actions: Edit, Pin/Unpin, Share, Delete (error ink).
6. Copy and Save are stateful buttons: idle → (loading) → success / error, in
   place. A leading slot swaps icon / spinner / check / cross and grows from
   zero width; the label rolls letter by letter. The spinner appears only if
   the work takes over 150 ms. Error is tonal with error ink. Copy holds
   "Copied" / "Copy failed" for 1.2 s. Save shows "Saved" for 0.9 s, then
   returns to the view mode with the new text; the sheet stays open.
7. Delete is stateful too and takes two taps: the first arms it (`delete_forever`
   filled, "Confirm", tick haptic) and it disarms by itself after 3 s; the second
   runs it: ("Deleting" spinner if slow) → "Deleted" + check, reject haptic,
   then the sheet closes after 0.7 s. On failure it shows "Failed" + cross for
   1.2 s and the sheet stays open.

### Editing a clip
Edit swaps the body for a `BasicTextField` at the same sheet height - no second
screen. The bar becomes Cancel / Save; Save is disabled while the draft is
blank or unchanged, and Cancel while a save is in flight. Saving rewrites title, preview, text and character count in
place and refreshes the FTS row through the existing update trigger. The hash is
deliberately not recomputed: it is the ingest dedupe identity, not a content
fingerprint.

Long content rule: the header (kind, age, source, pin) and the action bar never
scroll. Only the body scrolls, in both view and edit mode, and the sheet is
`imePadding()`-aware so Save stays above the keyboard.

### Status card
Used in onboarding and settings. Four rows with a 16 dp dot: root, Zygisk,
Vector, module. Accent = ok, amber = needs action, red = blocked. Tapping a
failing row opens the exact fix.

### Accordion
A stack of rows that reads as one card (`surfaceContainerLow`, hairline,
`RadiusCard` at the ends, square joins). Row: optional leading icon or dot,
`titleSmall` title, meta trailing summary (a SwapText, so it rolls when the
value changes), chevron. Opening a row lifts it out: it gets its own
`RadiusCard` corners and a `SpacingMd` gap above and below, and its neighbours
round off where they were joined. Height, gap, corners and the 180° chevron turn
all run on `defaultSpatialSpec` (expressive), so rows below move on the same
curve; the body fades on `fastEffectsSpec`. One row open at a time; tap the open
row to close it. Gap and radius are clamped at 0 so overshoot never inverts
them. TalkBack: role Button, "Expand"/"Collapse" action, "Expanded"/"Collapsed"
state. Use it for set-and-forget settings and explanations; keep switches one
tap away, never inside an accordion.

### Bubble
48 dp circle, `surfaceContainerHighest`, 2 dp accent ring, drag with momentum,
snap to nearest edge. Tap → compact sheet (last 8 clips + search field).

### Empty state
Mark watermark at 12 % opacity, one-line explanation, one CTA. No illustrations
of people. History: no results → "Clear search"; empty filter → "Show all";
nothing captured → no CTA (the action is copying in another app).

## 8. Screens

| Screen | Contents |
|---|---|
| History | Clips only: header with counts, search, chips, date groups (uppercase label + meta count) and clip cards. Each count appears once: no extra "total" label. No charts. |
| Insights | The dashboard: 7-day capture chart, weekly headline with accent numbers and kind bars, today / best day / kept / pinned tiles, all-time kind mix |
| Search | Full-screen, keyboard up, recent chips, results |
| Pinned | Header, hero card with the pinned count, stat tiles (oldest pin, pinned bytes), pinned cards with Copy/Unpin; empty state = 12 % mark watermark + Browse history |
| Detail sheet | As above |
| Settings | Header, status hero (label + `n/5` checks, per-check dots and detail), stat tiles (clips stored, bytes on device), behaviour toggles (capture, bubble), Preferences Accordion: Theme, Retention, Excluded apps, Backup, each with its current value as the trailing summary |
| Onboarding | 3 steps: progress segments, step icon, display title, body; step 1 has a "Grant notifications" pill, and a filled accent Continue / Start capture button with `ElevationRaised` |
| Quick sheet | Bubble overlay, 8 clips, search |

Bottom navigation: a floating bar - `surfaceContainerLow`, `28` dp radius,
hairline border, `ElevationBar` shadow, 64 dp tall, `16` dp side margins over
the navigation-bar inset. History, Insights, Pinned, Settings split the width
evenly. Active item = accent icon + label; inactive = `onSurfaceVariant`. No
pill behind the active item, no FAB.

## 9. States

Every list screen defines: loading (skeleton rows, no spinner), empty (guidance
+ CTA), error (what failed + retry), populated, and "capture paused" banner.

## 10. Accessibility

- - Contrast at least 4.5:1 for body, 3:1 for large text and icons.
- TalkBack: rows announce "Text clip, from Chrome, 2 minutes ago", actions
  announce state ("Pinned").
- No color-only meaning: pin has a dot + content description.
- - Dynamic type: clamp to 1.3x so dense rows stay usable.
- Haptics: copy = light, pin = tick, delete = reject.

## 11. Android implementation status

- Theme tokens in `android/app/src/main/java/com/clipdeck/app/ui/theme/`: `Color.kt`, `ClipTokens.kt`, `ClipdeckTheme.kt`. Dark and light, `MotionScheme.expressive()`. All hex lives in `Color.kt`; Compose uses no raw colors or spacing.
- Launcher icon is an Android vector drawable (`res/drawable/ic_launcher_foreground.xml`) on the paper ground (`ic_launcher_background`), with a monochrome themed variant; the in-app `Mark` draws `res/drawable/clipdeck_mark.xml`. All three are generated by `brand/scripts/build_brand.py` from the same art as `brand/logo/clipdeck-mark.svg`. No raster logo asset ships.
- Icons in Compose use the bundled Material Symbols Rounded variable font (`res/font/material_symbols_rounded.ttf`) through `ui/icons/Symbols.kt`. `AnimatedSymbol` animates the `FILL` axis and tint on state change only. No emoji and no hand-drawn icons.
- Screens: History (search, chips, date groups, swipe copy/pin, detail sheet), Pinned, Settings (status card, retention, exclusions, theme), 3-step onboarding, empty and loading states.
- Capture: Vector via libxposed API 102, signature-guarded provider, sha-256 dedupe, self-write bump, image copy and thumbnail, retention. See `ARCHITECTURE.md` and `ROADMAP.md`.
