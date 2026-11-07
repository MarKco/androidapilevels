#!/usr/bin/env python3
"""Generate the adaptive launcher icons that show the current device API level.

Each icon is the Play Store robot (white, on an indigo gradient) with the API level
written in its belly. Outputs, under app/src/main/res:
  drawable-nodpi/ic_launcher_bg.png            shared adaptive background
  drawable-nodpi/ic_launcher_<variant>_fg.png  foreground (robot + number)
  drawable-nodpi/ic_launcher_<variant>_mono.png themed-icon silhouette (number cut out)
  drawable-v26/ic_launcher_<variant>.xml        adaptive-icon wrappers

Needs: Pillow and rsvg-convert (brew install librsvg). Run from anywhere:
  python3 scripts/generate_dynamic_launcher_icons.py
"""
from __future__ import annotations

import io
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
RES_DIR = ROOT / "app" / "src" / "main" / "res"
DRAWABLE_NODPI = RES_DIR / "drawable-nodpi"
DRAWABLE_V26 = RES_DIR / "drawable-v26"
FONT_PATH = RES_DIR / "font" / "montserrat_bold.ttf"

LEVELS = list(range(26, 41))          # minSdk 26 .. latest known
ICON_SIZE = 432                       # 108dp @ 4x
ROBOT_SCALE = 10.6                    # px per glyph unit: keeps antennas inside the 66dp safe zone
NUMBER_COLOR = "#3B34C4"

# Material "android" glyph, 24x24 viewBox (same one used for the Play Store icon).
ROBOT_PATH = (
    "M5,16c0,3.87 3.13,7 7,7s7,-3.13 7,-7v-4L5,12v4zM16.12,4.37l2.1,-2.1 -0.82,-0.83 -2.3,2.31C14.16,3.28 13.12,3 12,3"
    "s-2.16,0.28 -3.09,0.75L6.6,1.44l-0.82,0.83 2.1,2.1C6.14,5.64 5,7.68 5,10v1h14v-1c0,-2.32 -1.14,-4.36 -2.88,-5.63z"
    "M9,9c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1 1,0.45 1,1 -0.45,1 -1,1zM15,9c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1 1,0.45 1,1 -0.45,1 -1,1z"
)
# Belly geometry in glyph units: flat top at y=12, half circle (r=7) below y=16.
BELLY_CENTER = (12.0, 17.2)

_ROBOT_TRANSFORM = (
    f"translate({ICON_SIZE / 2 - 12 * ROBOT_SCALE},{ICON_SIZE / 2 - 12.22 * ROBOT_SCALE}) scale({ROBOT_SCALE})"
)


def rsvg(svg: str) -> Image.Image:
    try:
        out = subprocess.run(
            ["rsvg-convert", "-w", str(ICON_SIZE), "-h", str(ICON_SIZE)],
            input=svg.encode(), stdout=subprocess.PIPE, check=True,
        ).stdout
    except FileNotFoundError:
        sys.exit("rsvg-convert not found: brew install librsvg")
    return Image.open(io.BytesIO(out)).convert("RGBA")


def svg_wrap(body: str, defs: str = "") -> str:
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{ICON_SIZE}" height="{ICON_SIZE}" '
            f'viewBox="0 0 {ICON_SIZE} {ICON_SIZE}"><defs>{defs}</defs>{body}</svg>')


def background_image() -> Image.Image:
    s = ICON_SIZE / 512
    defs = f"""
      <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
        <stop offset="0" stop-color="#6D66F7"/><stop offset="0.55" stop-color="#4F46E5"/><stop offset="1" stop-color="#2E2A9B"/>
      </linearGradient>
      <radialGradient id="glow" cx="0.28" cy="0.18" r="0.75">
        <stop offset="0" stop-color="#A5B4FC" stop-opacity="0.55"/><stop offset="1" stop-color="#A5B4FC" stop-opacity="0"/>
      </radialGradient>"""
    body = f"""
      <rect width="{ICON_SIZE}" height="{ICON_SIZE}" fill="url(#bg)"/>
      <rect width="{ICON_SIZE}" height="{ICON_SIZE}" fill="url(#glow)"/>
      <g fill="#FFFFFF" fill-opacity="0.07">
        <rect x="{300*s}" y="{330*s}" width="{64*s}" height="{200*s}" rx="{14*s}"/>
        <rect x="{376*s}" y="{262*s}" width="{64*s}" height="{270*s}" rx="{14*s}"/>
        <rect x="{452*s}" y="{190*s}" width="{64*s}" height="{340*s}" rx="{14*s}"/>
      </g>"""
    return rsvg(svg_wrap(body, defs))


def robot_image(mono: bool) -> Image.Image:
    """Robot on transparent canvas. Foreground: white gradient + shadow + emerald level line."""
    if mono:
        body = f'<g transform="{_ROBOT_TRANSFORM}"><path d="{ROBOT_PATH}" fill="#000000"/></g>'
        return rsvg(svg_wrap(body))
    defs = f"""
      <linearGradient id="robot" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#DDE3FF"/>
      </linearGradient>
      <filter id="shadow" x="-120%" y="-80%" width="340%" height="260%">
        <feDropShadow dx="0" dy="3.2" stdDeviation="4.5" flood-color="#14126B" flood-opacity="0.5"/>
      </filter>
      <filter id="green" x="-50%" y="-300%" width="200%" height="700%"><feGaussianBlur stdDeviation="2.2"/></filter>"""
    body = f"""
      <g transform="{_ROBOT_TRANSFORM}" filter="url(#shadow)"><path d="{ROBOT_PATH}" fill="url(#robot)"/></g>
      <g transform="{_ROBOT_TRANSFORM}">
        <rect x="4.2" y="11.62" width="15.6" height="0.78" rx="0.39" fill="#34D399" filter="url(#green)" opacity="0.5"/>
        <rect x="4.6" y="11.7" width="14.8" height="0.62" rx="0.31" fill="#34D399"/>
      </g>"""
    return rsvg(svg_wrap(body, defs))


def font_for(text: str) -> ImageFont.FreeTypeFont:
    size = 54 if len(text) >= 3 else 78       # "API" is wider than two digits
    return ImageFont.truetype(str(FONT_PATH), size=size)


def belly_center_px() -> tuple[float, float]:
    ox = ICON_SIZE / 2 - 12 * ROBOT_SCALE
    oy = ICON_SIZE / 2 - 12.22 * ROBOT_SCALE
    return ox + BELLY_CENTER[0] * ROBOT_SCALE, oy + BELLY_CENTER[1] * ROBOT_SCALE


def create_foreground(text: str) -> Image.Image:
    img = robot_image(mono=False)
    ImageDraw.Draw(img).text(belly_center_px(), text, font=font_for(text), fill=NUMBER_COLOR, anchor="mm")
    return img


def create_monochrome(text: str) -> Image.Image:
    """Themed icon: opaque silhouette with the number punched out as transparency."""
    img = robot_image(mono=True)
    alpha = img.getchannel("A")
    ImageDraw.Draw(alpha).text(belly_center_px(), text, font=font_for(text), fill=0, anchor="mm")
    img.putalpha(alpha)
    return img


def adaptive_xml(fg: str, mono: str) -> str:
    return f'''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_bg" />
    <foreground android:drawable="@drawable/{fg}" />
    <monochrome android:drawable="@drawable/{mono}" />
</adaptive-icon>
'''


def main() -> None:
    DRAWABLE_NODPI.mkdir(parents=True, exist_ok=True)
    DRAWABLE_V26.mkdir(parents=True, exist_ok=True)
    background_image().save(DRAWABLE_NODPI / "ic_launcher_bg.png")

    variants = {"ic_launcher_default": "API"}
    variants.update({f"ic_launcher_api_{level}": str(level) for level in LEVELS})
    for name, text in variants.items():
        create_foreground(text).save(DRAWABLE_NODPI / f"{name}_fg.png")
        create_monochrome(text).save(DRAWABLE_NODPI / f"{name}_mono.png")
        (DRAWABLE_V26 / f"{name}.xml").write_text(adaptive_xml(f"{name}_fg", f"{name}_mono"), encoding="utf-8")
    print(f"generated {len(variants)} icons")


if __name__ == "__main__":
    main()
