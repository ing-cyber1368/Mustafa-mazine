/*
 * Copyright 2026 Mustafa mazine contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.mustafamazine.extension.instagram.comment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.mustafamazine.extension.instagram.settings.FamilyNames;
import app.mustafamazine.extension.instagram.settings.Settings;
import app.mustafamazine.extension.shared.SettingsContextRule;
import app.mustafamazine.extension.shared.diagnostics.HookStatus;
import app.mustafamazine.extension.shared.settings.BaseSettings;
import app.mustafamazine.extension.shared.settings.MustafaMazinePause;
import app.mustafamazine.extension.shared.settings.PauseForTests;

/** When a tap on a comment's row is kept from starting a reply, and that the reply goes on whenever that can't be told. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 37})
public class CommentTapReplyTest {
    @Rule public final SettingsContextRule settings = new SettingsContextRule();

    @Before
    public void prepare() {
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        Settings.COMMENT_TAP_NO_REPLY.resetToDefault();
        HookStatus.clear();
    }

    @After
    public void restore() {
        Settings.COMMENT_TAP_NO_REPLY.resetToDefault();
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** Off to start, so a tap replies as it always has, and the hook still says it ran. */
    @Test
    public void offToStartTheTapReplies() {
        assertEquals(Boolean.FALSE, Settings.COMMENT_TAP_NO_REPLY.defaultValue);
        assertEquals(0, CommentTapReply.skipReply());
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains(FamilyNames.COMMENT_TAP_REPLY));
        assertFalse(report, report.contains(CommentTapReply.COUNT_KEPT));
    }

    /** Switched on, every tap is kept from replying, and each one is counted. */
    @Test
    public void onKeepsEachTapFromReplying() {
        Settings.COMMENT_TAP_NO_REPLY.save(true);
        assertEquals(1, CommentTapReply.skipReply());
        assertEquals(1, CommentTapReply.skipReply());
        String report = HookStatus.report().toString();
        assertTrue(report, report.contains(CommentTapReply.COUNT_KEPT));
    }

    /** Paused or asked before the settings are read, the tap replies. */
    @Test
    public void pausedAndUnreadyLetTheTapReply() {
        Settings.COMMENT_TAP_NO_REPLY.save(true);

        BaseSettings.PAUSED.save(true);
        PauseForTests.pause(MustafaMazinePause.Reason.SWITCH);
        assertEquals(0, CommentTapReply.skipReply());
        BaseSettings.PAUSED.save(false);
        PauseForTests.resume();

        SettingsContextRule.withoutContext(() -> assertEquals(0, CommentTapReply.skipReply()));

        assertEquals(1, CommentTapReply.skipReply());
    }

    /** A switch that throws lets the tap reply and says the hook threw. */
    @Test
    public void aThrowingSwitchLetsTheTapReplyAndIsReported() {
        assertEquals(0, CommentTapReply.skipReplyWhen(() -> {
            throw new IllegalStateException("settings went away");
        }));
        String missing = HookStatus.missing(FamilyNames.COMMENT_TAP_REPLY).toString();
        assertTrue(missing, missing.contains("'" + CommentTapReply.TAP + "'"));
        assertTrue(missing, missing.contains(IllegalStateException.class.getName()));
    }
}
