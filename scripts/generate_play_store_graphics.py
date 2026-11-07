#!/usr/bin/env python3
"""Generates the Play Store icon (512x512) and feature graphics (1024x500).

Needs: rsvg-convert (brew install librsvg), Pillow, Montserrat font installed.
Reads the localized phone screenshots from play-store-screenshots/<locale>/phone/.
Run from the project root:  python3 scripts/generate_play_store_graphics.py
"""
import base64, io, subprocess, sys
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "play-store-screenshots"
RES = ROOT / "app/src/main/res/drawable"

ROBOT = ("M5,16c0,3.87 3.13,7 7,7s7,-3.13 7,-7v-4L5,12v4zM16.12,4.37l2.1,-2.1 -0.82,-0.83 -2.3,2.31C14.16,3.28 13.12,3 12,3"
         "s-2.16,0.28 -3.09,0.75L6.6,1.44l-0.82,0.83 2.1,2.1C6.14,5.64 5,7.68 5,10v1h14v-1c0,-2.32 -1.14,-4.36 -2.88,-5.63z"
         "M9,9c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1 1,0.45 1,1 -0.45,1 -1,1zM15,9c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1 1,0.45 1,1 -0.45,1 -1,1z")

def data_uri(path, max_h=None, fmt="PNG"):
    im = Image.open(path).convert("RGBA")
    if max_h and im.height > max_h:
        im = im.resize((round(im.width * max_h / im.height), max_h), Image.LANCZOS)
    buf = io.BytesIO(); im.save(buf, fmt)
    return "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()

def icon_group(size):
    """Robot icon drawn in a size x size box (full-bleed square, no rounding)."""
    s = size / 512
    return f"""
  <defs>
    <linearGradient id="ibg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#6D66F7"/><stop offset="0.55" stop-color="#4F46E5"/><stop offset="1" stop-color="#2E2A9B"/>
    </linearGradient>
    <radialGradient id="iglow" cx="0.28" cy="0.18" r="0.75">
      <stop offset="0" stop-color="#A5B4FC" stop-opacity="0.55"/><stop offset="1" stop-color="#A5B4FC" stop-opacity="0"/>
    </radialGradient>
    <linearGradient id="irobot" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="#FFFFFF"/><stop offset="1" stop-color="#DDE3FF"/>
    </linearGradient>
    <filter id="ishadow" x="-120%" y="-80%" width="340%" height="260%"><feDropShadow dx="0" dy="{10*s}" stdDeviation="{14*s}" flood-color="#14126B" flood-opacity="0.55"/></filter>
    <filter id="igreen" x="-50%" y="-300%" width="200%" height="700%"><feGaussianBlur stdDeviation="{7*s}"/></filter>
  </defs>
  <rect width="{size}" height="{size}" fill="url(#ibg)"/>
  <rect width="{size}" height="{size}" fill="url(#iglow)"/>
  <!-- ascending "levels" in the background -->
  <g fill="#FFFFFF" fill-opacity="0.07">
    <rect x="{300*s}" y="{330*s}" width="{64*s}" height="{200*s}" rx="{14*s}"/>
    <rect x="{376*s}" y="{262*s}" width="{64*s}" height="{270*s}" rx="{14*s}"/>
    <rect x="{452*s}" y="{190*s}" width="{64*s}" height="{340*s}" rx="{14*s}"/>
  </g>
  <g transform="translate({256*s - 12*15.2*s},{256*s - 12.2*15.2*s + 6*s}) scale({15.2*s})" filter="url(#ishadow)">
    <path d="{ROBOT}" fill="url(#irobot)"/>
  </g>
  <!-- the "level line" between head and body -->
  <g transform="translate({256*s - 12*15.2*s},{256*s - 12.2*15.2*s + 6*s}) scale({15.2*s})">
    <rect x="4.2" y="11.62" width="15.6" height="0.78" rx="0.39" fill="#34D399" filter="url(#igreen)" opacity="0.9"/>
    <rect x="4.6" y="11.7" width="14.8" height="0.62" rx="0.31" fill="#34D399"/>
  </g>"""

def icon_svg():
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">{icon_group(512)}</svg>'

def phone(img_uri, x, y, w, rot, shadow=True):
    h = round(w * 1920 / 1080)
    b = 7  # bezel
    return f"""
  <g transform="translate({x},{y}) rotate({rot} {w/2} {h/2})" {'filter="url(#pshadow)"' if shadow else ''}>
    <rect x="{-b}" y="{-b}" width="{w+2*b}" height="{h+2*b}" rx="{w*0.15}" fill="#0B0A24"/>
    <rect x="{-b+1.5}" y="{-b+1.5}" width="{w+2*b-3}" height="{h+2*b-3}" rx="{w*0.15-1.5}" fill="none" stroke="#FFFFFF" stroke-opacity="0.22" stroke-width="1.5"/>
    <clipPath id="c{x}{y}"><rect width="{w}" height="{h}" rx="{w*0.15-b+2}"/></clipPath>
    <image href="{img_uri}" width="{w}" height="{h}" clip-path="url(#c{x}{y})" preserveAspectRatio="xMidYMid slice"/>
  </g>"""

TEXT = {
    "en-US": ("Every Android version,", "one tap away"),
    "it-IT": ("Ogni versione di Android,", "a portata di tap"),
}

def feature_svg(locale):
    light = data_uri(OUT / locale / "phone" / "01_list.png", max_h=1100)
    dark = data_uri(OUT / locale / "phone" / "06_list_dark.png", max_h=1100)
    logos = ["seventeen", "sixteen", "fifteen", "fourteen", "thirteen", "twelve"]
    logo_els = ""
    for i, n in enumerate(logos):
        uri = data_uri(RES / f"ic_android_{n}.png", max_h=160)
        cx = 64 + 28 + i * 66
        logo_els += f"""
    <circle cx="{cx}" cy="428" r="29" fill="#FFFFFF" fill-opacity="0.14"/>
    <circle cx="{cx}" cy="428" r="29" fill="none" stroke="#FFFFFF" stroke-opacity="0.28" stroke-width="1.5"/>
    <image href="{uri}" x="{cx-20}" y="{408}" width="40" height="40" preserveAspectRatio="xMidYMid meet"/>"""
    l1, l2 = TEXT[locale]
    return f"""<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="1024" height="500" viewBox="0 0 1024 500">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="#5249EA"/><stop offset="0.5" stop-color="#3B34C4"/><stop offset="1" stop-color="#1B1860"/>
    </linearGradient>
    <radialGradient id="glow1" cx="0.12" cy="0.1" r="0.7"><stop offset="0" stop-color="#A5B4FC" stop-opacity="0.5"/><stop offset="1" stop-color="#A5B4FC" stop-opacity="0"/></radialGradient>
    <radialGradient id="glow2" cx="0.85" cy="0.95" r="0.6"><stop offset="0" stop-color="#34D399" stop-opacity="0.38"/><stop offset="1" stop-color="#34D399" stop-opacity="0"/></radialGradient>
    <filter id="pshadow" x="-30%" y="-20%" width="160%" height="150%"><feDropShadow dx="0" dy="14" stdDeviation="16" flood-color="#0A0830" flood-opacity="0.6"/></filter>
    <filter id="tshadow" x="-10%" y="-20%" width="120%" height="150%"><feDropShadow dx="0" dy="3" stdDeviation="5" flood-color="#14126B" flood-opacity="0.45"/></filter>
    <clipPath id="iconclip"><rect x="64" y="64" width="104" height="104" rx="26"/></clipPath>
  </defs>
  <rect width="1024" height="500" fill="url(#bg)"/>
  <rect width="1024" height="500" fill="url(#glow1)"/>
  <rect width="1024" height="500" fill="url(#glow2)"/>
  <!-- ascending levels, background decoration -->
  <g fill="#FFFFFF" fill-opacity="0.045">
    <rect x="520" y="330" width="84" height="200" rx="18"/>
    <rect x="618" y="250" width="84" height="280" rx="18"/>
    <rect x="716" y="170" width="84" height="360" rx="18"/>
    <rect x="814" y="90" width="84" height="440" rx="18"/>
  </g>

  <!-- phones -->
  {phone(dark, 598, 70, 236, -7)}
  {phone(light, 786, 46, 236, 4.5)}

  <!-- app icon -->
  <g filter="url(#tshadow)">
    <svg x="64" y="64" width="104" height="104" viewBox="0 0 512 512" clip-path="url(#iconclip)">{icon_group(512).replace('id="ibg"','id="fbg"').replace('url(#ibg)','url(#fbg)').replace('id="iglow"','id="fglow"').replace('url(#iglow)','url(#fglow)').replace('id="irobot"','id="frobot"').replace('url(#irobot)','url(#frobot)').replace('id="ishadow"','id="fshadow"').replace('url(#ishadow)','url(#fshadow)').replace('id="igreen"','id="fgreen"').replace('url(#igreen)','url(#fgreen)')}</svg>
  </g>

  <!-- title -->
  <g filter="url(#tshadow)" font-family="Montserrat" font-weight="800" fill="#FFFFFF">
    <text x="62" y="236" font-size="62" letter-spacing="-1">Android</text>
    <text x="62" y="304" font-size="62" letter-spacing="-1">API Levels</text>
  </g>
  <g font-family="Montserrat" font-weight="600" font-size="24" fill="#C7D2FE">
    <text x="64" y="350">{l1}</text>
    <text x="64" y="381" fill="#6EE7B7">{l2}</text>
  </g>
  {logo_els}
</svg>"""

def render(svg, out_png, w, h, flatten=False):
    tmp = Path("/tmp/_play_gfx.svg"); tmp.write_text(svg)
    subprocess.run(["rsvg-convert", "-w", str(w), "-h", str(h), "-o", str(out_png), str(tmp)], check=True)
    # Feature graphic: 24-bit, no alpha. Icon: 32-bit PNG (RGBA), as Play asks.
    Image.open(out_png).convert("RGB" if flatten else "RGBA").save(out_png)

if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    render(icon_svg(), OUT / "play-store-icon-512.png", 512, 512)
    for loc in TEXT:
        (OUT / loc).mkdir(exist_ok=True)
        render(feature_svg(loc), OUT / loc / "feature-graphic-1024x500.png", 1024, 500, flatten=True)
    print("done")
