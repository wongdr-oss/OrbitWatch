# OrbitWatch

Simple and efficient space tracking program. Android WebView app for launch
calendar, spaceflight news, archive and statistics.

Version 5.8 (final, 2026-12-25).

## Source layout

- `app/assets/index.html` — the whole UI (HTML/CSS/JS, single file)
- `app/src/` — Android shell (MainActivity, ReminderReceiver)
- `app/assets/fonts/` — Inter + Noto Sans SC (SIL OFL 1.1, licenses included)
- `build.sh` / `tools/build-ci.sh` — manual aapt2/javac/d8/zipalign/apksigner build

## Binary assets

Fonts (`.woff2`) and launcher icons (`.png`) are stored as `.b64` base64 text
because the upload channel only accepts UTF-8 files. After cloning, run:

```bash
./restore-binaries.sh
```

This restores every binary byte-for-byte.
