# Google Play store assets

| File | Use | Specification |
|---|---|---|
| `icon-512.png` | App icon | 512×512 PNG, no transparency, < 1 MB |
| `feature-graphic-1024x500.png` | Feature graphic | 1024×500 PNG |
| `screenshots/phone-01-setup.png` | Phone screenshot | 1080×1920 |
| `screenshots/phone-02-timer.png` | Phone screenshot | 1080×1920 |
| `screenshots/phone-03-paused.png` | Phone screenshot | 1080×1920 |
| `screenshots/phone-04-settings.png` | Phone screenshot (settings) | 1080×1920 |
| `listing-en-US.md` | Store listing copy — English (default) | Title, short/full description and release notes |
| `listing-es-ES.md` | Store listing copy — Español (España) | Title, short/full description and release notes |
| `listing-pt-BR.md` | Store listing copy — Português (Brasil) | Title, short/full description and release notes |
| `listing-fr-FR.md` | Store listing copy — Français (France) | Title, short/full description and release notes |
| `listing-de-DE.md` | Store listing copy — Deutsch (Deutschland) | Title, short/full description and release notes |
| `listing-it-IT.md` | Store listing copy — Italiano (Italia) | Title, short/full description and release notes |
| `listing-ja-JP.md` | Store listing copy — 日本語 (日本) | Title, short/full description and release notes |
| `listing-ko-KR.md` | Store listing copy — 한국어 (대한민국) | Title, short/full description and release notes |
| `listing-zh-CN.md` | Store listing copy — 简体中文（中国） | Title, short/full description and release notes |
| `listing-ru-RU.md` | Store listing copy — Русский (Россия) | Title, short/full description and release notes |
| `PLAY-CONSOLE-READY.md` | Complete Play Console submission pack (Spanish) | Identity, assets, copy/paste fields, App content answers, FGS video script and testing checklist |
| `play-text/` | Plain-text copy for Play Console | `app-name.txt`, `short-description.txt`, `full-description.txt` and `whats-new.txt` for 10 languages |

The icon and feature graphic are generated from the SVG sources with:

```bash
rsvg-convert -w 512 -h 512 store/icon.svg -o store/icon-512.png
rsvg-convert -w 1024 -h 500 store/feature-graphic.svg -o store/feature-graphic-1024x500.png
```

The screenshots are copied from `docs/`, show only the app interface, and are exported as 24-bit RGB PNGs without transparency, as required by Google Play.

The store listing languages are independent from the in-app interface. The app UI is currently available in English and Spanish; all listing files are ready to paste into the corresponding Play Console translation. Screenshots can be reused across languages until localized captures are available.

For Play Console, paste from `store/play-text/<language>/` rather than from rendered Markdown; the plain-text files keep paragraphs and bullet lines.
