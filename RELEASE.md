# Release v1.0.0 — GeoPulse

> Prepared release notes. The GitHub Release itself is created in the
> browser (Releases → Draft a new release) with tag `v1.0.0` — the
> source ZIP is attached automatically by GitHub, and the Android APK
> is built in the cloud by GitHub Actions and attached to the same
> release automatically.

## What's in it

- Live personal phone location tracker — Leaflet map, today's route, distance, stops, day history
- Geofence home zone (enter/leave events), speed km/h + max speed, route playback
- Per-day trip summary, low-battery alert, PIN lock, GPX export
- Offline-first: Android app queues GPS points locally and auto-syncs to Firebase; dashboard PWA shows last-known location offline
- Installable PWA dashboard — Add to Home Screen

## Install / use

1. **Dashboard (web):** open https://geopulse-nayoncodex.vercel.app/ — or Chrome menu → **Add to Home screen**.
2. **Android app (APK):** download `app-debug.apk` from this release → open it on your phone → allow install → open GeoPulse → turn tracking on. DEBUG build — installs directly, no keystore needed.
3. **On your computer:** download the source ZIP below, unzip, open `index.html`.
4. **Live mode needs Firebase:** follow the 5-minute setup in the README (free Realtime Database) — without it the dashboard shows a clearly-labelled demo.

## How the APK gets here

Creating this release triggers `.github/workflows/build-apk.yml` on GitHub's
runners: it builds the debug APK from `android-app/` and attaches
`app-debug.apk` to this release. If the APK is not on the release yet,
wait a few minutes and refresh — the Actions run takes ~5–10 minutes.
No keystore is ever created or used.

## Assets

- `app-debug.apk` — Android app, installs directly (attached by GitHub Actions).
- Source code (ZIP) — automatic, attached by GitHub to the release.

## Credit

Made by **Nayon Ahamed · NayonCodeX** — GitHub https://github.com/NayonCodeX, Facebook https://facebook.com/NayonAhamedOfficial

> Personal tool for your own phone's location — not for tracking anyone else.
