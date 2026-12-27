package com.keyrush;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class KeyRushKeybindings {
    private static KeyMapping toggle;

    private KeyRushKeybindings() {
    }

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(KeyRushConfig.MOD_ID, "keyrush"));
        toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.keyrush.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN, // unbound by default
                category));
    }

    public static KeyMapping toggle() {
        return toggle;
    }
}
