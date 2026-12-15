/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for Mustafa mazine (Instagram), 2026.
 */
package app.mustafamazine.extension.instagram.settings;

import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.STAYS_WHILE_PAUSED;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.category;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.info;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.mark;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.toggle;

import android.content.Context;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.ClearRow;
import app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.ExportRow;
import app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.Row;
import app.mustafamazine.extension.shared.L10n;
import app.mustafamazine.extension.shared.settings.BaseSettings;
import app.mustafamazine.extension.shared.settings.preference.ClearLogBufferPreference;
import app.mustafamazine.extension.shared.settings.preference.ExportDiagnosticReportPreference;
import app.mustafamazine.extension.shared.settings.preference.LogBufferManager;

/** Builds the Pause and diagnostics category of Mustafa mazine settings. */
final class PauseCategory {
    private PauseCategory() { }

    static void add(MustafaMazinePreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        // Named for its rows: the screen's own title already says Mustafa mazine. It folds like the others,
        // and opens by itself while paused, locked or showing an interrupted save.
        PreferenceCategory mustafamazine = category(screen, L10n.t("Pause and diagnostics"), SettingsIcons.PAUSE,
                L10n.t("Pause Mustafa mazine, lock these settings, or make a report when something breaks."));
        page.recovery = mustafamazine;
        mustafamazine.addPreference(mark(toggle(context, BaseSettings.PAUSED, L10n.t("Pause Mustafa mazine"),
                L10n.t("From the next start, every switch but Debug logging acts as if it were off. "
                        + "Changes made when you patched stay in, and your choices stay saved.")), SettingsIcons.PATCHED));
        // Lock these settings (#301), under Pause, which it locks too. Its words follow the lock's state.
        Row lock = page.settingsLock = new Row(context);
        lock.setKey(MustafaMazinePreferenceFragment.LOCK_ROW_KEY);
        lock.setPersistent(false);
        MustafaMazinePreferenceFragment.showLockRow(lock, SettingsLock.state());
        lock.setOnPreferenceClickListener(p -> {
            page.tapLock();
            return true;
        });
        mustafamazine.addPreference(mark(lock, SettingsIcons.LOCK));
        // Debug logging also fills the exported report and turns on error toasts (Logger).
        mustafamazine.addPreference(mark(toggle(context, BaseSettings.DEBUG, L10n.t("Debug logging"),
                L10n.t("Record patch activity and show errors for a bug report. Leave off during normal use.")), SettingsIcons.BUG));
        ExportDiagnosticReportPreference export = page.exportDiagnostics = page.new ExportRow(context);
        export.setTitle(L10n.t("Export diagnostic report"));
        export.setSummary(L10n.f("Copy a quick report or save the full one to %1$s. Links, IDs, cookies and sign-in "
                + "details are left out. Check it for other private text before you share it.",
                L10n.isolate(LogBufferManager.reportFolder(context))));
        mustafamazine.addPreference(mark(export, SettingsIcons.LICENSE));
        ClearLogBufferPreference clear = new ClearRow(context);
        clear.setTitle(L10n.t("Clear diagnostic data"));
        clear.setClearAndUndoSummaries(L10n.t("Empties the activity log and any kept crash that a diagnostic report would include."),
                L10n.t("Diagnostic data cleared. Tap again to put it back."));
        mustafamazine.addPreference(mark(clear, SettingsIcons.DELETE));
        String stays = PatchFamily.staysWhilePausedSummary(build);
        if (stays != null) mustafamazine.addPreference(info(context, L10n.t(STAYS_WHILE_PAUSED), stays));
    }
}
