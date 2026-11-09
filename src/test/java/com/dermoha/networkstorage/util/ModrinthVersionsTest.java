package com.dermoha.networkstorage.util;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModrinthVersionsTest {
    @Test void selectsHighestCompatibleStableReleaseRegardlessOfApiOrder() {
        String body = "[" + release("1.2", "release", "26.3", "paper") + ","
                + release("9.0", "beta", "26.3", "paper") + ","
                + release("8.0", "release", "26.2", "paper") + ","
                + release("7.0", "release", "26.3", "fabric") + ","
                + release("1.10", "release", "26.3", "spigot") + ","
                + release("1.9", "release", "26.3", "paper") + "]";
        assertEquals("1.10", ModrinthVersions.latestRelease(JsonParser.parseString(body), "26.3"));
    }

    @Test void ignoresIncompleteAndMalformedRecordsWithoutHidingGoodReleases() {
        String body = "[null,42,{}, {\"version_type\":\"release\",\"version_number\":\"99\"},"
                + release("not-a-version", "release", "26.3", "paper") + ","
                + release("2.0", "release", "26.3", "paper") + "]";
        assertEquals("2.0", ModrinthVersions.latestRelease(JsonParser.parseString(body), "26.3"));
        assertNull(ModrinthVersions.latestRelease(JsonParser.parseString("{}"), "26.3"));
        assertNull(ModrinthVersions.latestRelease(JsonParser.parseString("[]"), "26.3"));
        assertNull(ModrinthVersions.latestRelease(JsonParser.parseString("[" + release("2.0", "release", "26.2", "paper") + "]"), "26.3"));
    }

    @Test void comparesNumericPrereleaseAndBuildVersionsWithoutOverflow() {
        assertTrue(ModrinthVersions.isNewer("v2.0", "2.0-rc.1"));
        assertTrue(ModrinthVersions.isNewer("2.0-rc.10", "2.0-rc.2"));
        assertTrue(ModrinthVersions.isNewer("1.99999999999999999999", "1.2"));
        assertFalse(ModrinthVersions.isNewer("1.2.0+build.5", "1.2+build.1"));
        assertFalse(ModrinthVersions.isNewer("2.0-beta", "2.0"));
        assertFalse(ModrinthVersions.isNewer("garbage", "2.0"));
        assertFalse(ModrinthVersions.isNewer(null, "2.0"));
    }

    private String release(String version, String type, String game, String loader) {
        return "{\"version_number\":\"" + version + "\",\"version_type\":\"" + type
                + "\",\"game_versions\":[\"" + game + "\"],\"loaders\":[\"" + loader + "\"]}";
    }
}
