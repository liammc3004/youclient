package app.youclient.patches.youtube.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val YOUTUBE_MAIN_ACTIVITY_CLASS =
        "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;"

    /**
     * The targets are the ones Morphe Patches 2.5.0 declares for YouTube, since this bundle is
     * applied together with it. Keep both lists in step when Morphe Patches moves on.
     */
    val COMPATIBILITY_YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        targets = listOf(
            AppTarget(version = "21.47.483", minSdk = 29, isExperimental = true),
            AppTarget(version = "21.46.524", minSdk = 29, isExperimental = true),
            AppTarget(version = "21.45.90", minSdk = 29, isExperimental = true),
            // Latest target Morphe Patches does not mark as experimental.
            AppTarget(version = "21.35.448", minSdk = 29),
            AppTarget(version = "21.30.216", minSdk = 29),
        )
    )
}
