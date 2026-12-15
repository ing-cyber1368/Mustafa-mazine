/*
 * Copyright 2026 Mustafa mazine contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.mustafamazine.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import app.mustafamazine.extension.instagram.misc.AppIcon;
import app.mustafamazine.extension.instagram.misc.AppIconChoice;
import app.mustafamazine.extension.shared.SettingsContextRule;

/**
 * An icon theme (#951): the phone's package manager answers the theme's icon for every alias of
 * Instagram, so the App icon list showed the same icon on every row and the settings logos matched.
 * Each choice still shows its own icon, and the row says the home screen keeps the theme's.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 37)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class AppIconThemeTest {
    private static final String INSTAGRAM_ALIAS = "com.instagram.android.activity.MainTabActivity";
    private static final String MUSTAFAMAZINE_ALIAS = INSTAGRAM_ALIAS + ".mustafamazine_mustafamazine";
    private static final int INSTAGRAM_ICON = android.R.drawable.ic_menu_add;
    private static final int MUSTAFAMAZINE_ICON = android.R.drawable.ic_delete;
    private static final int SIZE = 48;

    private static final String GLASS = "Instagram in glass. It shows once you leave Instagram. If the icon is gone "
            + "from your home screen, add it again from the app drawer.";
    private static final String THEMED = "Your phone's icon theme draws its own icon for Instagram, so the home "
            + "screen keeps showing that one. Custom app icon still works.";

    @Rule public final SettingsContextRule settings = new SettingsContextRule();
    private Context context;

    @Before public void prepare() {
        context = RuntimeEnvironment.getApplication();
        Settings.APP_ICON.resetToDefault();
    }

    @After public void restore() {
        Settings.APP_ICON.resetToDefault();
    }

    private void addAlias(String name, int icon) {
        ActivityInfo alias = new ActivityInfo();
        alias.packageName = context.getPackageName();
        alias.name = name;
        alias.icon = icon;
        alias.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).addOrUpdateActivity(alias);
    }

    private void addAliases() {
        addAlias(INSTAGRAM_ALIAS, INSTAGRAM_ICON);
        addAlias(MUSTAFAMAZINE_ALIAS, MUSTAFAMAZINE_ICON);
    }

    /** What an icon theme does: one icon of its own for each of Instagram's icon resources. */
    private void putOnATheme() throws Exception {
        Drawable theirs = new ColorDrawable(Color.RED);
        Shadows.shadowOf(context.getPackageManager()).addDrawableResolution(context.getPackageName(), INSTAGRAM_ICON, theirs);
        Shadows.shadowOf(context.getPackageManager()).addDrawableResolution(context.getPackageName(), MUSTAFAMAZINE_ICON, theirs);
        // The stand-in holds: the package manager now draws the theme's icon for Mustafa mazine's alias.
        PackageManager manager = context.getPackageManager();
        ActivityInfo mustafamazine = manager.getActivityInfo(new ComponentName(context.getPackageName(), MUSTAFAMAZINE_ALIAS),
                PackageManager.MATCH_DISABLED_COMPONENTS);
        assertTrue("the theme reaches the package manager", render(mustafamazine.loadIcon(manager)).sameAs(render(theirs)));
    }

    private static Bitmap render(Drawable drawable) {
        Drawable copy = drawable.getConstantState() != null ? drawable.getConstantState().newDrawable() : drawable;
        Bitmap drawn = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        copy.setBounds(0, 0, SIZE, SIZE);
        copy.draw(new Canvas(drawn));
        return drawn;
    }

    @Test public void underAnIconThemeEachChoiceStillShowsItsOwnIcon() throws Exception {
        addAliases();
        putOnATheme();
        Drawable instagram = AppIcon.preview(context, AppIconChoice.INSTAGRAM);
        Drawable mustafamazine = AppIcon.preview(context, AppIconChoice.MUSTAFAMAZINE);
        assertNotNull(instagram);
        assertNotNull(mustafamazine);
        assertTrue("Mustafa mazine's row shows Mustafa mazine's icon", render(mustafamazine).sameAs(render(context.getDrawable(MUSTAFAMAZINE_ICON))));
        assertTrue("Instagram's row shows Instagram's", render(instagram).sameAs(render(context.getDrawable(INSTAGRAM_ICON))));
        assertFalse("every row looked the same", render(mustafamazine).sameAs(render(instagram)));
        // The settings page logo draws from the same icons, so Mustafa mazine's logo and Instagram's icon differ too.
        assertFalse(render(SettingsHeader.icon(context, ScreenColors.DEFAULT)).sameAs(render(SettingsHeader.instagramIcon(context))));
    }

    @Test public void theRowSaysWhenTheIconThemeKeepsItsOwnIcon() throws Exception {
        addAliases();
        putOnATheme();
        assertTrue(AppIcon.iconThemed(context));
        MustafaMazinePreferenceFragment.AppIconRow row = MustafaMazinePreferenceFragment.appIconRow(context);
        row.setValue(AppIconChoice.GLASS.name());
        assertEquals(GLASS + " " + THEMED, String.valueOf(row.getSummary()));
    }

    @Test public void withoutAThemeTheRowSaysNothingMore() {
        addAliases();
        assertFalse(AppIcon.iconThemed(context));
        MustafaMazinePreferenceFragment.AppIconRow row = MustafaMazinePreferenceFragment.appIconRow(context);
        row.setValue(AppIconChoice.GLASS.name());
        assertEquals(GLASS, String.valueOf(row.getSummary()));
    }

    /** Two aliases drawing the same icon can't tell a theme apart, and a build without the patch has none. */
    @Test public void itSaysThemedOnlyWhenTheOwnIconsDiffer() throws Exception {
        assertFalse("no aliases", AppIcon.iconThemed(context));
        addAlias(INSTAGRAM_ALIAS, INSTAGRAM_ICON);
        addAlias(MUSTAFAMAZINE_ALIAS, INSTAGRAM_ICON);
        Shadows.shadowOf(context.getPackageManager()).addDrawableResolution(context.getPackageName(), INSTAGRAM_ICON,
                new ColorDrawable(Color.RED));
        assertFalse("the same own icon", AppIcon.iconThemed(context));
    }
}
