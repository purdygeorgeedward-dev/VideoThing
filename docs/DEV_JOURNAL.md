# VideoThing Developer Journal

Dated record of the work. Times are Mountain Time (El Paso). Newest at the bottom.
Push-by-push detail is in docs/PUSH_LOG.md; the current state is in docs/DEVELOPER_HANDOFF.md.

## 2026-12-13 (Sunday)

**4:39 PM.** Project renamed to VideoThing in the README (George, commit 03e2334ab).

**4:46 PM.** George's 12-item task list recorded (see docs/DEVELOPER_HANDOFF.md).

**4:54 PM.** New README with George's logo and TV icon. Graphics added to docs/images.
Upstream README kept as docs/README_UPSTREAM.md. Push log and handoff started.

**5:06 PM.** App icon made from the TV graphic: adaptive icon (purple glow background,
TV foreground, single-color themed layer), legacy launcher sizes and the in-app logo.
Old VLC icon layers commented out in mipmap-anydpi-v26/ic_launcher.xml; replaced VLC PNGs
kept in docs/images/upstream-vlc-icons. README rewritten funny and non-technical at
George's request; build notes moved to docs/BUILDING.md. Couch and remote graphics added.

**5:10 PM. George's decisions on the task list:**
1. Neon green: do it. Color chosen: **#B0F800** (the green in his logo and TV art).
2. Icon: do (done at 5:06 PM).
3. Two-finger move: wait. First work out options for screen position.
4. Pinch zoom: VLC used to offer free pinch zoom; the screen mode locks broke it.
   Research how it used to work.
5. Feature review: do. Include desktop VLC's themes and skins.
6. Settings: too many screens. Put the easy settings in one screen.
7. Color correction: check whether it can be done.
8. Accent color: just a setting, with premade color swatches.
9. README logo: done.
10. Menus: make them not crappy.
11. A/V sync: VLC has tools for this, but they're hard to use. Research it.
12. Saved screen configurations: research.
13. Write up the build workflow and keep this dev journal.

**5:12 PM.** Build workflow written (.github/workflows/build-apk.yml), manual start only,
modeled on upstream's own app build job. Documented in docs/BUILD_ANDROID.md.
Not run yet.

**5:12 PM. On the back burner.** George paused VideoThing to finish Krimble and Audio Equalizer Pro
first. Next when it resumes: item 1, neon green #B0F800 in
application/resources/src/main/res/values/colors.xml and the drawables that hard-code #FF8800.
The build workflow has not been run yet.

**5:15 PM. Item 1 plan approved (for when work resumes).** White on #B0F800 is unreadable
(contrast about 1.3:1; black on it is about 16:1). Along with the orange-to-green swap in
colors.xml and the about 79 files that hard-code orange: set colorOnPrimary and
colorOnSecondary to dark in application/vlc-android/res/values/styles.xml, darken the main
screen floating button icon (main.xml, tint grey50), and fix the layouts with content on an
orange background (bookmark and playlist tags, screenshot popup, playback speed dialog,
feedback warnings, six Remote Access onboarding layouts). Found by code search; a build
will show anything missed.
