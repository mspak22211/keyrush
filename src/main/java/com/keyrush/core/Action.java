package com.keyrush.core;

/** The ten training prompts. Ordinals 0-8 match hotbar indexes 0-8. */
public enum Action {
    SLOT_1, SLOT_2, SLOT_3, SLOT_4, SLOT_5, SLOT_6, SLOT_7, SLOT_8, SLOT_9, OFFHAND;

    public String prompt() {
        return this == OFFHAND ? "OFFHAND" : "SELECT SLOT " + (ordinal() + 1);
    }

    /** Name used in warnings. */
    public String label() {
        return this == OFFHAND ? "Offhand" : "Hotbar Slot " + (ordinal() + 1);
    }
}
