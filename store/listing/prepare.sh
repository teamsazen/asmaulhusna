#!/bin/sh
# Rebuild the phone screens from the checked-in Android captures.
set -eu
cd "$(dirname "$0")"
mkdir -p ready composed
for name in hero meanings share flash tasbeeh daily dark search favourites; do
  src="device/pixel/$name.png"
  # Render the shared status bar on the app's top colour at the cleaner's native
  # size. Scale only the bar to the Pixel width, leaving all app pixels intact.
  magick "$src" -crop 1440x1+0+0 +repage -resize 1080x2400! ready/band.png
  python3 tool/cleanbar.py ready/band.png ready/bar.png
  magick ready/bar.png -crop 1080x120+0+0 +repage -resize 1440x160! \
    "$src" -append "ready/$name.png"
done

# Centre the 4:5 picture in the visible part of the phone, below the status bar.
magick ready/flash.png -crop 1440x160+0+0 +repage \
  \( device/pixel/picture.png -resize 1440x1800 -background '%[pixel:p{0,0}]' \
     -extent 1440x2942+0-276 \) \
  -append ready/picture.png

# The latest listing uses CSS frames. Keep the photo mockups available for older layouts.
[ "${1:-}" = "--photos" ] || exit 0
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
