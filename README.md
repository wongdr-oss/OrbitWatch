# OrbitWatch

A spaceflight launch calendar, news, statistics and offline spacecraft archive app for Android (8.0+).

## Features

- Upcoming launch calendar with live countdown, list and month views
- Spaceflight news
- Offline archive of 71,635 catalogued space objects (29,283 spacecraft/payloads), based on Jonathan McDowell's GCAT (CC BY)
- Current-year launch statistics
- Followed-launch reminders (24h and 1h before)
- Second-level launch detail sheet with official links, launch-site weather, and an OpenStreetMap/Leaflet launch-site map preview
- Share/copy launch info and add-to-calendar actions
- Chinese/English UI, Beijing time / UTC / local time zones, dark/light/follow-system themes
- Tablet landscape dashboard layout with side dock
- Bundled offline snapshot fallback when live data is unreachable
- AI assistant tab (bring your own OpenAI-compatible API key — DeepSeek/Kimi/OpenAI presets; key stored only on device)

Live launch data comes from Launch Library 2 and news from Spaceflight News API. Map tiles © OpenStreetMap contributors, rendered with Leaflet (bundled in `app/assets/leaflet.js`/`leaflet.css`).

## Layout

- `app/` — Android app source (single-activity WebView app, no AndroidX)
  - `app/assets/index.html` — the entire UI
  - `app/assets/catalog-1.js … catalog-9.js` — offline GCAT catalog snapshot (split for upload)
  - `app/assets/snapshot.js` — offline launch/news snapshot
  - `app/src/` — Java sources
- `build.sh` — manual build script (aapt2 → javac → d8 → zipalign → apksigner)

Note: launcher icon PNGs and the APK binary are not included in this repository snapshot.
