# VideoThing Developer Handoff

Last updated: 2027-01-01, 5:05 AM MST

## State on 2027-01-01 (read this first; older sections below are history)

- Work is on branch `build/first`. `master` does not have it.
- 2026-12-31: owner asked to complete all work and make a working APK. Added: two-finger move and
  zoom, screen setups, color correction, sound sync, accent colors, easy settings, TV static,
  shut-off and test pattern, art. Code: application/vlc-android/src/org/videolan/vlc/videothing/.
  Emulator check: buildsystem/vt-smoke-test.sh. Owner then said stop (about 8:09 AM); nothing was
  released that day.
- 2027-01-01: owner said yes to one build for a direct arm64-v8a download. Released
  v0.1.0-alpha.1 (pre-release) from `release-v0.1.0-alpha.1` at bef8b96a, run 53134178169, passed.
  The stop still covers all other work.
- APK: https://github.com/purdygeorgeedward-dev/VideoThing/releases/download/v0.1.0-alpha.1/VideoThing-0.1.0-alpha.1-debug-arm64-v8a.apk
- The repository was renamed VideoThing on GitHub.
- Signed with a one-off key (no DEBUG_KEYSTORE_BASE64 secret used): it will not install over an
  earlier test build.

Emulator results (not tried on a phone):

- Seen working: two-finger zoom, color correction panel (video stays visible).
- Accent color: picking Pink is saved, but the settings screens stayed green. Open problem.
- Not checked: Screen setup, Sound sync, Test pattern. The check could not find them: its
  log shows it did not find the color panel's Close button first, which may be why.

## Purpose

VideoThing is George Edward Purdy's fork of VLC for Android, customized for his own needs.
Repository: github.com/purdygeorgeedward-dev/video-thing, branch `master`.

## Task list (from George, Dec 13, 2026)

1. Change all VLC orange to neon green.
2. Cute icon. **Done by George in ChatGPT** (docs/images/icon-transparent.png, icon-purple-bg.png).
3. Two-finger move: move the video freely in any direction.
4. Pinch zoom, like the Samsung player and Quetta.
5. Review all desktop VLC features and past VLC for Android features.
6. Friendlier settings: normal options up front, unusual ones in Advanced.
7. Color correction, if possible.
8. Customizable accent color.
9. README logo. **Done by George in ChatGPT** (docs/images/logo-wordmark.png).
10. Prettier menus.
11. Easier A/V sync.
12. Save custom screen configurations (position, uniform and non-uniform scaling).

## Current state

- **On the back burner since 2026-12-13, 5:13 PM** (George: Krimble and Audio Equalizer Pro first).
  Exception: item 1 (neon green #B0F800, dark text on green) was done on 2026-12-13 at 5:19 PM,
  not yet seen on a device. See docs/DEV_JOURNAL.md. Everything else waits.

- App code is still upstream VLC for Android (version base `3.80.0 Alpha 7`), renamed to VideoThing
  in the README only.
- README.md rewritten on 2026-12-13 in a funny, non-technical voice (George's request) with the
  logo, couch scene and remote graphics; build notes in docs/BUILDING.md; upstream README kept at
  docs/README_UPSTREAM.md.
- App icon (2026-12-13): adaptive icon in application/vlc-android/res/mipmap-anydpi-v26/ic_launcher.xml
  now uses vt_launcher_background (purple radial gradient vector), vt_launcher_foreground and
  vt_launcher_monochrome (PNGs in application/resources/src/main/res/drawable-*dpi). Old VLC layers
  are commented out in that XML. Legacy mipmap ic_launcher.png and drawable icon.png replaced with
  the TV art; the old VLC PNGs are kept in docs/images/upstream-vlc-icons. The Android TV banner is
  still VLC's. Not yet seen on a device (no build).
- Build workflow: .github/workflows/build-apk.yml, manual start only, documented in
  docs/BUILD_ANDROID.md (added 2026-12-13). Not run yet. Dev journal: docs/DEV_JOURNAL.md.
- VLC's orange lives in `application/resources/src/main/res/values/colors.xml` (`orange50` to
  `orange900`, `#FFF3E0` to `#FF5014`). Neon green chosen 2026-12-13: #B0F800.

## Difficulty ratings (given 2026-12-13)

1 Easy. 2 Easy (done). 3 Hard. 4 Medium to hard (pinch now only toggles fit and fill). 5 Medium.
6 Medium (settings already split into about 18 XML screens). 7 Hard, maybe not possible (needs a
LibVLC check). 8 Medium to hard (runtime theming). 9 Done. 10 Medium. 11 Easy to medium (audio
delay already in VideoDelayDelegate). 12 Hard (builds on 3 and 4). Build workflow setup: Medium.

## George's decisions on the list (2026-12-13, 5:10 PM)

See docs/DEV_JOURNAL.md for the full list. In short: do 1, 5, 6 (one easy settings screen),
8 (setting with premade swatches), 10, 13; research 3 (screen position options), 4 (how
free pinch zoom used to work before the screen mode locks), 7, 11, 12.

## Notes

- Push log: docs/PUSH_LOG.md.
- Commits so far use `[skip ci]`; no builds have been started.
