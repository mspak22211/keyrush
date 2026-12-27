package com.keyrush.mixin;

import com.keyrush.InputTracker;
import com.keyrush.KeyRushClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes key presses. Fabric has no in-game key event, hence this small hook. */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void keyrush$onKey(long window, int action, KeyEvent event, CallbackInfo ci) {
        InputTracker input = KeyRushClient.input();
        // GLFW_PRESS only: GLFW_REPEAT from a held key is ignored.
        if (input != null && action == GLFW.GLFW_PRESS && window == Minecraft.getInstance().getWindow().handle()) {
            input.onPress(InputConstants.getKey(event));
        }
    }
}
