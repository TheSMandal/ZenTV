# ZaynTV

ZaynTV is Samim's own premium DTH television app — DESIGN BY SAMIM.

One universal Android app for Android TV, TV boxes, Fire TV Stick,
phones and tablets. It always opens in landscape and behaves like a
real set-top box: direct Live TV, a transparent info banner, a mini
guide, a full TV guide, a timeline programme guide, a number pad for
direct channel entry, favourites, reminders and an auto-start setting.

## What's new in 1.0.1

- Crash report: if the app closes by itself, the next launch shows the
  exact error on screen (name, message, stack trace, phase, device) so
  it can be screenshotted and fixed for real.
- Startup and player setup can no longer close the app: a failure shows
  the error card instead.
- Programme guide now covers the whole day (Overnight 00:00–06:00 added).

## What's new in 1.0.0

- First test build: splash, Loading Channels, direct Live TV.
- Transparent glass info panel, mini guide and channel guide popup.
- Left double-press opens the channel guide; right double-press opens
  the number pad (type 12 to jump to channel 12, 3 for channel 3).
- Back twice opens the full TV Guide; E opens the programme guide;
  Menu opens the set-top-box style menu.
- Settings: Auto Start TV (opens the app when the TV is switched on),
  audio language, aspect ratio, sleep timer, app language.
- Owner Setup behind PIN 1234: playlist (M3U/M3U8) and EPG (XMLTV)
  URLs. Viewers never see playlist settings.
- Sample channels use openly playable public test streams so the app
  can be tested before the owner's playlist is added. Channel 009 is
  intentionally unreachable to show the error card.

## Build

CI builds the release APK on every push to `main`
(`.github/workflows/build-apk.yml`, JDK 17, Gradle 8.7). The build
produces five APKs: one per ABI (arm64-v8a, armeabi-v7a, x86, x86_64)
plus a universal APK.

Local build (Android SDK required):

```sh
gradle :app:assembleRelease
```

## Tech

Kotlin, Jetpack Compose, Media3 ExoPlayer. No WebView UI, no account,
no cloud service. All settings stay on the device.
