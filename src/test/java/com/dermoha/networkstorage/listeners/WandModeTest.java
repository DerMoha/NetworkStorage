package com.dermoha.networkstorage.listeners;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WandModeTest {
    @Test
    void cyclesThroughAllModesAndWraps() {
        assertEquals(WandMode.ADD_SENDER, WandMode.ADD_CHEST.next());
        assertEquals(WandMode.ADD_TERMINAL, WandMode.ADD_SENDER.next());
        assertEquals(WandMode.REMOVE, WandMode.ADD_TERMINAL.next());
        assertEquals(WandMode.ADD_CHEST, WandMode.REMOVE.next());
    }

    @Test
    void unknownOrMissingStoredModeFallsBackToAddChest() {
        assertEquals(WandMode.ADD_CHEST, WandMode.fromStored(null));
        assertEquals(WandMode.ADD_CHEST, WandMode.fromStored("bogus"));
        assertEquals(WandMode.ADD_TERMINAL, WandMode.fromStored("ADD_TERMINAL"));
    }
}
