package com.dermoha.networkstorage.managers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WirelessDurabilityTest {
    @Test
    void keepsUnlimitedSentinelAndClampsEverythingElse() {
        assertEquals(-1, ConfigManager.normalizeWirelessTerminalDurability(-1));
        assertEquals(1, ConfigManager.normalizeWirelessTerminalDurability(0));
        assertEquals(1, ConfigManager.normalizeWirelessTerminalDurability(-5));
        assertEquals(100, ConfigManager.normalizeWirelessTerminalDurability(100));
        assertEquals(1_000_000, ConfigManager.normalizeWirelessTerminalDurability(2_000_000));
    }
}
