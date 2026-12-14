# Building the VideoThing APK

Written 2026-12-13. Source of truth for how VideoThing builds. Keep it current.

## How a build runs

Builds run on GitHub Actions, in the workflow `.github/workflows/build-apk.yml`
("Build VideoThing APK").

- **It only runs when started by hand.** Pushing code never starts a build.
- To start one on the phone: open the repo on GitHub, tap **Actions**, tap
  **Build VideoThing APK**, tap **Run workflow**.
  - Leave **Release tag** empty to get the APKs only as a downloadable build artifact
    (on the finished run's page, under Artifacts, as a zip).
  - Fill in **Release tag** (for example `v0.1.0-test1`) to also publish a GitHub
    pre-release with the APKs attached. Then the APK has a direct download link on the
    repo's Releases page.

## What the workflow does

It copies upstream VLC's own app build job (`continuous-app-build` in
`buildsystem/gitlab/.gitlab-ci.yml`) onto a GitHub Ubuntu runner:

1. Installs JDK 17 (the minimum for Android Gradle Plugin 9.x).
2. Installs Android NDK 28.2.13676358, build tools 36.0.0 and platform 36, and sets
   `ANDROID_SDK` and `ANDROID_NDK`, which `buildsystem/compile.sh` requires.
3. Restores a fixed signing key from the `DEBUG_KEYSTORE_BASE64` secret, if it exists.
4. `./buildsystem/compile-remoteaccess.sh --download` fetches the pinned Remote Access
   web files and checks their SHA-256 (pins in `buildsystem/remoteaccess.properties`).
5. `./buildsystem/compile.sh --init` downloads Gradle 9.6.0 (checksum verified), makes
   `./gradlew`, clones VideoLAN's libvlcjni at the pinned commit, and fetches the VLC
   sources the app packages files from.
6. `./gradlew assembleDebug` builds the debug APKs. Debug builds download prebuilt
   LibVLC 3.7.8 and Medialibrary 0.13.25 from Maven (`build.gradle.kts`), so nothing
   native is compiled. That keeps the build short.
7. Uploads the APKs, and publishes the release if a tag was given.

## The APKs

The app splits by processor type, so one build makes four APKs:
`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`. The Samsung Galaxy A26 needs **arm64-v8a**.

Debug builds install as `org.videolan.vlc.debug`, so VideoThing sits next to a real VLC
install without replacing it.

## Signing (optional, one-time setup)

Without a saved key, every build is signed with a new throwaway key, and Android refuses
to install a new build over an old one. The old one has to be uninstalled first, which
wipes its settings.

To fix that, save one key as a repository secret named `DEBUG_KEYSTORE_BASE64`
(a base64-encoded Android debug keystore, alias `androiddebugkey`, password `android`,
which is what `compile.sh` expects for a debug key). This is not set up yet.

## Not done yet

- No build has been run with this workflow. The first run may need fixes.
- Release (`signedRelease`) builds and building LibVLC from source (`dev`) are not wired up.
