/*
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Modified for Mustafa mazine (Instagram), 2026.
 */
package app.mustafamazine.extension.instagram.settings;

import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.category;
import static app.mustafamazine.extension.instagram.settings.MustafaMazinePreferenceFragment.toggle;

import android.content.Context;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.mustafamazine.extension.shared.L10n;

/** Builds the Version warnings category of Mustafa mazine settings, named Updates until 2026-10-27. */
final class UpdatesCategory {
    private UpdatesCategory() { }

    static void add(MustafaMazinePreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        if (build.contains(PatchFamily.BUILD_EXPIRED_POPUP)) {
            PreferenceCategory updates = category(screen, L10n.t("Version warnings"), SettingsIcons.UPDATES,
                    L10n.t("Stop Instagram from saying this version is too old."));
            updates.addPreference(toggle(context, Settings.REMOVE_BUILD_EXPIRED_POPUP,
                    L10n.t("Remove build expired popup"),
                    L10n.t("Instagram stops showing the screen that says this version is too old. A patched build "
                            + "doesn't update on its own, so this keeps it usable.")));
        }
    }
}
