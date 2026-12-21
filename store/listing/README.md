# Google Play screenshots

[Preview all eight screenshots](preview.html) · [Upload files](../playstore/) · [Alt text](../playstore/alt-text.txt)

The phone screenshots are 1620 × 2880 RGB PNGs, numbered in upload order.
The first three show the 99 Names, English and Urdu meanings, and sharing a
Name as a picture. The feature graphic is a separate 1024 × 500 image.

## Rebuild

Use Python 3 with NumPy, OpenCV and Pillow, plus Google Chrome and ImageMagick.
Put the [full Google Sans variable font](../../native/tool/fonts_src/README.md)
in `native/tool/fonts_src/`. From `store/listing/`, run

```sh
./prepare.sh
./render.sh
cp out/0[1-8].png ../playstore/
./readme-images.sh
```

The preparation script adds clean status bars in `ready/` and maps the screens
onto the photo frames in `composed/`. Only the cover uses the hand-held frame.
Open `index.html#s3` to inspect a single panel. The renderer also produces
`out/feature-graphic.png`. When updating the feature graphic, copy it to
`../playstore/feature_graphic.png` before refreshing the README.

## Refresh a capture

The eight screens in `device/pixel/` came from a Pixel 4 XL at 1440 × 3040
and 560 dpi. With the appropriate screen open, capture it without the original
98-pixel status bar. For example, from this directory run

```sh
adb exec-out screencap -p | magick png:- -chop 0x98 +repage -strip PNG24:device/pixel/hero.png
```

The Share button and daily card use crops of `share.png` and `daily.png`.
Check their positions in panels 3 and 6 after replacing either capture.
For `picture.png`, open Share on Al-Alim in light mode. The debug app writes
the 1080 × 1350 picture to `cache/share/99-names-19-al-alim.png`.

The 1080 × 2400 captures directly under `device/` supply the website phones
and the feature graphic. The website builds its frames with
[`phones.sh`](../../website/scripts/phones.sh).
