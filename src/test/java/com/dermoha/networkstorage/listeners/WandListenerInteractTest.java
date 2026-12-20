package com.dermoha.networkstorage.listeners;

import org.bukkit.event.block.Action;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WandListenerInteractTest {
    @Test
    void airClicksAreHandledEvenThoughBukkitReportsThemCancelled() {
        assertFalse(WandListener.isIgnoredCancelledInteract(Action.RIGHT_CLICK_AIR, true));
        assertFalse(WandListener.isIgnoredCancelledInteract(Action.LEFT_CLICK_AIR, true));
    }

    @Test
    void cancelledBlockClicksAreIgnored() {
        assertTrue(WandListener.isIgnoredCancelledInteract(Action.LEFT_CLICK_BLOCK, true));
        assertTrue(WandListener.isIgnoredCancelledInteract(Action.RIGHT_CLICK_BLOCK, true));
    }

    @Test
    void uncancelledClicksAreHandled() {
        for (Action action : Action.values()) {
            assertFalse(WandListener.isIgnoredCancelledInteract(action, false));
        }
    }
}
