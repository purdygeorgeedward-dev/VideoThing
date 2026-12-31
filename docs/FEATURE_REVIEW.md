# Feature review: desktop VLC and past VLC for Android

Written Dec 31, 2026 (item 5 of the task list). Sources are listed at the bottom.
"Added" means added to VideoThing in this round; nothing here has been tried on a phone yet.

## Desktop VLC features

| Feature | In VideoThing | Notes |
|---|---|---|
| Brightness, contrast, hue, color | Added (Color correction) | Done with Android drawing, not VLC filters. Turns on a TextureView, which loses HDR while in use. |
| Gamma, sharpen, motion blur, post processing | No | These are VLC video filters. Not wired up on Android here. |
| Rotate, mirror, flip | Added (Screen setup) | Quarter turns, mirror, upside down. |
| Zoom into part of the picture | Added | Two fingers, or Screen setup. |
| Crop and aspect ratio | Already there | Player aspect ratio menu. |
| Snapshot | Already there | Three-finger screenshot (Settings turns it on). |
| Skins and interface themes | Partly (Accent color) | Desktop skin files do not work on Android. Light, dark and eight accent colors. |
| Audio equalizer | Already there | |
| Compressor, spatializer, stereo widener, pitch | No | Desktop audio filters, not exposed in this app. |
| Audio delay | Added (Sound sync) | Bigger buttons and tap-to-sync on top of VLC's own control. |
| Subtitle delay, speed, bookmarks, A-B repeat, playlists, network streams | Already there | |
| Open a video with a separate audio file | No | |
| Record, convert, capture devices, streaming server | No | |
| Video wall, puzzle, logo overlay | No | |

## Past VLC for Android

- Free pinch zoom: the screen mode locks replaced it with a fit/fill toggle. Free zoom is back,
  with two-finger move as well. The fit/fill choices remain in the aspect ratio menu.
- The changelog (NEWS) shows gestures, popup player, equalizer presets, remembered speed and
  brightness: all still present in this code base.

## Sources

- https://docs.videolan.me/vlc-user/desktop/3.0/en/basic/settings/adjustmentsandeffects.html
- https://wiki.videolan.org/Documentation:Video_and_Audio_Filters/
- https://www.softpedia.com/reviews/windows/VLC-media-player-Review-421049.shtml
- https://knowledgeboxx.blogspot.com/2011/08/15-features-of-vlc-player-that-you.html
- NEWS (this repository)
