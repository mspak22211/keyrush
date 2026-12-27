# KEYRUSH build status (2026-12-27)

## Current state

- All source for stages 1-6 is written.
- **Gradle build has NOT been run.** The environment blocked the Fabric and Mojang servers.
- **Nothing has been tested inside Minecraft**, in singleplayer or multiplayer.
- Logic tests: 24 passed, 0 failed (Java 21, Gson 2.10). They cover `com.keyrush.core` only.

## Stages

| Stage | State |
|---|---|
| 1 Project setup | Written, compile not verified |
| 2 Keybind and input hooks | Written, not verified |
| 3 Training engine | Written, logic tested |
| 4 Scoring | Written, logic tested |
| 5 HUD | Written, not verified |
| 6 Results and persistence | Persistence logic tested, overlay not verified |
| 7 Testing and release | Outstanding |

## Highest compile risk

1. `MouseHandlerMixin`: method `onButton(long, MouseButtonInfo, int)`. Name and parameter type were checked in third-party sources; the full signature was not.
2. Other Minecraft and Fabric calls in `InputTracker`, `HudRenderer` and `KeyRushClient`.
3. Versions in `gradle.properties` (`loom_version` is a SNAPSHOT).

## In-game checks still needed (spec Part 16)

- Keys (1-8): defaults, custom keys, R on slot 9, Mouse Button 4 and 5, rebinding without restart.
- Gameplay (9-20): prompts advance on the already-selected slot, held keys count once, chat and inventory are ignored, third miss ends the session.
- Multiplayer (21-30): works on a server without the mod installed there, movement unaffected.
- UI (31-38): crosshair clear at every GUI scale, five stats visible, results do not pause, toggle cycle.

## Design decisions

- Conflicting or unbound keys block the start. A conflict created mid-session ends the session.
- F3 combinations are ignored.
- The red MISS label hides after 0.6 s. It is display only; there are no game timers.

## To resume

Build (see README), then give Claude this folder plus the first error from the log.
