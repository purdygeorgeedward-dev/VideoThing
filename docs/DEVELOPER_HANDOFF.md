# VideoThing Developer Handoff

Last updated: 2026-12-13, 5:06 PM MST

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
- No GitHub Actions workflow exists yet. A build setup is needed before any APK can be produced.
- VLC's orange lives in `application/resources/src/main/res/values/colors.xml` (`orange50` to
  `orange900`, `#FFF3E0` to `#FF5014`). Neon green hex value not chosen yet (asked George).

## Difficulty ratings (given 2026-12-13)

1 Easy. 2 Easy (done). 3 Hard. 4 Medium to hard (pinch now only toggles fit and fill). 5 Medium.
6 Medium (settings already split into about 18 XML screens). 7 Hard, maybe not possible (needs a
LibVLC check). 8 Medium to hard (runtime theming). 9 Done. 10 Medium. 11 Easy to medium (audio
delay already in VideoDelayDelegate). 12 Hard (builds on 3 and 4). Build workflow setup: Medium.

## Notes

- Push log: docs/PUSH_LOG.md.
- Commits so far use `[skip ci]`; no builds have been started.
