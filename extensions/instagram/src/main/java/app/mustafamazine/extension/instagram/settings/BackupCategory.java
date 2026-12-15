/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for Mustafa mazine (Instagram), 2026.
 */
package app.mustafamazine.extension.instagram.settings;

import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.category;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.mark;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.toggle;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.Row;
import app.mustafamazine.extension.shared.L10n;

/** Builds the Settings backup category of Mustafa mazine settings. */
final class BackupCategory {
    private BackupCategory() { }

    static void add(MustafaMazinePreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        PreferenceCategory backup = category(screen, L10n.t("Settings backup"), SettingsIcons.TOOLS,
                L10n.t("Save your Mustafa mazine choices to a file, or bring them back."));
        // Export and Import sit on the home page, at the bottom (#984, #970), and the category's own
        // page and a search show them here. These orders keep this page's order.
        page.exportConfiguration = new Row(context);
        page.exportConfiguration.setKey(MustafaMazinePreferenceFragment.EXPORT_ROW_KEY);
        page.exportConfiguration.setOrder(MustafaMazinePreferenceFragment.EXPORT_ORDER);
        page.exportConfiguration.setPersistent(false);
        page.exportConfiguration.setTitle(L10n.t("Export Mustafa mazine settings"));
        // With the profile picture patch in, the file carries the saved profiles too.
        page.exportConfiguration.setSummary(build.contains(PatchFamily.PROFILE_PICTURE)
                ? L10n.t("Choose a file for your installed patches' settings and saved profiles. Your login and history "
                        + "stay on this device.")
                : L10n.t("Choose a file for your installed patches' settings. Accounts and history stay on this device."));
        page.exportConfiguration.setOnPreferenceClickListener(p -> { page.pickConfiguration(false); return true; });
        backup.addPreference(mark(page.exportConfiguration, SettingsIcons.EXPORT));
        Preference dated = toggle(context, Settings.DATE_SETTINGS_EXPORT, L10n.t("Date in backup file names"),
                L10n.t("Add the current date and time when exporting settings. Off keeps MustafaMazine-settings.json."));
        dated.setOrder(MustafaMazinePreferenceFragment.DATE_IN_NAME_ORDER);
        backup.addPreference(dated);
        page.importConfiguration = new Row(context);
        page.importConfiguration.setKey(MustafaMazinePreferenceFragment.IMPORT_ROW_KEY);
        page.importConfiguration.setOrder(MustafaMazinePreferenceFragment.IMPORT_ORDER);
        page.importConfiguration.setPersistent(false);
        page.importConfiguration.setTitle(L10n.t("Import Mustafa mazine settings"));
        page.importConfiguration.setSummary(L10n.t("Choose a settings file. All valid choices apply together, and ones "
                + "this version doesn't know are skipped. The Undo row shows how long you can undo."));
        page.importConfiguration.setOnPreferenceClickListener(p -> { page.pickConfiguration(true); return true; });
        // A settings file comes in, so the download arrow, where it used to wear Export's own mark.
        backup.addPreference(mark(page.importConfiguration, SettingsIcons.DOWNLOADS));
        page.undoConfiguration = new Row(context);
        page.undoConfiguration.setKey("mustafamazine_undo_configuration");
        page.undoConfiguration.setOrder(MustafaMazinePreferenceFragment.UNDO_ORDER);
        page.undoConfiguration.setPersistent(false);
        page.undoConfiguration.setTitle(L10n.t("Undo settings import"));
        // Undo puts the earlier settings back for a while, which the history clock says better than a bin.
        backup.addPreference(mark(page.undoConfiguration, SettingsIcons.UPDATES));
        // Every setting back to how Mustafa mazine comes, at once and without a question; Undo shows under
        // the page, and the Undo row above takes it back too (#1091).
        Row resetAll = new Row(context);
        resetAll.setKey(MustafaMazinePreferenceFragment.RESET_ALL_ROW_KEY);
        resetAll.setOrder(MustafaMazinePreferenceFragment.RESET_ALL_ORDER);
        resetAll.setPersistent(false);
        resetAll.actsAtOnce = true;
        resetAll.setTitle(L10n.t("Reset all settings"));
        resetAll.setSummary(L10n.t("Puts every setting back to how Mustafa mazine comes. The locks, Pause, fonts and pictures "
                + "stay as they are, and so do saved profiles."));
        resetAll.setOnPreferenceClickListener(p -> { page.resetAllSettings(); return true; });
        backup.addPreference(mark(resetAll, SettingsIcons.SETTINGS));
        page.resetAllConfiguration = resetAll;
        page.showConfiguration();
    }
}
