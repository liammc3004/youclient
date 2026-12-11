# YouClient Patches

Large screen and foldable layout fixes for YouTube, for use with [Morphe](https://morphe.software).

This is an independent project. It is not made or endorsed by the Morphe open source project.

## Status

**The patch is untested.** It compiles and builds into a patch bundle, but it has not been applied to
a YouTube APK or run on a device yet. Where it hooks YouTube is taken from the "Hide status bar" patch
of Morphe Patches and not yet confirmed against a view hierarchy dump of the affected screen.
See [Checking the patch on a device](#checking-the-patch-on-a-device).

## How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/liammc3004/youclient

<a href="https://morphe.software/add-source?github=liammc3004/youclient">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Keep the official Morphe Patches source as well and patch YouTube with both. The on/off switch is
added to the Morphe settings screen, which the official bundle provides:
Settings > Morphe > Appearance > **Remove strip above player**.
Without the official bundle the patch still applies and is always on.

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/liammc3004/youclient/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube**](PATCHES.md#youtube-comgoogleandroidyoutube) | 1 | `experimental 21.47.483`, `experimental 21.46.524`, `experimental 21.45.90`, `21.35.448`, `21.30.216` | [`com.google.android.youtube`](https://play.google.com/store/apps/details?id=com.google.android.youtube) |
<!-- PATCHES_END -->

## Remove strip above player

On large screens in landscape, such as the inner screen of a foldable, YouTube leaves an empty strip
above the video on the watch page and in tabletop mode when the status bar is hidden. The player is
laid out below the top stable inset of the window, which keeps the height of the status bar while the
status bar is hidden.

The patch replaces the top inset the player is laid out with by 0 when all of these are true:

- The switch is on (default).
- The window is in landscape.
- The smallest width of the window is 600dp or more.
- The status bar is hidden.

With the status bar shown nothing changes, since the video would otherwise be drawn behind it.

### Checking the patch on a device

Each change of the layout is logged once:

```
adb logcat -s youclient
```

A line such as `top inset: 126 removed: true (...)` means the hook runs and removed the inset.
If the strip is still there, or nothing is logged while a video is open, the strip comes from
somewhere else. A dump of the views with the strip visible shows where:

```
adb shell uiautomator dump /sdcard/window.xml && adb pull /sdcard/window.xml
adb shell dumpsys activity top > activity-top.txt
```

## Building locally

- Run `./gradlew buildAndroid`
- The built patches file is `patches/build/libs/patches-*.mpp`
- Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch
  bundle, together with the official bundle:
  `java -jar morphe-desktop-all.jar patch --patches morphe.mpp --patches patches-*.mpp youtube.apk`

## Releases

Releases are made by [release.yml](.github/workflows/release.yml) with semantic release, from the
`main` branch (stable) and the `dev` branch (pre-release). Commits of type `feat:` and `fix:` create
a release, `chore:` does not. Do not edit `patches-list.json`, `patches-bundle.json`, `PATCHES.md` or
`CHANGELOG.md` by hand.

The open pull request workflow needs "Allow GitHub Actions to create and approve pull requests"
in the repo Settings > Actions > General > Workflow permissions.

## License

YouClient Patches are licensed under the [GNU General Public License v3.0](LICENSE).
The project is made from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template)
and one fingerprint is taken from [Morphe Patches](https://github.com/MorpheApp/morphe-patches).
See the [NOTICE](NOTICE) for the terms that apply to that code.
