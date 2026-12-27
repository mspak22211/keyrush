package com.keyrush;

/** Fixed V1 settings. Colours are ARGB. */
public final class KeyRushConfig {
    public static final String MOD_ID = "keyrush";
    public static final String STATS_FILE = "keyrush_stats.json";

    public static final int BACKGROUND = 0xE6171B21;
    public static final int ACCENT = 0xFF27C987;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int SECONDARY = 0xFFB8BEC6;
    public static final int MISS = 0xFFFF5555;

    /** Gap between the screen centre and the top of the HUD, so the crosshair stays clear. */
    public static final int HUD_OFFSET_Y = 12;

    private KeyRushConfig() {
    }
}
