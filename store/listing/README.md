# Google Play screenshots

[Preview the eight screenshots](preview.html) · [Upload files](../playstore/) · [Alt text](../playstore/alt-text.txt)

The Porcelain listing uses Android captures in a simple CSS phone frame.
The headings and underline follow the most recent SubPal layout.
The first panel's honorific is an outline from Amiri Bold. The shared
picture in panel 6 comes directly from the app.

## Rebuild

Use Python 3 with NumPy and Pillow, Google Chrome, ImageMagick and the
[full Google Sans variable font](../../native/tool/fonts_src/README.md).
Run these commands from `store/listing/`.

```sh
./prepare.sh
./render.sh
cp out/0[1-8].png ../playstore/
cp out/feature-graphic.png ../playstore/feature_graphic.png
./readme-images.sh
```

The last step builds the README icon from `store/app_icon.png`, copies the
banner and resizes the eight screenshots for a seamless four-column grid.

The eight uploads are 1620 × 2880 RGB PNGs, in order. Use `index.html#s3` to
inspect a panel. `./prepare.sh --photos` also builds the older photo frames
with OpenCV. They are independent of the current listing.

## Refresh the captures

The originals in `device/pixel/` use 1440 × 3040 at 560 dpi. Crop off the
status bar before running the preparation script. It measured 98 px on the
Pixel 4 XL and 172 px on the Android 36 emulator used for panels 3 and 4.
The script adds a clean bar on the matching background. For example, with
Ar-Rahman open in light mode on the Pixel, run

```sh
adb exec-out screencap -p | magick png:- -chop 0x98 +repage -strip PNG24:device/pixel/hero.png
```

| Panel | Source | State |
| --- | --- | --- |
| 1 | hero | Ar-Rahman, light |
| 2 | daily | Home, light |
| 3 | flash | As-Salam, meaning visible, four learned |
| 4 | tasbeeh | Ar-Rahman, 21 of 33, dark |
| 5 | search | Giver, keyboard hidden |
| 6 | picture | Al-Alim shared picture, 1080 × 1350 |
| 7 | favourites | Four saved Names, light |
| 8 | dark | Home, dark |

The `-light` and `-dark` captures are the same screens in the other theme, for the
website only (`website/scripts/phones.sh`).

For the shared picture, the debug app writes
`cache/share/99-names-19-al-alim.png` when sharing Al-Alim. Keep the shared
picture at full resolution without a status bar. The preparation script
fits it inside the phone frame for panel 6.

## Feature graphic

Open `index.html#fg` for the 1024 × 500 Play graphic or `index.html#readme`
for the 2048 × 1000 README banner. Both use the app's Arabic and Urdu fonts.
The README highlights “No Ads & Free”. The Play graphic focuses on memorization
in line with [Google Play's guidance on promotional text](https://support.google.com/googleplay/android-developer/answer/9866151).

To refresh both banners without rendering the eight screenshots, run
`./render.sh --banner`, copy `out/feature-graphic.png` to
`../playstore/feature_graphic.png`, then run `./readme-images.sh`.

The 1080 × 2400 captures directly under `device/` feed the separate website
phone frames built by [phones.sh](../../website/scripts/phones.sh).
