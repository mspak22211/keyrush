package com.keyrush.render;

import com.keyrush.InputTracker;
import com.keyrush.KeyRushConfig;
import com.keyrush.core.ScoringSystem;
import com.keyrush.core.TrainingSession;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Compact training panel just below the crosshair. */
public final class HudRenderer {
    private static final float PROMPT_SCALE = 1.5f;

    private final TrainingSession session;
    private final InputTracker input;

    public HudRenderer(TrainingSession session, InputTracker input) {
        this.session = session;
        this.input = input;
    }

    public void render(Minecraft client, GuiGraphics g) {
        if (session.state() != TrainingSession.State.ACTIVE) {
            return;
        }
        Font font = client.font;
        ScoringSystem s = session.scoring();

        String prompt = session.prompt().prompt();
        String hint = "PRESS [" + input.keyLabel(client, session.prompt()) + "]";
        double average = s.averageReactionMs();
        String row1 = "SCORE: " + s.score() + "   STREAK: " + s.streak()
                + "   MISSES: " + s.misses() + "/" + TrainingSession.MAX_MISSES;
        String row2 = "COMPLETED: " + s.completed() + "   AVG REACTION: "
                + (average < 0 ? "-" : Math.round(average) + " ms");

        int widest = Math.max((int) (font.width(prompt) * PROMPT_SCALE),
                Math.max(font.width(hint), Math.max(font.width(row1), font.width(row2))));
        int width = Math.max(210, widest + 12);
        int height = 63;
        int centerX = g.guiWidth() / 2;
        int left = centerX - width / 2;
        int top = g.guiHeight() / 2 + KeyRushConfig.HUD_OFFSET_Y;

        g.fill(left, top, left + width, top + height, KeyRushConfig.BACKGROUND);
        g.fill(left, top, left + width, top + 1, KeyRushConfig.ACCENT);

        g.drawString(font, "KEYRUSH", left + 5, top + 4, KeyRushConfig.ACCENT, false);
        if (session.showMiss(System.nanoTime())) {
            g.drawString(font, "MISS", left + width - 5 - font.width("MISS"), top + 4, KeyRushConfig.MISS, false);
        }

        g.pose().pushMatrix();
        g.pose().translate(centerX, top + 14);
        g.pose().scale(PROMPT_SCALE, PROMPT_SCALE);
        g.drawCenteredString(font, prompt, 0, 0, KeyRushConfig.TEXT);
        g.pose().popMatrix();

        g.drawCenteredString(font, hint, centerX, top + 29, KeyRushConfig.SECONDARY);
        g.drawCenteredString(font, row1, centerX, top + 42, KeyRushConfig.SECONDARY);
        g.drawCenteredString(font, row2, centerX, top + 52, KeyRushConfig.SECONDARY);
    }
}
