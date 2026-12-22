#!/bin/sh
# Render eight screenshots, the Play feature graphic and the 2x README banner.
# Needs Google Chrome. Phone screens come from ready/ (see README.md).
set -e
cd "$(dirname "$0")"
CHROME="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
mkdir -p out
profile=$(mktemp -d)
trap 'rm -rf "$profile"' EXIT

shoot() { # id width height scale file
  "$CHROME" --user-data-dir="$profile" --no-first-run --use-mock-keychain --headless=new --disable-gpu --hide-scrollbars --allow-file-access-from-files \
    --run-all-compositor-stages-before-draw --virtual-time-budget=4000 \
    --force-device-scale-factor="$4" --window-size="$2,$3" \
    --screenshot="$profile/$5" "file://$PWD/index.html#$1" >/dev/null 2>&1
  magick "$profile/$5" -strip "PNG24:out/$5"
}
if [ "${1:-}" != "--banner" ]; then
  for i in 1 2 3 4 5 6 7 8; do shoot "s$i" 1080 1920 1.5 "0$i.png"; done
fi
shoot fg 1024 500 1 feature-graphic.png
shoot readme 1024 500 2 readme-banner.png
ls out
