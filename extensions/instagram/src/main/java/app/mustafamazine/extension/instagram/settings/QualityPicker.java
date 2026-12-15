/*
 * Copyright 2026 Mustafa mazine contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.mustafamazine.extension.instagram.settings;

import android.app.Activity;
import android.app.AlertDialog;

import androidx.annotation.Nullable;

import app.mustafamazine.extension.instagram.media.PlaybackQuality;
import app.mustafamazine.extension.shared.L10n;
import app.mustafamazine.extension.shared.Logger;
import app.mustafamazine.extension.shared.Utils;
import app.mustafamazine.extension.shared.settings.MustafaMazinePause;

/**
 * A small list of playback qualities over Instagram, opened by the tab long press chosen in
 * {@link Settings#QUALITY_TAB_TARGET} (#93). A pick saves {@link Settings#PLAYBACK_QUALITY}, the
 * same choice the settings screen holds, so the next video that starts plays at it.
 *
 * <p>It offers itself only while the Default playback quality patch is in the build, its switch is
 * on and Mustafa mazine isn't paused. Otherwise {@link #show} answers false and the tab keeps what it
 * did before. Never throws.
 */
final class QualityPicker {
    private QualityPicker() {
    }

    /** Whether a pick would reach the player: the patch is in this build, its switch is on, no Pause. */
    static boolean offered() {
        try {
            return Utils.settingsReady() && !MustafaMazinePause.isPaused()
                    && PatchFamily.PLAYBACK_QUALITY.inBuild() && Settings.DEFAULT_PLAYBACK_QUALITY.get();
        } catch (Throwable t) {
            Logger.printException(() -> "Quality picker: could not decide whether to offer itself", t);
            return false;
        }
    }

    /** Shows the list over [activity]. False, showing nothing, when it isn't offered or can't be shown. */
    static boolean show(@Nullable Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed() || !offered()) return false;
            PlaybackQuality[] qualities = PlaybackQuality.values();
            CharSequence[] labels = new CharSequence[qualities.length];
            for (int i = 0; i < qualities.length; i++) labels[i] = MustafaMazinePreferenceFragment.playbackQualityLabel(qualities[i]);
            int checked = Settings.PLAYBACK_QUALITY.savedValue().ordinal();
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setTitle(L10n.t("Playback quality"))
                    .setSingleChoiceItems(labels, checked, (shown, which) -> {
                        choose(qualities[which]);
                        shown.dismiss();
                    })
                    .setNegativeButton(L10n.t("Cancel"), null)
                    .create();
            dialog.show();
            ScreenColors.dialog(dialog);
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "Quality picker: could not show the list", t);
            return false;
        }
    }

    /** Saves [quality] as the playback quality and says so. */
    static void choose(PlaybackQuality quality) {
        try {
            String label = MustafaMazinePreferenceFragment.playbackQualityLabel(quality);
            if (Settings.PLAYBACK_QUALITY.save(quality)) {
                Utils.showToastShort(L10n.f("Playback quality: %1$s. The next video uses it.", label));
            } else {
                Utils.showToastShort(L10n.t("Couldn't save the quality. Set it in Mustafa mazine settings."));
            }
        } catch (Throwable t) {
            Logger.printException(() -> "Quality picker: could not save the pick", t);
        }
    }
}
