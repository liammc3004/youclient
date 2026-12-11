package app.youclient.extension.youtube;

import app.morphe.extension.shared.settings.BooleanSetting;

/**
 * Settings shown in the Morphe settings screen. The setting classes are part of the extension of
 * Morphe Patches, so this class only loads in an app that is also patched with that bundle.
 */
final class Settings {

    /**
     * The key is also declared in the patch.
     */
    static final BooleanSetting REMOVE_PLAYER_TOP_STRIP =
            new BooleanSetting("youclient_remove_player_top_strip", Boolean.TRUE);

    private Settings() {
    }
}
