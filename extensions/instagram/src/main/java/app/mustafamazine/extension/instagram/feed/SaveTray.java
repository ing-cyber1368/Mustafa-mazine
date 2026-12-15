/*
 * Copyright 2026 Mustafa mazine contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.mustafamazine.extension.instagram.feed;

import app.mustafamazine.extension.instagram.settings.FamilyNames;
import app.mustafamazine.extension.instagram.settings.Settings;
import app.mustafamazine.extension.shared.Utils;
import app.mustafamazine.extension.shared.diagnostics.HookStatus;

/** Helper for the "Skip the collections tray" patch. */
public final class SaveTray {

    private SaveTray() {}

    /**
     * Asked first in Instagram's check of whether a save opens the tray that asks you to start a
     * collection. True makes the check answer no, so the save shows the Saved message instead. False
     * while the switch is off, Mustafa mazine is paused or the settings aren't ready. Never throws.
     */
    public static boolean skip() {
        HookStatus.invoked(FamilyNames.SAVE_TRAY);
        try {
            return Utils.settingsReady() && Settings.SKIP_COLLECTIONS_TRAY.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.SAVE_TRAY, "switch read", t);
            return false;
        }
    }
}
