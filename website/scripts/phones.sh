#!/bin/sh
# The website's phones: the Pixel captures in store/listing/device/pixel/ (no status bar, and
# the gesture handle cut off) in the real phone frame, saved to public/img/phone/<name>.webp.
# Needs ImageMagick and python3 with numpy, opencv-python-headless and pillow (PYTHON=… to choose one).
set -eu
cd "$(dirname "$0")/.."
L=../store/listing
TMP=$(mktemp -d)
mkdir -p public/img/phone
frame() {
  src="$L/device/pixel/$1.png"
  h=$(magick identify -format %h "$src")
  keep=$((h - 75))
  # Fill the frame's 1440x3200 screen with the app's own top and bottom colours.
  top=$(((3200 - keep) * 55 / 100))
  magick \( "$src" -crop 1440x1+0+0 +repage -resize 1440x$top! \) \
    \( "$src" -crop 1440x$keep+0+0 +repage \) \
    \( "$src" -crop 1440x1+0+$((keep - 1)) +repage -resize 1440x$((3200 - keep - top))! \) -append "$TMP/$1.png"
  "${PYTHON:-python3}" "$L/tool/composite.py" "$TMP/$1-f.png" "$L/frames/phone-front.png" "$TMP/$1.png" >/dev/null
  magick "$TMP/$1-f.png" -crop 1510x3040+265+30 +repage -resize 780x -quality 84 -define webp:alpha-quality=90 "public/img/phone/$1.webp"
}
for n in daily dark hero meanings flash tasbeeh search favourites; do frame $n & done
wait
rm -rf "$TMP"
