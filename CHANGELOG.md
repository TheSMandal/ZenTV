# Changelog

## 1.0.1 — crash report + startup hardening

- v1.0.0 exited silently during loading on the owner's phone. The code
  path shows no proven cause, so this build records the real one: an
  uncaught-exception handler saves the exact error (name, message, stack
  trace, phase, device) and the next launch shows it on screen for a
  screenshot instead of exiting silently.
- Startup and player setup are wrapped so a failure shows the error card
  instead of closing the app.
- Fixed the programme guide gap: nothing covered 00:00–06:00, so the
  guide fell back to the morning programme all night. Added Overnight.

## 1.0.0 — first test build

- Splash, Loading Channels, direct Live TV in landscape on every device.
- Transparent glass info panel, mini guide and channel guide popup.
- Left double-press opens the channel guide; right double-press opens
  the number pad for direct channel entry.
- Back twice opens the full TV Guide; E opens the programme guide;
  Menu opens the set-top-box style menu.
- Settings: Auto Start TV, audio language, aspect ratio, sleep timer,
  app language. Owner Setup behind PIN 1234 for playlist and EPG URLs.
- Sample channels use public test streams; channel 009 shows the
  "Channel unavailable – try another channel" error card.
