# VideoThing Developer Handoff

Last updated: 2026-12-13, 4:54 PM MST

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
- README.md rewritten on 2026-12-13 with the logo and icon; upstream README kept at
  docs/README_UPSTREAM.md.
- No GitHub Actions workflow exists yet. A build setup is needed before any APK can be produced.
- VLC's orange lives in `application/resources/src/main/res/values/colors.xml` (`orange50` to
  `orange900`, `#FFF3E0` to `#FF5014`). Neon green hex value not chosen yet (asked George).

## Notes

- Push log: docs/PUSH_LOG.md.
- Commits so far use `[skip ci]`; no builds have been started.
