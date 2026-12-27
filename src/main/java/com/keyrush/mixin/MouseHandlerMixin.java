package com.keyrush.mixin;

import com.keyrush.InputTracker;
import com.keyrush.KeyRushClient;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observes mouse button presses. Scrolling and movement use other methods. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void keyrush$onButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        InputTracker input = KeyRushClient.input();
        if (input != null && action == GLFW.GLFW_PRESS && window == Minecraft.getInstance().getWindow().handle()) {
            input.onPress(InputConstants.Type.MOUSE.getOrCreate(info.button()));
        }
    }
}
