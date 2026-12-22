#!/bin/sh
# GitHub strips CSS. Round only the four outside corners of the screenshot grid.
# The full-size Play Store uploads stay square.
set -eu
cd "$(dirname "$0")/../.."
out=.github/readme/pixel
mkdir -p "$out/row"

magick store/app_icon.png \
  \( -size 512x512 xc:black -fill white -draw 'roundrectangle 0,0 511,511 64,64' \) \
  -alpha off -compose CopyOpacity -composite -resize 256x256 -strip "$out/icon.png"

# A fresh checkout already has the README banner. Only replace it after a render.
if [ -f store/listing/out/readme-banner.png ]; then
  magick store/listing/out/readme-banner.png \
    \( +clone -alpha extract -fill black -colorize 100 -fill white \
       -draw 'roundrectangle 0,0 %[fx:w-1],%[fx:h-1] 20,20' \) \
    -alpha off -compose CopyOpacity -composite -strip "$out/banner.png"
fi

for i in 01 02 03 04 05 06 07 08; do
  # Extend the mask beyond the inner edges so every seam stays opaque.
  case "$i" in
    01) corners="0,0 387,667" ;;
    04) corners="-28,0 359,667" ;;
    05) corners="0,-28 387,639" ;;
    08) corners="-28,-28 359,639" ;;
    *)  magick "store/playstore/$i.png" -resize 360x640 -strip "$out/row/$i.png"
        continue ;;
  esac
  magick "store/playstore/$i.png" -resize 360x640 \
    \( -size 360x640 xc:black -fill white -draw "roundrectangle $corners 28,28" \) \
    -alpha off -compose CopyOpacity -composite -strip "$out/row/$i.png"
done
