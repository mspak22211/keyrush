package com.keyrush.render;

import com.keyrush.KeyRushConfig;
import com.keyrush.KeyRushKeybindings;
import com.keyrush.core.ScoringSystem;
import com.keyrush.core.TrainingSession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;

/** Centred results panel. It is a HUD element, not a Screen, so the game keeps running. */
public final class ResultsOverlay {
    private static final int WIDTH = 210;
    private static final int HEIGHT = 146;

    private final TrainingSession session;

    public ResultsOverlay(TrainingSession session) {
        this.session = session;
    }

    public void render(Minecraft client, GuiGraphics g) {
        if (session.state() != TrainingSession.State.RESULTS) {
            return;
        }
        Font font = client.font;
        ScoringSystem s = session.scoring();
        int left = g.guiWidth() / 2 - WIDTH / 2;
        int top = g.guiHeight() / 2 - HEIGHT / 2;
        int centerX = g.guiWidth() / 2;

        g.fill(left, top, left + WIDTH, top + HEIGHT, KeyRushConfig.BACKGROUND);
        g.fill(left, top, left + WIDTH, top + 2, KeyRushConfig.ACCENT);
        g.drawCenteredString(font, "KEYRUSH RESULTS", centerX, top + 9, KeyRushConfig.ACCENT);

        int y = top + 27;
        y = row(g, font, left, y, "Final score", Integer.toString(s.score()));
        y = row(g, font, left, y, "Completed actions", Integer.toString(s.completed()));
        y = row(g, font, left, y, "Mistakes", Integer.toString(s.misses()));
        y = row(g, font, left, y, "Accuracy", String.format(Locale.ROOT, "%.1f%%", s.accuracy()));
        y = row(g, font, left, y, "Average reaction", ms(s.averageReactionMs()));
        y = row(g, font, left, y, "Fastest reaction", ms(s.fastestReactionMs()));
        row(g, font, left, y, "Highest streak", Integer.toString(s.highestStreak()));

        String key = KeyRushKeybindings.toggle().getTranslatedKeyMessage().getString().toUpperCase(Locale.ROOT);
        g.drawCenteredString(font, "Press [" + key + "] to close", centerX, top + HEIGHT - 13,
                KeyRushConfig.SECONDARY);
    }

    private static int row(GuiGraphics g, Font font, int left, int y, String label, String value) {
        g.drawString(font, label, left + 12, y, KeyRushConfig.SECONDARY, false);
        g.drawString(font, value, left + WIDTH - 12 - font.width(value), y, KeyRushConfig.TEXT, false);
        return y + 14;
    }

    private static String ms(double value) {
        return value < 0 ? "-" : Math.round(value) + " ms";
    }
}
