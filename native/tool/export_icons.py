#!/usr/bin/env python3
"""Exports the launcher icons from the masters in native/brand/.

    python3 native/tool/export_icons.py

One icon per master, chosen in Settings (LauncherIcon.kt): app-icon-porcelain.png is the default
ic_launcher and is recoloured for ic_launcher_green, _pink and _purple; app-icon-light.svg is
ic_launcher_light, app-icon-gold.svg ic_launcher_gold. Each gets, in res/mipmap-<density>/, the adaptive background and
foreground layers (108 dp; the foreground at 66% so launcher masks keep the lettering)
and the legacy square icon for Android 7, plus its adaptive-icon XML in
mipmap-anydpi-v26/. The default icon also exports a monochrome layer and the Play PNG.

Uses ImageMagick for the porcelain (its colours also need pip install numpy pillow) and headless Chrome + cwebp for the SVGs (brew install webp).
"""
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
BRAND = ROOT / "brand"
RES = ROOT / "app/src/main/res"
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
MASTERS = {"app-icon-light.svg": "ic_launcher_light", "app-icon-gold.svg": "ic_launcher_gold"}
ADAPTIVE = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
  <background android:drawable="@mipmap/{0}_background"/>
  <foreground android:drawable="@mipmap/{0}_foreground"/>
  <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>
</adaptive-icon>
"""


def layers(svg: str) -> dict[str, str]:
    """Splits a master into the full icon, its background and its 66% foreground."""
    head, body = svg.split("</defs>", 1)
    body = body.replace("</svg>", "")
    bg = re.search(r'<rect width="256" height="256" fill="url\(#bg\)"/>', body).group(0)
    art = body.replace(bg, "")
    fore = f'<g transform="translate(128 128) scale(.66) translate(-128 -128)">{art}</g>'
    return {
        "": svg,
        "_background": f"{head}</defs>{bg}</svg>",
        "_foreground": f"{head}</defs>{fore}</svg>",
    }


def render(svg: str, size: int, out: Path, tmp: Path) -> None:
    page = tmp / "icon.html"
    page.write_text(
        "<!DOCTYPE html><html><body style='margin:0;background:transparent'>"
        f"<img src='icon.svg' width='{size}' height='{size}' style='display:block'></body></html>"
    )
    (tmp / "icon.svg").write_text(svg)
    png = tmp / "icon.png"
    subprocess.run(
        [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
         "--default-background-color=00000000", f"--window-size={size},{size}",
         f"--screenshot={png}", page.as_uri()],
        check=True, capture_output=True,
    )
    subprocess.run(["cwebp", "-quiet", "-lossless", "-exact", str(png), "-o", str(out)], check=True)


# Porcelain colours: OKLCH hue, lightness of the ink, chroma against the cobalt's.
TINTS = {"green": (158, .41, .52), "pink": (0, .50, .95), "purple": (300, .37, .95)}


def tint_porcelain(name: str, out: Path) -> None:
    """Turns the cobalt lettering and tulips to another colour, keeping the brush shading.
    The ivory and gold stay; the leaves turn green on the green tile only."""
    import numpy as np
    from PIL import Image

    m1 = np.array([[.4122214708, .5363325363, .0514459929], [.2119034982, .6806995451, .1073969566], [.0883024619, .2817188376, .6299787005]])
    m2 = np.array([[.2104542553, .7936177850, -.0040720468], [1.9779984951, -2.4285922050, .4505937099], [.0259040371, .7827717662, -.8086757660]])
    rgb = np.asarray(Image.open(BRAND / "app-icon-porcelain.png").convert("RGB")) / 255
    lab = np.cbrt(np.where(rgb <= .04045, rgb / 12.92, ((rgb + .055) / 1.055) ** 2.4) @ m1.T) @ m2.T
    light, chroma = lab[..., 0], np.hypot(lab[..., 1], lab[..., 2])
    hue = np.degrees(np.arctan2(lab[..., 2], lab[..., 1])) % 360

    def ramp(x, a, b):
        return np.clip((x - a) / (b - a), 0, 1)

    def to_rgb(l, c, h):
        c, h = c.copy(), np.radians(h)
        for _ in range(40):  # less chroma until every pixel fits sRGB
            lin = (np.stack([l, c * np.cos(h), c * np.sin(h)], -1) @ np.linalg.inv(m2).T) ** 3 @ np.linalg.inv(m1).T
            outside = ((lin < -1e-4) | (lin > 1.0001)).any(-1)
            if not outside.any():
                break
            c = np.where(outside, c * .95, c)
        lin = np.clip(lin, 0, 1)
        return np.where(lin <= .0031308, lin * 12.92, 1.055 * lin ** (1 / 2.4) - .055)

    target_hue, ink, strength = TINTS[name]
    coloured = ramp(chroma, .008, .03)
    blue = ramp(hue, 238, 248) * (1 - ramp(hue, 300, 320)) * coloured
    result = to_rgb(light + blue * (ink - .285) * (1 - light) / (1 - .285), chroma * (1 + blue * (strength - 1)), (target_hue + (hue - 264.6) * .4) % 360)
    result = rgb * (1 - blue[..., None]) + result * blue[..., None]
    if name == "green":
        leaf = (ramp(hue, 165, 180) * (1 - ramp(hue, 238, 248)) * coloured)[..., None]
        result = result * (1 - leaf) + to_rgb(light, chroma, np.full_like(hue, 152)) * leaf
    Image.fromarray((result * 255 + .5).astype("uint8")).save(out)


def export_porcelain(source: Path = BRAND / "app-icon-porcelain.png", name: str = "ic_launcher") -> None:
    """Keep the whole tile in Android's 72 dp viewport, bleeding its edges into the overscan."""
    default = name == "ic_launcher"
    def export(out, *args):
        subprocess.run(["magick", str(source), *args, "-strip", str(out)], check=True)

    if default:
        export("PNG32:" + str(ROOT.parent / "store/app_icon.png"), "-resize", "512x512")
    for density, scale in DENSITIES.items():
        out = RES / f"mipmap-{density}"
        side = round(108 * scale)
        size = f"{side}x{side}"
        visible = round(72 * scale)
        inset = (side - visible) // 2
        export(out / f"{name}.webp", "-resize", str(round(48 * scale)), "-quality", "96")
        export(out / f"{name}_background.webp", "-resize", "1x1", "-scale", size)
        export(out / f"{name}_foreground.webp", "-resize", str(visible), "-virtual-pixel", "edge",
               "-set", "option:distort:viewport", f"{size}-{inset}-{inset}", "-distort", "SRT", "0",
               "+repage", "-quality", "97")
        if not default:
            continue
        # Theme the lettering alone. Exclude the four floral corners before extracting the ink.
        export(out / "ic_launcher_porcelain_mono.webp",
               "-channel", "R", "-separate", "+channel", "-level", "24%,82%", "-negate",
               "-fill", "black", "-draw",
               "rectangle 0,0 1254,145 rectangle 0,975 1254,1254 "
               "rectangle 0,0 187,1254 rectangle 1040,0 1254,1254 "
               "rectangle 0,0 510,475 rectangle 813,0 1254,310 rectangle 0,910 370,1254",
               "-alpha", "copy", "-channel", "RGB", "-evaluate", "set", "100%", "+channel",
               "-resize", str(visible), "-background", "none", "-gravity", "center", "-extent", size,
               "-define", "webp:lossless=true")
    xml = ADAPTIVE.format(name).replace("ic_launcher_monochrome", "ic_launcher_porcelain_mono")
    (RES / f"mipmap-anydpi-v26/{name}.xml").write_text(xml)


def main() -> None:
    if not sys.argv[1:] or "app-icon-porcelain.png" in sys.argv[1:]:
        export_porcelain()
        with tempfile.TemporaryDirectory() as t:
            for colour in TINTS:
                tint_porcelain(colour, Path(t) / f"{colour}.png")
                export_porcelain(Path(t) / f"{colour}.png", f"ic_launcher_{colour}")
        if sys.argv[1:] == ["app-icon-porcelain.png"]:
            return
    if not Path(CHROME).exists() or not shutil.which("cwebp"):
        sys.exit("Needs Google Chrome and cwebp (brew install webp).")
    with tempfile.TemporaryDirectory() as t:
        tmp = Path(t)
        only = sys.argv[1:]  # optional: export just these masters
        for master, name in MASTERS.items():
            if only and master not in only:
                continue
            parts = layers((BRAND / master).read_text())
            for density, scale in DENSITIES.items():
                out = RES / f"mipmap-{density}"
                for suffix, svg in parts.items():
                    size = round((48 if suffix == "" else 108) * scale)
                    render(svg, size, out / f"{name}{suffix}.webp", tmp)
            (RES / "mipmap-anydpi-v26" / f"{name}.xml").write_text(ADAPTIVE.format(name))
            print(f"{master} → {name}")


if __name__ == "__main__":
    main()
