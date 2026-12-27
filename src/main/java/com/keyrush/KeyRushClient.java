package com.keyrush;

import com.keyrush.core.ChallengeGenerator;
import com.keyrush.core.StatsManager;
import com.keyrush.core.TrainingSession;
import com.keyrush.render.HudRenderer;
import com.keyrush.render.ResultsOverlay;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.Random;

public final class KeyRushClient implements ClientModInitializer {
    private static InputTracker input;

    /** Null until the mod has initialised. */
    public static InputTracker input() {
        return input;
    }

    @Override
    public void onInitializeClient() {
        KeyRushKeybindings.register();

        StatsManager stats = new StatsManager(
                FabricLoader.getInstance().getConfigDir().resolve(KeyRushConfig.STATS_FILE));
        TrainingSession session = new TrainingSession(new ChallengeGenerator(new Random()), stats::record);
        input = new InputTracker(session);

        HudRenderer hud = new HudRenderer(session, input);
        ResultsOverlay results = new ResultsOverlay(session);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(KeyRushConfig.MOD_ID, "overlay"),
                (graphics, delta) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null) {
                        return;
                    }
                    input.sync(client);
                    hud.render(client, graphics);
                    results.render(client, graphics);
                });

        ClientTickEvents.END_CLIENT_TICK.register(client -> input.sync(client));

        // Leaving a server or closing the game keeps the progress made so far.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            session.end();
            session.dismiss();
        }));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> session.end());
    }
}
