package com.dermoha.networkstorage.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigInteger;
import java.util.Set;
import java.util.regex.Pattern;

/** Release selection and version precedence shared by the standalone plugins. */
public final class ModrinthVersions {
    private static final Pattern VERSION = Pattern.compile(
            "[vV]?[0-9]+(?:\\.[0-9]+)*(?:-[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?");
    private static final Set<String> PAPER_LOADERS = Set.of("paper", "bukkit", "spigot", "purpur");

    private ModrinthVersions() { }

    public static String latestRelease(JsonElement response, String minecraftVersion) {
        if (response == null || !response.isJsonArray()) return null;
        String best = null;
        for (JsonElement entry : response.getAsJsonArray()) {
            if (!entry.isJsonObject()) continue;
            JsonObject version = entry.getAsJsonObject();
            if (!"release".equals(string(version.get("version_type")))
                    || !containsAny(version.get("game_versions"), Set.of(minecraftVersion))
                    || !containsAny(version.get("loaders"), PAPER_LOADERS)) continue;
            String candidate = string(version.get("version_number"));
            if (!valid(candidate)) continue;
            if (best == null || isNewer(candidate, best)) best = candidate;
        }
        return best;
    }

    private static String string(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
                ? element.getAsString() : null;
    }

    private static boolean containsAny(JsonElement element, Set<String> values) {
        if (element == null || !element.isJsonArray()) return false;
        for (JsonElement entry : element.getAsJsonArray()) {
            if (values.contains(string(entry) == null ? "" : string(entry))) return true;
        }
        return false;
    }

    private static boolean valid(String version) {
        return version != null && VERSION.matcher(version).matches();
    }

    public static boolean isNewer(String latest, String current) {
        return valid(latest) && valid(current) && compare(latest, current) > 0;
    }

    private static int compare(String first, String second) {
        String[] a = first.replaceFirst("^[vV]", "").split("\\+", 2)[0].split("-", 2);
        String[] b = second.replaceFirst("^[vV]", "").split("\\+", 2)[0].split("-", 2);
        String[] x = a[0].split("\\.");
        String[] y = b[0].split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int comparison = new BigInteger(i < x.length ? x[i] : "0")
                    .compareTo(new BigInteger(i < y.length ? y[i] : "0"));
            if (comparison != 0) return comparison;
        }
        if (a.length != b.length) return a.length == 1 ? 1 : -1;
        if (a.length == 1) return 0;
        x = a[1].split("\\."); y = b[1].split("\\.");
        for (int i = 0; i < Math.min(x.length, y.length); i++) {
            boolean numericX = x[i].matches("[0-9]+"), numericY = y[i].matches("[0-9]+");
            int comparison = numericX && numericY ? new BigInteger(x[i]).compareTo(new BigInteger(y[i]))
                    : numericX != numericY ? (numericX ? -1 : 1) : x[i].compareTo(y[i]);
            if (comparison != 0) return comparison;
        }
        return Integer.compare(x.length, y.length);
    }
}
