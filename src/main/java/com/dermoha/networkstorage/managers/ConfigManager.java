package com.dermoha.networkstorage.managers;

import com.dermoha.networkstorage.NetworkStoragePlugin;
import com.dermoha.networkstorage.gui.SortType;
import com.dermoha.networkstorage.storage.NetworkAccessRules;
import com.dermoha.networkstorage.util.NetworkStorageConstants;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigManager implements NetworkAccessRules {

    public static final int UNLIMITED_WIRELESS_TERMINAL_DURABILITY = -1;

    private final NetworkStoragePlugin plugin;
    private FileConfiguration config;

    public enum NetworkMode {
        PLAYER,
        GLOBAL
    }

    public ConfigManager(NetworkStoragePlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    private void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
        setDefaults();
        plugin.saveConfig();
    }

    private void setDefaults() {
        config.addDefault("network-mode", "PLAYER");
        config.addDefault("max-chests-per-network", 100);
        config.addDefault("max-terminals-per-network", 100);
        config.addDefault("max-sender-chests-per-network", 100);
        config.addDefault("sender-chest-transfer-interval-seconds", 5);
        config.addDefault("auto-save-interval-minutes", 5);
        config.addDefault("enable-permissions", true);
        config.addDefault("enable-trust-system", true);
        config.addDefault("protect-network-containers", true);
        config.addDefault("enable-comparator-output", true);
        config.addDefault("logging.scan-completions", false);
        config.addDefault("language", "en");
        config.addDefault("default-sort", "ALPHABETICAL");
        config.addDefault("wireless-terminal-durability", 100);
        config.addDefault("wireless-terminal-break-on-zero", false);
        config.addDefault("wand-material", "BLAZE_ROD");
        config.addDefault("wireless-terminal-material", "RECOVERY_COMPASS");
        config.addDefault("terminal-block-type", "CHEST");
        config.addDefault("custom-model-data.wireless-terminal", 10001);
        config.addDefault("custom-model-data.wand", 10002);
        config.addDefault("custom-model-data.gui.terminal.prev-page", 10101);
        config.addDefault("custom-model-data.gui.terminal.next-page", 10102);
        config.addDefault("custom-model-data.gui.terminal.search", 10103);
        config.addDefault("custom-model-data.gui.terminal.sort", 10104);
        config.addDefault("custom-model-data.gui.terminal.info", 10105);
        config.addDefault("custom-model-data.gui.terminal.stats", 10106);
        config.addDefault("custom-model-data.gui.terminal.refresh", 10107);
        config.addDefault("custom-model-data.gui.terminal.deposit-all", 10108);
        config.addDefault("custom-model-data.gui.stats.back", 10201);
        config.addDefault("custom-model-data.gui.network-select.item", 10301);
        config.addDefault("custom-model-data.gui.wireless-select.item", 10401);
        config.addDefault("update-check.enabled", true);
        config.addDefault("update-check.notify-admins", true);
        config.addDefault("update-check.interval-hours", NetworkStorageConstants.DEFAULT_UPDATE_CHECK_INTERVAL_HOURS);
        config.addDefault("update-check.notify-permission", "");
        config.addDefault("storage.backup-interval-hours", 24);
        config.addDefault("storage.write-debounce-ms", 1500);
        config.options().copyDefaults(true);
    }

    public NetworkMode getNetworkMode() {
        try {
            return NetworkMode.valueOf(config.getString("network-mode", "PLAYER").toUpperCase());
        } catch (IllegalArgumentException e) {
            return NetworkMode.PLAYER;
        }
    }

    @Override
    public boolean isGlobalNetworkMode() {
        return getNetworkMode() == NetworkMode.GLOBAL;
    }

    public int getMaxChestsPerNetwork() {
        return getClampedInt("max-chests-per-network", 100, 1, 10_000);
    }

    public int getMaxTerminalsPerNetwork() {
        return getClampedInt("max-terminals-per-network", 100, 1, 10_000);
    }

    public int getMaxSenderChestsPerNetwork() {
        return getClampedInt("max-sender-chests-per-network", 100, 1, 10_000);
    }

    public int getSenderChestTransferInterval() {
        return getClampedInt("sender-chest-transfer-interval-seconds", 5, 1, 86_400);
    }

    public int getWirelessTerminalDurability() {
        int configured = config.getInt("wireless-terminal-durability", 100);
        int normalized = normalizeWirelessTerminalDurability(configured);
        if (configured != normalized) {
            plugin.getLogger().warning("Config value 'wireless-terminal-durability' must be -1 or between 1 and 1,000,000; using " + normalized + ".");
        }
        return normalized;
    }

    public boolean isWirelessTerminalDurabilityUnlimited() {
        return getWirelessTerminalDurability() == UNLIMITED_WIRELESS_TERMINAL_DURABILITY;
    }

    static int normalizeWirelessTerminalDurability(int configured) {
        if (configured == UNLIMITED_WIRELESS_TERMINAL_DURABILITY) {
            return UNLIMITED_WIRELESS_TERMINAL_DURABILITY;
        }
        return Math.max(1, Math.min(1_000_000, configured));
    }

    public boolean isWirelessTerminalBreakOnZeroEnabled() {
        return config.getBoolean("wireless-terminal-break-on-zero", false);
    }

    public Material getWandMaterial() {
        return parseMaterial("wand-material", Material.BLAZE_ROD);
    }

    public Material getWirelessTerminalMaterial() {
        return parseMaterial("wireless-terminal-material", Material.RECOVERY_COMPASS);
    }

    public Material getTerminalBlockType() {
        return parseMaterial("terminal-block-type", Material.CHEST);
    }

    public boolean isNetworkContainerBlock(Material material) {
        return material == Material.CHEST
                || material == Material.TRAPPED_CHEST
                || Tag.COPPER_CHESTS.isTagged(material)
                || material == Material.BARREL
                || material == getTerminalBlockType();
    }

    public Integer getOptionalCustomModelData(String path) {
        if (!config.isSet(path) || !config.isInt(path)) {
            return null;
        }
        return config.getInt(path);
    }

    public Integer getWirelessTerminalCustomModelData() {
        return getOptionalCustomModelData("custom-model-data.wireless-terminal");
    }

    public Integer getStorageWandCustomModelData() {
        return getOptionalCustomModelData("custom-model-data.wand");
    }

    public boolean isPermissionsEnabled() {
        return config.getBoolean("enable-permissions");
    }

    public boolean hasPermission(CommandSender sender, String permission) {
        return !isPermissionsEnabled() || sender.hasPermission(permission);
    }

    @Override
    public boolean hasPrivilege(CommandSender sender, String permission) {
        return isPermissionsEnabled() && sender.hasPermission(permission);
    }

    @Override
    public boolean isTrustSystemEnabled() {
        return config.getBoolean("enable-trust-system");
    }

    public boolean isNetworkContainerProtectionEnabled() {
        return config.getBoolean("protect-network-containers");
    }

    public boolean isComparatorOutputEnabled() {
        return config.getBoolean("enable-comparator-output");
    }

    public boolean isScanCompletionLoggingEnabled() {
        return config.getBoolean("logging.scan-completions", false);
    }

    public int getAutoSaveInterval() {
        return getClampedInt("auto-save-interval-minutes", 5, 1, 10_080);
    }

    public String getLanguage() {
        return config.getString("language");
    }

    public SortType getDefaultSort() {
        String name = config.getString("default-sort", SortType.ALPHABETICAL.name());
        try {
            return SortType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sort '" + name + "' for default-sort, using ALPHABETICAL.");
            return SortType.ALPHABETICAL;
        }
    }

    public boolean isUpdateCheckEnabled() {
        return config.getBoolean("update-check.enabled", true);
    }

    public boolean shouldNotifyAdminsOnUpdate() {
        return config.getBoolean("update-check.notify-admins", true);
    }

    public int getUpdateCheckIntervalHours() {
        return getClampedInt(
                "update-check.interval-hours",
                NetworkStorageConstants.DEFAULT_UPDATE_CHECK_INTERVAL_HOURS,
                0,
                NetworkStorageConstants.MAX_UPDATE_CHECK_INTERVAL_HOURS);
    }

    public String getUpdateNotifyPermission() {
        return config.getString("update-check.notify-permission", "");
    }

    public int getStorageBackupIntervalHours() {
        return getClampedInt("storage.backup-interval-hours", 24, 0, 8_760);
    }

    public int getStorageWriteDebounceMs() {
        return getClampedInt("storage.write-debounce-ms", 1500, 250, 10_000);
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        config = plugin.getConfig();
        setDefaults();
        plugin.saveConfig();
    }

    private int getClampedInt(String path, int defaultValue, int min, int max) {
        int value = config.getInt(path, defaultValue);
        int clamped = Math.max(min, Math.min(max, value));
        if (value != clamped) {
            plugin.getLogger().warning("Config value '" + path + "' must be between " + min + " and " + max + "; using " + clamped + ".");
        }
        return clamped;
    }

    private Material parseMaterial(String path, Material fallback) {
        String name = config.getString(path, fallback.name());
        try {
            return Material.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid material '" + name + "' for " + path + ", using " + fallback.name() + ".");
            return fallback;
        }
    }
}
