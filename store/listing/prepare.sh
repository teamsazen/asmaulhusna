#!/bin/sh
# Rebuild the framed phones from the checked-in Pixel 4 XL captures.
set -eu
cd "$(dirname "$0")"
mkdir -p ready composed
for name in hero meanings share flash tasbeeh daily dark search; do
  src="device/pixel/$name.png"
  # Render the shared status bar on the app's top colour at the cleaner's native
  # size. Scale only the bar to the Pixel width, leaving all app pixels intact.
  magick "$src" -crop 1440x1+0+0 +repage -resize 1080x2400! ready/band.png
  python3 tool/cleanbar.py ready/band.png ready/bar.png
  magick ready/bar.png -crop 1080x120+0+0 +repage -resize 1440x160! \
    "$src" -append "ready/$name.png"
done

frame() {
  python3 tool/composite.py "composed/$1.png" "frames/$2.png" "ready/$3.png" ${4:+"ready/$4.png"}
}
frame hero hand-phone hero
frame meanings phone-tilt-left meanings
frame share phone-front share
frame flash phone-front flash
frame tasbeeh phone-front tasbeeh
frame daily phone-tilt-right daily
frame search phone-front search
frame modes phone-pair daily dark

# The feature graphic keeps its original Ar-Rahman photo.
python3 tool/cleanbar.py device/name-rahman-light.png ready/name-rahman-light.png
frame fg phone-tilt-left name-rahman-light
