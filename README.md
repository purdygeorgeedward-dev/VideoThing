<p align="center">
  <img src="docs/images/logo-wordmark.png" alt="VideoThing!" width="640">
</p>

<p align="center">
  <img src="docs/images/icon-transparent.png" alt="VideoThing icon: a green monster TV" width="220">
</p>

# VideoThing for Android

VideoThing is a customized fork of [VLC for Android](https://code.videolan.org/videolan/vlc-android),
the Android media player from VideoLAN. It keeps VLC's playback engine and media library and is being
reshaped into a player built around its author's own needs: a neon green look, freer control of the
picture on screen, and settings that are easier to use.

This is **not** the official VLC app, and it is not affiliated with or endorsed by VideoLAN.

**Author:** George Edward Purdy

**Status:** early. So far the project has been renamed and given its logo and icon. The app code is
still upstream VLC for Android (version base `3.80.0 Alpha 7`). Everything in the feature list below
is planned, not done.

## Contents

- [Planned features](#planned-features)
- [Project structure](#project-structure)
- [Build](#build)
- [License](#license)
- [Credits](#credits)

## Planned features

None of these are built yet.

- **Neon green theme:** replace VLC's orange throughout the app with neon green.
- **Custom accent color:** let the user pick the app's accent color.
- **Prettier menus:** cleaner, better-looking menus.
- **Friendlier settings:** everyday options up front, the unusual ones moved into an Advanced section.
- **Two-finger move:** drag the video freely in any direction with two fingers.
- **Pinch zoom:** smooth pinch-to-zoom on the video.
- **Saved screen configurations:** save and recall custom picture setups, including position and
  uniform or non-uniform scaling.
- **Color correction:** adjust the picture's color, if it proves possible.
- **Easier A/V sync:** a simpler way to line up audio and video.
- **Feature review:** go through the features of desktop VLC and of past VLC for Android versions,
  and bring back the useful ones.

## Project structure

Gradle modules, as listed in `settings.gradle.kts`:

| Folder | What it holds |
|---|---|
| `application/app` | The app module that produces the APK |
| `application/vlc-android` | Main application source code |
| `application/resources` | Shared resources (colors, strings, drawables) |
| `application/television` | TV interface |
| `application/mediadb` | App database (browser favorites and other app data) |
| `application/moviepedia` | Media scraper for the Moviepedia metadata service |
| `application/remote-access-server`, `application/remote-access-client` | Remote Access feature |
| `application/donations` | In-app billing for donations |
| `application/live-plot-graph` | Line graph and plot views |
| `application/tools` | Shared utility code |
| `medialibrary` | Medialibrary Gradle module |
| `buildsystem` | Build scripts (`compile.sh` and others), Maven publishing config, patches |
| `build-logic` | Gradle build logic |

LibVLC itself is not stored in this repository. `buildsystem/compile.sh` clones VideoLAN's
`libvlcjni` from `code.videolan.org` into `libvlcjni/` when a full build needs it.

Android targets, from `settings.gradle.kts`: `minSdk 23`, `targetSdk 36`, `compileSdk 36`.

## Build

There is no GitHub Actions workflow in this repository yet. A build setup is still to be added.

The build modes below come from `application/app/build.gradle.kts` and `buildsystem/compile.sh`
as they stand.

### Gradle build types

- `debug` and `release` download prebuilt LibVLC and Medialibrary (`org.videolan.android:libvlc-all`
  and `medialibrary-all`) from Maven and build only the app code.
- `signedRelease` is the same, but signs the APK with a local keystore.
- `dev` builds LibVLC and Medialibrary from source first, then the app (through the build scripts).
- `vlcBundle` and `vlcBundleAmazon` are upstream's store bundle types.

### compile.sh

`buildsystem/compile.sh -a <ABI>` builds the app. ABI can be `arm`, `arm64`, `x86`, `x86_64` or `all`.

Useful options, from the script's own help:

- `--release` build in release mode
- `--signrelease` build in release mode and sign the APK (`-s` keystore file, `-p` password)
- `--nightly` the non-debuggable nightly build type
- `-l` build only LibVLC
- `-ml` build only Medialibrary
- `-t` use prebuilt contribs for LibVLC

Upstream's setup notes for building LibVLC on Debian or Ubuntu (Linux is the supported host):

```bash
sudo apt install automake ant autopoint cmake build-essential libtool-bin \
    patch pkg-config protobuf-compiler ragel subversion unzip git \
    openjdk-8-jre openjdk-8-jdk flex python wget
export ANDROID_SDK=/path/to/android-sdk
export ANDROID_NDK=/path/to/android-ndk
```

VideoLAN's full guide is the [AndroidCompile wiki page](https://wiki.videolan.org/AndroidCompile/).

## License

VideoThing keeps the licenses of the code it is built from.

- The application is licensed under the **GNU GPL version 2 or later**. See [COPYING](COPYING). The
  source file headers carry the same "version 2 of the License, or (at your option) any later
  version" notice. Upstream notes that the Android libraries it uses make this, in effect, a GPLv3
  application.
- Medialibrary is licensed under the **GNU LGPL version 2.1**. See
  [medialibrary/COPYING.LIB](medialibrary/COPYING.LIB).
- LibVLC, which the build fetches from VideoLAN, is licensed by VideoLAN under the LGPL (upstream's
  README gives LGPLv2).

Source files keep their original copyright notices, for example
"Copyright © 2011-2021 VLC authors and VideoLAN".

## Credits

- **VideoThing:** George Edward Purdy.
- **Logo and icon:** George Edward Purdy.
- **VLC for Android, LibVLC and Medialibrary:** the VLC authors and [VideoLAN](https://www.videolan.org/).
  Their project lives at [code.videolan.org/videolan/vlc-android](https://code.videolan.org/videolan/vlc-android).

Please report VideoThing problems in this repository, not to VideoLAN.

Upstream's original README is kept at [docs/README_UPSTREAM.md](docs/README_UPSTREAM.md).
