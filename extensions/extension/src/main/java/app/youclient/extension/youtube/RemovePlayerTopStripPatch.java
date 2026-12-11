package app.youclient.extension.youtube;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;

@SuppressWarnings({"unused", "deprecation"})
public final class RemovePlayerTopStripPatch {

    private static final String TAG = "youclient";

    /**
     * Smallest width of a window that counts as a large screen, the same as Android uses for tablets.
     */
    private static final int LARGE_SCREEN_SMALLEST_WIDTH_DP = 600;

    private static volatile WeakReference<Activity> mainActivity = new WeakReference<>(null);

    /**
     * Last state logged, so the log shows each change of the layout once.
     */
    private static volatile String lastLoggedState;

    /**
     * Injection point.
     */
    public static void setMainActivity(Activity activity) {
        mainActivity = new WeakReference<>(activity);
    }

    /**
     * Injection point.
     * <p>
     * The player is laid out below the top stable inset of the window, which keeps the height of
     * the status bar also when the status bar is hidden. That leaves an empty strip above the video.
     *
     * @param insets Insets the player is laid out with.
     * @return The same insets, or a copy without the top inset if the window is on a large screen
     *         in landscape and the status bar is hidden.
     */
    public static Rect getPlayerStableInsets(Rect insets) {
        try {
            if (insets == null || insets.top == 0) {
                return insets;
            }

            Activity activity = mainActivity.get();
            if (activity == null) {
                return insets;
            }

            View decorView = activity.getWindow().getDecorView();
            Configuration configuration = activity.getResources().getConfiguration();
            final boolean enabled = isEnabled();
            final boolean landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE;
            final boolean largeScreen = configuration.smallestScreenWidthDp >= LARGE_SCREEN_SMALLEST_WIDTH_DP;
            final boolean statusBarHidden = isStatusBarHidden(decorView);
            final boolean remove = enabled && landscape && largeScreen && statusBarHidden;

            String state = "top inset: " + insets.top + " removed: " + remove + " (enabled: " + enabled
                    + ", landscape: " + landscape + ", smallest width: " + configuration.smallestScreenWidthDp
                    + "dp, status bar hidden: " + statusBarHidden + ")";
            if (!state.equals(lastLoggedState)) {
                lastLoggedState = state;
                Log.d(TAG, state);
            }

            if (remove) {
                Rect playerInsets = new Rect(insets);
                playerInsets.top = 0;
                return playerInsets;
            }
        } catch (Exception ex) {
            Log.e(TAG, "getPlayerStableInsets failure", ex);
        }

        return insets;
    }

    /**
     * The setting is a class of the Morphe Patches extension, which is only in the app if patches
     * of that bundle are applied too. Without it there is no settings screen, and the strip is removed.
     */
    private static boolean isEnabled() {
        try {
            return Settings.REMOVE_PLAYER_TOP_STRIP.get();
        } catch (LinkageError ex) {
            return true;
        }
    }

    /**
     * @return If the status bar is hidden, or false if the window has no insets yet.
     */
    private static boolean isStatusBarHidden(View decorView) {
        WindowInsets insets = decorView.getRootWindowInsets();
        if (insets == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return !insets.isVisible(WindowInsets.Type.statusBars());
        }
        return (decorView.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0;
    }

    private RemovePlayerTopStripPatch() {
    }
}
