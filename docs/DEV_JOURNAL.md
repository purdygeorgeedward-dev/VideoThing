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

**5:19 PM. Item 1 done in code (not yet seen on a device).** George said go ahead with item 1
while the rest stays on the back burner.
- colors.xml: the orange50-900 swatches keep their names (so nothing else breaks) but now hold a
  green ramp built on #B0F800: 50 #F5FFE0, 100 #E6FFB0, 200 #D6FF7D, 300 #C8FF4C, 400 #BAFC1A,
  500 #B0F800, 600 #A2E600, 700 #94D400, 800 #84BD00, 900 #74A600. The transparent variants and
  action_mode_light follow. Old values are kept as comments.
- 24 vector drawables that hard-coded orange (cone icons, launch animation, seek thumb,
  shuffle/repeat on, theme pickers, onboarding art) now use the same greens. The cone's shadow
  orange #F46E00 became #8FCC00. Each file has a comment at the top naming the old color.
- Android TV compose colors (television/.../theme/Color.kt) switched the same way, old lines
  commented out.
- Readability: colorOnPrimary and colorOnSecondary are now grey900 in both the light and dark
  themes (styles.xml), so buttons and chips filled with green get dark text. Dark icons on green
  for the floating buttons (main, secondary, navigation rail), the screenshot share button, the
  "seen" check mark on browser items, and the seen badge drawable. The playback speed dialog's
  stream warning text is dark on its green strip.
- Checked and left alone: the bookmark/playlist "orange selector" is a thin side bar, the
  feedback warnings are a green outline, and the Remote Access onboarding "colorPrimary" views
  are a 2dp line. None put text on green.
- Not changed: the SVG files in application/resources/assets/images/svg are source art that the
  build does not package. The emoji drawables keep their yellows.
- Watch for on the first build: in the light theme, green text and icons on white will be faint
  (the old orange was too, a bit less). Any Kotlin code that paints white on the primary color at
  runtime was not found by search and would show up only on the phone.

**5:24 PM. App renamed from VLC to VideoThing (not yet seen on a device).** George: "the name VLC
player has to be replaced with VideoThing." Done as an exception to the back burner.
- app_name is now VideoThing (launcher name, every language). app_name_full and "VLC media
  player" became plain VideoThing.
- Every English string where the app talks about itself now says VideoThing (59 strings in
  application/resources/src/main/res/values/strings.xml). Old lines kept as comments.
- The same strings in the other languages had the word swapped (71 language files). Where a
  translation said "VLC for Android" in its own language it now reads "VideoThing for Android"
  in that language (for example "VideoThing für Android"); left that way on purpose.
- Kept as VLC on purpose: the About credit (about_vlc_text, vlc_authors), libVLC option names,
  text about sharing data or crash logs with VLC's developers, the VLC 4 nightly notes, and the
  donation strings.
- Also changed: the "Play with VLC" share-menu label in application/vlc-android/AndroidManifest.xml,
  and two clipboard labels (AudioPlayer.kt, RemoteAccessShareActivity.kt).
- Not changed: internal names (theme styles named Theme.VLC, class names, the package
  org.videolan.vlc, log tags) and the "VLC/" folder that subtitle downloads save into, since
  renaming those changes behavior or breaks code.

**5:24 PM. Idea, not decided: something weird and useless.** George asked for a feature like old
TV static. Options discussed: static between videos like a channel change, static that flickers
over the picture now and then, and an old tube TV shut-off when a video closes. It would be a
layer in the player's overlay stack (application/vlc-android/res/layout/player.xml), not a change
to the video engine.

**5:25 PM. Static decisions.** George: "No bad reception, but the other two are cool. Or maybe a
test pattern option." Wanted: static between videos (channel change) and an old tube TV
shut-off when a video closes. Dropped: random static over the picture. New idea: a test pattern
option. Not started; project is still on the back burner.
