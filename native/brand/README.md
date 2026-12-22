# Asma'ul Husna: 99 Names artwork

## Porcelain

`app-icon-porcelain.png` is the approved square ImageGen original. Use it for
the default Android launcher, Google Play and the README. Keep the artwork
intact and let Android apply its own corner mask. Inside the app, use the
cobalt, ivory, teal and gold palette and the separately drawn tulips on
Home and the Name screen. Keep the logo out of the app screens.

Run `python3 native/tool/export_icons.py app-icon-porcelain.png` from the repo
root with ImageMagick installed. It generates the following assets.

- `store/app_icon.png` at 512 × 512 with alpha.
- The legacy launcher and adaptive layers at each Android density. The central
  72 dp of the 108 dp canvas contains the artwork.
- A separate monochrome foreground for Android themed icons. Its mask follows
  the lettering in this specific master. Check the diacritics, corners and
  round crop if the artwork changes.

## Alternative launchers

Settings offers Blue, Green, Pink, Purple, Light and Gold. The icon also sets
the app's colours (`Accent` in `ui/Theme.kt`), its widget and its reminder.
Green, Pink and Purple are the porcelain tile with its cobalt recoloured by
`native/tool/export_icons.py` (`TINTS`), so they have no masters of their own.
Light and Gold use `app-icon-light.svg` and `app-icon-gold.svg` with the Urdu
wordmark. The default alias is still `.MainActivity` with the enum value `Dark`,
and Green keeps the alias `.IconEmerald` of the icon it replaced
(`app-icon-emerald.svg`), so existing shortcuts and analytics stay stable. Never
remove an alias. Export all with `python3 native/tool/export_icons.py`
using ImageMagick, numpy, Pillow, Google Chrome and cwebp.

The previous dark `app-icon.svg` remains the source for the website. The
stacked اسماء الحسنیٰ in `wordmark.svg` and the white and bronze versions
derive from Jameel Noori Nastaleeq. Preserve the proportions and diacritics.
The project's branding policy and third-party font terms apply.

`nabi-porcelain.png` is the green tile for Asma'un Nabi (a separate app planned for later; its sourced names are in `nabi-names.json`): the
Porcelain artwork recoloured, with محمد in [Amiri Bold](https://fonts.google.com/specimen/Amiri) (SIL OFL 1.1).
