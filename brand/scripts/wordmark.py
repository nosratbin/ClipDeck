"""Outline the Clipdeck wordmark from Google Sans Code.

Run from the repo root:
    python brand/scripts/wordmark.py

Writes brand/clipdeck-wordmark.svg and brand/clipdeck-lockup.svg.
Google Sans Code is OFL; the TTF in brand/fonts is only used to generate paths.
"""

from pathlib import Path

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.ttLib import TTFont

ROOT = Path(__file__).resolve().parents[2]
FONT = ROOT / "brand" / "fonts" / "GoogleSansCode-SemiBold.ttf"
TEXT = "clipdeck"
SIZE = 112
TRACKING_PX = -2.0
INK = "#F2F2F0"

font = TTFont(FONT)
upem = font["head"].unitsPerEm
cmap = font.getBestCmap()
glyphs = font.getGlyphSet()
scale = SIZE / upem
tracking_units = TRACKING_PX / scale

x = 0.0
outlines: list[tuple[float, str]] = []
for char in TEXT:
    name = cmap[ord(char)]
    pen = SVGPathPen(glyphs)
    glyphs[name].draw(pen)
    outlines.append((x, pen.getCommands()))
    x += glyphs[name].width + tracking_units

width_units = x - tracking_units
width_px = width_units * scale

paths = "\n    ".join(
    f'<path transform="translate({gx:.2f} 0)" d="{d}"/>' for gx, d in outlines
)

wordmark = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width_px:.2f} 160" width="{width_px:.2f}" height="160" role="img" aria-label="clipdeck">
  <title>clipdeck wordmark</title>
  <g fill="{INK}" transform="translate(0 128) scale({scale:.8f} {-scale:.8f})">
    {paths}
  </g>
</svg>
"""
(ROOT / "brand" / "clipdeck-wordmark.svg").write_text(wordmark, encoding="utf-8")

lockup = f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 880 280" width="880" height="280" role="img" aria-label="Clipdeck">
  <title>Clipdeck lockup</title>
  <g transform="translate(24 24) scale(0.28)">
    <rect x="216" y="216" width="656" height="656" rx="150" fill="#1E1E23"/>
    <rect x="184" y="184" width="656" height="656" rx="150" fill="#2A2A30"/>
    <path fill="#00B7C9" fill-rule="evenodd"
          d="M302 152 H658 A150 150 0 0 1 808 302 V658 A150 150 0 0 1 658 808 H302 A150 150 0 0 1 152 658 V302 A150 150 0 0 1 302 152 Z
             M360 152 V224 Q360 240 376 240 H584 Q600 240 600 224 V152 Z"/>
  </g>
  <g fill="{INK}" transform="translate(288 168) scale({scale:.8f} {-scale:.8f})">
    {paths}
  </g>
</svg>
"""
(ROOT / "brand" / "clipdeck-lockup.svg").write_text(lockup, encoding="utf-8")

print(f"wordmark width: {width_px:.1f}px, scale {scale:.6f}, units/em {upem}")
