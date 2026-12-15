/*
 * Copyright 2026 Mustafa mazine contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.mustafamazine.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;

import app.mustafamazine.extension.instagram.media.PlaybackQuality;
import app.mustafamazine.extension.instagram.misc.FontChoice;
import app.mustafamazine.extension.instagram.reels.ReelTapChoice;
import app.mustafamazine.extension.shared.SettingsContextRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * A report line prints the choice beside its family's switches, so a report shows what a switch
 * that's on picked. #85's report said Default playback quality was on and left out the quality.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ChoiceReportTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        Settings.DEFAULT_PLAYBACK_QUALITY.resetToDefault();
        Settings.PLAYBACK_QUALITY.resetToDefault();
        Settings.FONT.resetToDefault();
        Settings.TEXT_SIZE.resetToDefault();
        Settings.KEEP_REELS_MUTED.resetToDefault();
        Settings.REEL_TAP_CHOICE.resetToDefault();
    }

    @Test
    public void thePlaybackQualityLineSaysWhichQuality() {
        Settings.DEFAULT_PLAYBACK_QUALITY.save(true);
        Settings.PLAYBACK_QUALITY.save(PlaybackQuality.HIGHEST);
        assertEquals("Default playback quality: on (mustafamazine_default_playback_quality=on, mustafamazine_playback_quality=HIGHEST)",
                line(PatchFamily.PLAYBACK_QUALITY));

        Settings.DEFAULT_PLAYBACK_QUALITY.save(false);
        assertEquals("Default playback quality: disabled by its switch (mustafamazine_default_playback_quality=off,"
                + " mustafamazine_playback_quality=HIGHEST)", line(PatchFamily.PLAYBACK_QUALITY));
    }

    @Test
    public void aChoiceWithNoSwitchSaysWhatWasPicked() {
        Settings.FONT.save(FontChoice.SYSTEM);
        assertEquals("Font: a choice, not a switch (mustafamazine_font=SYSTEM, mustafamazine_text_size_percent=100)", line(PatchFamily.FONT));
        // The text size (#682) shows beside the font, so a report says why the text is big or small.
        Settings.TEXT_SIZE.save(130);
        assertEquals("Font: a choice, not a switch (mustafamazine_font=SYSTEM, mustafamazine_text_size_percent=130)", line(PatchFamily.FONT));
    }

    @Test
    public void theReelTapLineSaysWhatATapDoes() {
        Settings.REEL_TAP_CHOICE.save(ReelTapChoice.PAUSE);
        // The pause button switch (#706), the long press buttons (#943) and No menu on a long press (#187) show too,
        // since they change what a touch does.
        assertEquals("Control taps and volume on Reels: on (mustafamazine_keep_reels_muted=off, "
                        + "mustafamazine_reel_tap_button_first=off, mustafamazine_reel_long_press_buttons=off, "
                        + "mustafamazine_reel_no_long_press_menu=off, mustafamazine_reel_tap_choice=PAUSE)",
                line(PatchFamily.REEL_TAP_AND_VOLUME));
    }

    /** Buttons picked to hide work with the group switch off, so the line says on (#252). */
    @Test
    public void theShareSheetLineCountsThePickedButtons() {
        try {
            Settings.HIDDEN_SHARE_SHEET_BUTTONS.save("copy_link");
            assertEquals("Hide group buttons on the share sheet: on (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=off, mustafamazine_hide_share_sheet_people=off, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=off, mustafamazine_more_quick_send_people=off, mustafamazine_hidden_share_sheet_buttons=copy_link)", line(PatchFamily.SHARE_SHEET));

            Settings.HIDDEN_SHARE_SHEET_BUTTONS.save("");
            assertEquals("Hide group buttons on the share sheet: disabled by its switch (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=off, mustafamazine_hide_share_sheet_people=off, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=off, mustafamazine_more_quick_send_people=off, mustafamazine_hidden_share_sheet_buttons=)", line(PatchFamily.SHARE_SHEET));

            // Hide the search bar is a switch of the family too, so it alone makes the line say on (#545),
            // through the family's other switches, since the group switch it's named after is off (#979).
            Settings.HIDE_SHARE_SHEET_SEARCH.save(true);
            assertEquals("Hide group buttons on the share sheet: on through its other switches (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=on, mustafamazine_hide_share_sheet_people=off, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=off, mustafamazine_more_quick_send_people=off, mustafamazine_hidden_share_sheet_buttons=)", line(PatchFamily.SHARE_SHEET));

            // So is More people when you hold Share (discussion #811).
            Settings.HIDE_SHARE_SHEET_SEARCH.save(false);
            Settings.MORE_QUICK_SEND_PEOPLE.save(true);
            assertEquals("Hide group buttons on the share sheet: on through its other switches (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=off, mustafamazine_hide_share_sheet_people=off, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=off, mustafamazine_more_quick_send_people=on, mustafamazine_hidden_share_sheet_buttons=)", line(PatchFamily.SHARE_SHEET));

            // And Turn on Hold Share to send (#889).
            Settings.MORE_QUICK_SEND_PEOPLE.save(false);
            Settings.QUICK_SEND.save(true);
            assertEquals("Hide group buttons on the share sheet: on through its other switches (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=off, mustafamazine_hide_share_sheet_people=off, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=on, mustafamazine_more_quick_send_people=off, mustafamazine_hidden_share_sheet_buttons=)", line(PatchFamily.SHARE_SHEET));

            // And Hide people until you search (#899).
            Settings.QUICK_SEND.save(false);
            Settings.HIDE_SHARE_SHEET_PEOPLE.save(true);
            assertEquals("Hide group buttons on the share sheet: on through its other switches (mustafamazine_hide_share_sheet_group=off,"
                    + " mustafamazine_hide_share_sheet_search=off, mustafamazine_hide_share_sheet_people=on, mustafamazine_share_sheet_people_after_search=off, mustafamazine_quick_send=off, mustafamazine_more_quick_send_people=off, mustafamazine_hidden_share_sheet_buttons=)", line(PatchFamily.SHARE_SHEET));
        } finally {
            Settings.HIDDEN_SHARE_SHEET_BUTTONS.resetToDefault();
            Settings.HIDE_SHARE_SHEET_SEARCH.resetToDefault();
            Settings.HIDE_SHARE_SHEET_PEOPLE.resetToDefault();
            Settings.MORE_QUICK_SEND_PEOPLE.resetToDefault();
            Settings.QUICK_SEND.resetToDefault();
        }
    }

    @Test
    public void familiesWithoutAChoiceKeepTheirLine() {
        Settings.TURN_OFF_HDR_BOOSTS.save(true);
        try {
            assertEquals("Turn off HDR brightness boosts: on (mustafamazine_turn_off_hdr_boosts=on)", line(PatchFamily.HDR_BOOST));
        } finally {
            Settings.TURN_OFF_HDR_BOOSTS.resetToDefault();
        }
    }

    /** The menu items line shows what's left out and Menu order's order (#1016), so a report says why a menu looks as it does. */
    @Test
    public void theMenuItemsLineShowsTheOrder() {
        try {
            Settings.HIDDEN_MENU_ITEMS.save("MUTE");
            Settings.MENU_ORDER.save("SAVE,story:COPY_USERNAME");
            String line = line(PatchFamily.MENU_ITEMS);
            assertTrue(line, line.startsWith("Three-dot menu items: "));
            assertTrue(line, line.endsWith("mustafamazine_hidden_menu_items=MUTE, mustafamazine_menu_order=SAVE,story:COPY_USERNAME)"));
        } finally {
            Settings.HIDDEN_MENU_ITEMS.resetToDefault();
            Settings.MENU_ORDER.resetToDefault();
        }
    }

    private static String line(PatchFamily family) {
        return PatchFamily.reportLines(EnumSet.of(family), false).get(0);
    }
}
