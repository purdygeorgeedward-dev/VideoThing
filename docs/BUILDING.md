# Building VideoThing

The technical notes, moved out of the README on Dec 13, 2026.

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

The GitHub Actions build (manual start only) is described in [BUILD_ANDROID.md](BUILD_ANDROID.md).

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

