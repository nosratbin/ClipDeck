"""Build every Clipdeck brand asset from one source: the inked Fold mark + Fredoka Bold wordmark.

Run from the repo root:
    python -I brand/scripts/build_brand.py

The mark is drawn like an inked page: pressure brush outline with a hand wobble,
a dog-eared corner, and a screentone on the fold. Everything is plain filled
paths (no filters, masks or live text), seeded so every run is identical.

Writes brand/*.svg and the Android vector drawables the app ships.
Fredoka is OFL; the TTF in brand/fonts is only used to generate outlines.
"""

import math
import random
from pathlib import Path

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

ROOT = Path(__file__).resolve().parents[2]
BRAND = ROOT / "brand"
RES = ROOT / "android" / "app" / "src" / "main" / "res"
FONT = BRAND / "fonts" / "Fredoka-Bold.ttf"

# Palette: paper, sumi ink, red pencil. Deliberately not the app's cyan accent.
PAPER = "#FBF5EA"
INK = "#1F1A17"
VERMILION = "#E2553A"
TINT = "#F7C6B4"
ICON_BG = "#EFE4D2"
DARK = "#0B0B0C"
SEED = 11


# ---------- brush + tone ----------
def arc(cx, cy, r, a0, a1, n=8):
    return [(cx + r * math.cos(math.radians(a0 + (a1 - a0) * i / n)),
             cy + r * math.sin(math.radians(a0 + (a1 - a0) * i / n))) for i in range(n + 1)]


def resample(pts, step):
    out = [pts[0]]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        n = max(1, int(math.hypot(x1 - x0, y1 - y0) / step))
        out += [(x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n) for i in range(1, n + 1)]
    return out


def wave(n, rng, amp, freq):
    p1, p2, f2 = rng.uniform(0, 6.28), rng.uniform(0, 6.28), freq * rng.uniform(1.7, 2.6)
    return [amp * (0.7 * math.sin(i * freq + p1) + 0.3 * math.sin(i * f2 + p2)) for i in range(n)]


def brush(pts, width, rng, wobble=0.9, pressure=0.22, taper=(0.3, 0.3), overshoot=0.0):
    """Pressure stroke along an open polyline, returned as a closed outline."""
    pts = list(pts)
    if overshoot:
        for end, nxt, at in ((pts[0], pts[1], 0), (pts[-1], pts[-2], len(pts))):
            L = math.hypot(end[0] - nxt[0], end[1] - nxt[1]) or 1
            pts.insert(at, (end[0] + (end[0] - nxt[0]) / L * overshoot, end[1] + (end[1] - nxt[1]) / L * overshoot))
    pts = resample(pts, 2.5)
    n = len(pts)
    wob, pr = wave(n, rng, wobble, 0.08), wave(n, rng, pressure, 0.05)
    left, right = [], []
    for i, (x, y) in enumerate(pts):
        a, b = pts[max(0, i - 1)], pts[min(n - 1, i + 1)]
        L = math.hypot(b[0] - a[0], b[1] - a[1]) or 1
        nx, ny = -(b[1] - a[1]) / L, (b[0] - a[0]) / L
        t = i / (n - 1)
        w = 1.0
        if t < taper[0]:
            w *= 0.25 + 0.75 * math.sin(t / taper[0] * math.pi / 2)
        if t > 1 - taper[1]:
            w *= 0.15 + 0.85 * math.sin((1 - t) / taper[1] * math.pi / 2)
        hw = width / 2 * w * (1 + pr[i])
        cx, cy = x + nx * wob[i], y + ny * wob[i]
        left.append((cx + nx * hw, cy + ny * hw))
        right.append((cx - nx * hw, cy - ny * hw))
    return left + right[::-1]


def poly_d(poly):
    return "M" + " L".join(f"{x:.1f} {y:.1f}" for x, y in poly) + " Z"


def inside(p, poly):
    x, y, c, j = p[0], p[1], False, len(poly) - 1
    for i in range(len(poly)):
        (xi, yi), (xj, yj) = poly[i], poly[j]
        if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi:
            c = not c
        j = i
    return c


def edge_dist(p, poly):
    best = 1e9
    for i in range(len(poly)):
        (ax, ay), (bx, by) = poly[i], poly[(i + 1) % len(poly)]
        dx, dy = bx - ax, by - ay
        t = max(0, min(1, ((p[0] - ax) * dx + (p[1] - ay) * dy) / ((dx * dx + dy * dy) or 1)))
        best = min(best, math.hypot(p[0] - ax - t * dx, p[1] - ay - t * dy))
    return best


def screentone(region, spacing, radius, margin, angle=45):
    """45-degree manga dot screen; a dot is kept only if it fits inside the region."""
    ca, sa = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    cx = sum(p[0] for p in region) / len(region)
    cy = sum(p[1] for p in region) / len(region)
    k = 20
    d = []
    for i in range(-k, k + 1):
        for j in range(-k, k + 1):
            x, y = cx + (i * ca - j * sa) * spacing, cy + (i * sa + j * ca) * spacing
            if inside((x, y), region) and edge_dist((x, y), region) > radius + margin:
                d.append(f"M{x - radius:.1f} {y:.1f} a{radius:g} {radius:g} 0 1 0 {2 * radius:g} 0 a{radius:g} {radius:g} 0 1 0 {-2 * radius:g} 0 Z")
    return "".join(d)


# ---------- the mark (256 grid) ----------
def mark_layers(small=False):
    """Returns {"paper", "flap", "tone", "ink"} path data. small = the cut for 32 px and below."""
    rng = random.Random(SEED)
    # Clockwise from the right shoulder of the clip slot, closed with an inker's overlap.
    outline = (arc(172, 84, 36, -90, 0)
               + [(208, 152), (152, 208)]
               + arc(84, 172, 36, 90, 180)
               + arc(84, 84, 36, 180, 270)
               + [(100, 48), (100, 64), (106, 70), (150, 70), (156, 64), (156, 48), (172, 48), (180, 48.9)])
    flap = [(152, 152), (208, 152), (152, 208)]
    ink_w, crease_w = (11.0, 9.0) if small else (7.5, 6.0)
    wob = 0.4 if small else 0.9
    ink = poly_d(brush(outline, ink_w, rng, wobble=wob, overshoot=7, taper=(0.05, 0.07)))
    ink += poly_d(brush([(206, 152), (152, 152), (152, 206)], crease_w, rng, wobble=wob, overshoot=4))
    return {
        "paper": poly_d(outline),
        "flap": poly_d(flap),
        # Small sizes drop the dots: they would only grey the flap.
        "tone": "" if small else screentone(flap, spacing=7.0, radius=1.9, margin=3.5),
        "ink": ink,
    }


def mark_svg(layers, mode, title):
    """mode: color | ink (one colour, black) | reversed (one colour, white)."""
    body = "\n  ".join(f'<path fill="{f}" d="{d}"/>' for f, d in mark_parts(layers, mode) if d)
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 256 256">\n  <title>{title}</title>\n  {body}\n</svg>\n'


# ---------- wordmark ----------
def wordmark(size, x, baseline, tracking=-8):
    """Fredoka Bold 'clipdeck' as one path, at size px, origin (x, baseline). Returns (d, advance_px)."""
    font = TTFont(FONT)
    gs, cmap, hmtx = font.getGlyphSet(), font.getBestCmap(), font["hmtx"]
    s = size / font["head"].unitsPerEm
    pen = SVGPathPen(gs)
    cursor = 0
    for ch in "clipdeck":
        g = cmap[ord(ch)]
        gs[g].draw(TransformPen(pen, (s, 0, 0, -s, x + cursor * s, baseline)))
        cursor += hmtx[g][0] + tracking
    return pen.getCommands(), (cursor - tracking) * s


def mark_parts(layers, mode):
    """(fill, d) pairs for the mark. mode: color | ink | reversed."""
    if mode == "color":
        # Without dots (small cut) the flap goes solid vermilion so the colour still lands.
        flap = TINT if layers["tone"] else VERMILION
        return [(PAPER, layers["paper"]), (flap, layers["flap"]), (VERMILION, layers["tone"]), (INK, layers["ink"])]
    c = "#000000" if mode == "ink" else "#FFFFFF"
    return [(c, layers["tone"] or layers["flap"]), (c, layers["ink"])]


def lockups(layers, mode, text, label):
    """Horizontal lockup, wordmark and stacked lockup with the mark in `mode` and the words in `text`."""
    def mark_group(tx, ty):
        inner = "".join(f'<path fill="{f}" d="{d}"/>' for f, d in mark_parts(layers, mode) if d)
        return f'<g transform="translate({tx} {ty})">{inner}</g>'

    # Horizontal: ascenders match ~58 % of the mark's visible box (44..212 on the 256 grid).
    size = 132
    asc = 0.74 * size
    baseline = 128 + asc / 2 - 4
    d, adv = wordmark(size, 0, 0)
    tx = 236
    w = int(tx + adv + 40)
    horiz = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} 256">\n  <title>Clipdeck lockup{label}</title>\n  '
             f'{mark_group(0, 0)}\n  <path fill="{text}" transform="translate({tx} {baseline:.1f})" d="{d}"/>\n</svg>\n')
    word = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="-8 {-asc - 8:.0f} {adv + 16:.0f} {asc + 0.26 * size + 16:.0f}">\n'
            f'  <title>Clipdeck wordmark{label}</title>\n  <path fill="{text}" d="{d}"/>\n</svg>\n')
    # Stacked: mark on top, wordmark centred below.
    sw = max(adv, 256) + 64
    stacked = (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {sw:.0f} {256 + asc + 0.26 * size + 24:.0f}">\n'
               f'  <title>Clipdeck lockup, stacked{label}</title>\n  {mark_group((sw - 256) / 2, 0)}\n'
               f'  <path fill="{text}" transform="translate({(sw - adv) / 2:.1f} {240 + asc:.1f})" d="{d}"/>\n</svg>\n')
    return horiz, word, stacked


WEB_MANIFEST = """{
  "name": "Clipdeck",
  "short_name": "Clipdeck",
  "icons": [
    { "src": "icon-192.png", "sizes": "192x192", "type": "image/png" },
    { "src": "icon-512.png", "sizes": "512x512", "type": "image/png" },
    { "src": "maskable-512.png", "sizes": "512x512", "type": "image/png", "purpose": "maskable" }
  ],
  "theme_color": "%s",
  "background_color": "%s",
  "display": "standalone"
}
""" % (ICON_BG, ICON_BG)

HEAD_SNIPPET = """<link rel="icon" href="/favicon.ico" sizes="32x32">
<link rel="icon" href="/favicon.svg" type="image/svg+xml">
<link rel="apple-touch-icon" href="/apple-touch-icon.png">
<link rel="manifest" href="/site.webmanifest">
"""


# ---------- app icon + Android ----------
def icon_svg(layers, scale=0.9, radius=230):
    """Full-colour mark on the paper ground. radius 0 + a smaller scale = maskable (Android/PWA crop it)."""
    k = 1024 / 256 * scale
    off = 512 - 128 * k
    inner = "".join(f'<path fill="{f}" d="{d}"/>' for f, d in mark_parts(layers, "color") if d)
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">\n  <title>Clipdeck app icon</title>\n'
            f'  <rect width="1024" height="1024" rx="{radius}" fill="{ICON_BG}"/>\n'
            f'  <g transform="translate({off:.1f} {off:.1f}) scale({k:.4f})">{inner}</g>\n</svg>\n')


def vector_xml(paths, scale, comment):
    """Android VectorDrawable on the 256 grid. scale shrinks the art into the adaptive-icon safe zone."""
    body = "".join(
        f'\n        <path\n            android:fillColor="{c}"\n            android:pathData="{d}" />'
        for c, d in paths if d
    )
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            f'<!-- {comment} Generated by brand/scripts/build_brand.py: edit the script, not this file. -->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp"\n    android:height="108dp"\n'
            '    android:viewportWidth="256"\n    android:viewportHeight="256">\n'
            f'    <group\n        android:pivotX="128"\n        android:pivotY="128"\n'
            f'        android:scaleX="{scale}"\n        android:scaleY="{scale}">{body}\n    </group>\n</vector>\n')


def main():
    full, small = mark_layers(), mark_layers(small=True)
    out = {
        "logo/clipdeck-mark.svg": mark_svg(full, "color", "Clipdeck mark - The Fold, inked"),
        "logo/clipdeck-mark-black.svg": mark_svg(full, "ink", "Clipdeck mark - one colour"),
        "logo/clipdeck-mark-white.svg": mark_svg(full, "reversed", "Clipdeck mark - reversed"),
        "logo/clipdeck-mark-small.svg": mark_svg(small, "color", "Clipdeck mark - 32 px and below"),
        "logo/clipdeck-mark-small-black.svg": mark_svg(small, "ink", "Clipdeck mark - small, one colour"),
        "icon/clipdeck-app-icon.svg": icon_svg(full),
        "icon/clipdeck-maskable.svg": icon_svg(full, scale=0.66, radius=0),
        "web/favicon.svg": mark_svg(small, "color", "Clipdeck"),
        "web/site.webmanifest": WEB_MANIFEST,
        "web/head-snippet.html": HEAD_SNIPPET,
    }
    # Lockups: colour on light, colour mark + paper words on dark, and one-colour black / white.
    for suffix, mode, text, label in (("", "color", INK, ""), ("-dark", "color", PAPER, " (on dark)"),
                                      ("-black", "ink", "#000000", " (black)"), ("-white", "reversed", "#FFFFFF", " (white)")):
        h, w, s = lockups(full, mode, text, label)
        out[f"logo/clipdeck-lockup{suffix}.svg"] = h
        out[f"logo/clipdeck-wordmark{suffix}.svg"] = w
        out[f"logo/clipdeck-lockup-stacked{suffix}.svg"] = s
    for name, text in out.items():
        (BRAND / name).parent.mkdir(parents=True, exist_ok=True)
        (BRAND / name).write_text(text, encoding="utf-8")

    colored = [("@color/brand_paper", full["paper"]), ("@color/brand_tint", full["flap"]),
               ("@color/brand_vermilion", full["tone"]), ("@color/brand_ink", full["ink"])]
    drawable = RES / "drawable"
    (drawable / "ic_launcher_foreground.xml").write_text(
        vector_xml(colored, 0.74, "Mirrors brand/logo/clipdeck-mark.svg (The Fold, inked)."), encoding="utf-8")
    (drawable / "ic_launcher_monochrome.xml").write_text(
        vector_xml([("@color/ic_launcher_mono", small["flap"]), ("@color/ic_launcher_mono", small["ink"])], 0.74,
                   "Themed-icon silhouette: small cut, one colour."), encoding="utf-8")
    (drawable / "clipdeck_mark.xml").write_text(
        vector_xml(colored, 1.0, "In-app mark (header, empty states)."), encoding="utf-8")
    print("wrote", len(out), "SVGs + 3 drawables")


if __name__ == "__main__":
    main()
