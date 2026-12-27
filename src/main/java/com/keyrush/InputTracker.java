package com.keyrush;

import com.keyrush.core.Action;
import com.keyrush.core.BindingValidator;
import com.keyrush.core.MouseNames;
import com.keyrush.core.TrainingSession;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Turns real key and mouse presses into training actions. It only observes:
 * nothing is cancelled, so vanilla controls behave exactly as before.
 * Bindings are read from the options on every use, so changes apply at once.
 */
public final class InputTracker {
    private final TrainingSession session;

    public InputTracker(TrainingSession session) {
        this.session = session;
    }

    /** Called by the mixins for initial presses only (never key repeat or release). */
    public void onPress(InputConstants.Key key) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            return;
        }
        sync(client);
        if (client.screen != null || client.getOverlay() != null) {
            return;
        }
        // F3 + key is a debug shortcut, not a training input.
        if (GLFW.glfwGetKey(client.getWindow().handle(), GLFW.GLFW_KEY_F3) == GLFW.GLFW_PRESS) {
            return;
        }

        if (key.equals(KeyBindingHelper.getBoundKeyOf(KeyRushKeybindings.toggle()))) {
            toggle(client);
            return;
        }
        if (session.state() != TrainingSession.State.ACTIVE) {
            return;
        }
        for (Action action : Action.values()) {
            if (key.equals(boundKey(client, action))) {
                session.press(action, System.nanoTime());
                return;
            }
        }
        // Any other key is ignored: it is never a mistake.
    }

    /** Suspends while a GUI is open and resumes the same prompt afterwards. */
    public void sync(Minecraft client) {
        if (client.player == null || session.state() != TrainingSession.State.ACTIVE) {
            return;
        }
        boolean gui = client.screen != null || client.getOverlay() != null;
        if (gui) {
            session.setSuspended(true, System.nanoTime());
        } else if (session.isSuspended()) {
            session.setSuspended(false, System.nanoTime());
            // Controls may have been changed while the GUI was open.
            List<String> problems = bindingProblems(client);
            if (!problems.isEmpty()) {
                warn(client, problems);
                session.end();
            }
        }
    }

    private void toggle(Minecraft client) {
        switch (session.state()) {
            case INACTIVE -> {
                List<String> problems = bindingProblems(client);
                if (problems.isEmpty()) {
                    session.start(System.nanoTime());
                } else {
                    warn(client, problems);
                }
            }
            case ACTIVE -> session.end();
            case RESULTS -> session.dismiss();
        }
    }

    public InputConstants.Key boundKey(Minecraft client, Action action) {
        KeyMapping mapping = action == Action.OFFHAND
                ? client.options.keySwapOffhand
                : client.options.keyHotbarSlots[action.ordinal()];
        return KeyBindingHelper.getBoundKeyOf(mapping);
    }

    /** The configured input, ready for the HUD. */
    public String keyLabel(Minecraft client, Action action) {
        InputConstants.Key key = boundKey(client, action);
        if (key.getType() == InputConstants.Type.MOUSE) {
            return MouseNames.of(key.getValue());
        }
        return key.getDisplayName().getString().toUpperCase(Locale.ROOT);
    }

    private List<String> bindingProblems(Minecraft client) {
        List<String> keys = new ArrayList<>();
        for (Action action : Action.values()) {
            keys.add(boundKey(client, action).getName());
        }
        return BindingValidator.problems(keys,
                KeyBindingHelper.getBoundKeyOf(KeyRushKeybindings.toggle()).getName());
    }

    /** Local chat line: it is never sent to the server. */
    private void warn(Minecraft client, List<String> problems) {
        client.player.displayClientMessage(Component.literal(
                "[KEYRUSH] Fix these in Options > Controls:").withStyle(ChatFormatting.RED), false);
        for (String problem : problems) {
            client.player.displayClientMessage(
                    Component.literal(" - " + problem).withStyle(ChatFormatting.RED), false);
        }
    }
}
