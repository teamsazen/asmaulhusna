#!/bin/sh
# Keep square corners on all README images.
set -eu
cd "$(dirname "$0")/../.."
out=.github/readme/pixel
mkdir -p "$out/row"

magick store/app_icon.png -resize 256x256 -strip "$out/icon.png"

# A fresh checkout already has the README banner. Only replace it after a render.
if [ -f store/listing/out/readme-banner.png ]; then
  cp store/listing/out/readme-banner.png "$out/banner.png"
fi

for i in 01 02 03 04 05 06 07 08; do
  magick "store/playstore/$i.png" -resize 360x640 -strip "$out/row/$i.png"
done
