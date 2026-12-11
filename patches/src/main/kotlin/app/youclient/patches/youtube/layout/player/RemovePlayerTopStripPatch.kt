package app.youclient.patches.youtube.layout.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.youclient.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/youclient/extension/youtube/RemovePlayerTopStripPatch;"

/**
 * Key of the setting. Must be the same as in the extension.
 */
private const val SETTING_KEY = "youclient_remove_player_top_strip"

/**
 * File the settings patch of Morphe Patches reads the preferences of other patch bundles from.
 * It merges them into the Morphe settings and then removes the file. Patch bundles are loaded in
 * their own class loaders, so this file is the only way to add a preference to those settings.
 */
private const val ADD_ON_PREFERENCES_FILE_PATH = "morphe_addon_prefs.xml"

/**
 * Preference of Morphe Patches the switch is added after, if the "Hide status bar" patch is used.
 */
private const val AFTER_PREFERENCE_KEY = "morphe_hide_status_bar_tabletop"

/**
 * Settings screen of Morphe Patches the switch is added to otherwise.
 */
private const val SCREEN_KEY = "morphe_appearance_screen"

/**
 * Switch class of the Morphe Patches extension, which shows and saves a BooleanSetting.
 */
private const val SWITCH_PREFERENCE_TAG =
    "app.morphe.extension.shared.settings.preference.BooleanSettingPreference"

@Suppress("unused")
val removePlayerTopStripPatch = patch(
    name = "Remove strip above player",
    description = "Removes the empty strip above the video on large screens in landscape, " +
            "such as the inner screen of a foldable, when the status bar is hidden. " +
            "Use together with the YouTube patches of the Morphe Patches bundle, " +
            "which provide the settings screen for the on/off switch.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        // The extension reads the size, orientation and status bar of the window from the activity.
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setMainActivity(Landroid/app/Activity;)V"
        )

        // The player is laid out below the top stable inset, which keeps the height
        // of the status bar also when the status bar is hidden.
        PlayerStableInsetsFingerprint.let {
            it.method.apply {
                val index = it.instructionMatches[1].index
                val register = getInstruction<TwoRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->getPlayerStableInsets(Landroid/graphics/Rect;)Landroid/graphics/Rect;
                        move-result-object v$register
                    """
                )
            }
        }

        resourceXml("res/values/strings.xml", copy = false).use { strings ->
            mapOf(
                "${SETTING_KEY}_title" to "Remove strip above player",
                "${SETTING_KEY}_summary" to "Removes the empty strip above the video on large " +
                        "screens in landscape while the status bar is hidden",
            ).forEach { (name, value) ->
                strings.root.appendChild("string") {
                    setAttribute("name", name)
                    text = value
                }
            }
        }

        // Another patch bundle can have created the file already.
        val declarations = resourceFile(ADD_ON_PREFERENCES_FILE_PATH)
        if (!declarations.exists()) {
            declarations.writeText(
                """
                    <?xml version="1.0" encoding="utf-8"?>
                    <morphe-add-on-preferences xmlns:android="http://schemas.android.com/apk/res/android">
                    </morphe-add-on-preferences>
                """.trimIndent()
            )
        }

        resourceXml(ADD_ON_PREFERENCES_FILE_PATH).use { xml ->
            xml.root.appendChild("screen") {
                setAttribute("after", AFTER_PREFERENCE_KEY)
                setAttribute("key", SCREEN_KEY)

                appendChild(SWITCH_PREFERENCE_TAG) {
                    setAttribute("android:key", SETTING_KEY)
                    setAttribute("android:title", "@string/${SETTING_KEY}_title")
                    setAttribute("android:summary", "@string/${SETTING_KEY}_summary")
                }
            }
        }
    }
}
