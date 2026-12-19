package com.dermoha.networkstorage.listeners;

/** The action a storage wand performs when used on a container. */
public enum WandMode {
    ADD_CHEST("wand.mode.add_chest"),
    ADD_SENDER("wand.mode.add_sender"),
    ADD_TERMINAL("wand.mode.add_terminal"),
    REMOVE("wand.mode.remove");

    private final String languageKey;

    WandMode(String languageKey) {
        this.languageKey = languageKey;
    }

    public String languageKey() {
        return languageKey;
    }

    public WandMode next() {
        WandMode[] modes = values();
        return modes[(ordinal() + 1) % modes.length];
    }

    public static WandMode fromStored(String stored) {
        if (stored != null) {
            for (WandMode mode : values()) {
                if (mode.name().equals(stored)) {
                    return mode;
                }
            }
        }
        return ADD_CHEST;
    }
}
