package com.dermoha.networkstorage.listeners;

import com.dermoha.networkstorage.NetworkStoragePlugin;
import com.dermoha.networkstorage.managers.LanguageManager;
import com.dermoha.networkstorage.storage.Network;
import com.dermoha.networkstorage.util.BlockUtils;
import com.dermoha.networkstorage.util.ItemUtils;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class WandListener implements Listener {

    private final NetworkStoragePlugin plugin;
    private final LanguageManager lang;

    public WandListener(NetworkStoragePlugin plugin) {
        this.plugin = plugin;
        this.lang = plugin.getLanguageManager();
    }

    // Not ignoreCancelled: Bukkit builds air clicks with no clicked block, so
    // PlayerInteractEvent#isCancelled() is already true for them and an
    // ignoreCancelled handler would never see RIGHT_CLICK_AIR (mode cycling).
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        if (!isStorageWand(item, plugin)) {
            return;
        }

        if (isIgnoredCancelledInteract(event.getAction(), event.isCancelled())) {
            return;
        }

        if (!plugin.getConfigManager().hasPermission(player, "networkstorage.wand")) {
            player.sendMessage(lang.getMessage("no_permission_wand"));
            event.setCancelled(true);
            return;
        }

        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR) {
            event.setCancelled(true);
            cycleWandMode(player, event.getHand(), item);
            return;
        }

        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) {
            return;
        }

        event.setCancelled(true);

        if (!plugin.getConfigManager().isNetworkContainerBlock(clickedBlock.getType())) {
            player.sendMessage(lang.getMessage("wand.only_chest"));
            return;
        }

        WandMode mode = getWandMode(item, lang);
        setWandInHand(player, event.getHand(), item);
        showWandMode(player, mode);

        // Right-clicking a container has always removed its role. Keep that
        // behavior stable; left-clicking applies the currently selected mode.
        if (action == Action.RIGHT_CLICK_BLOCK || mode == WandMode.REMOVE) {
            handleRemove(player, clickedBlock);
            return;
        }

        switch (mode) {
            case ADD_CHEST -> handleAddChest(player, clickedBlock);
            case ADD_SENDER -> handleAddSender(player, clickedBlock);
            case ADD_TERMINAL -> handleAddTerminal(player, clickedBlock);
            case REMOVE -> throw new IllegalStateException("Remove mode must be handled before the add-mode switch");
        }
    }

    /**
     * Block clicks cancelled by protection plugins must be ignored, but air
     * clicks are always reported as cancelled by Bukkit and must still be handled.
     */
    static boolean isIgnoredCancelledInteract(Action action, boolean cancelled) {
        return cancelled && action != Action.RIGHT_CLICK_AIR && action != Action.LEFT_CLICK_AIR;
    }

    private void cycleWandMode(Player player, EquipmentSlot hand, ItemStack item) {
        WandMode next = getWandMode(item, lang).next();
        applyWandMode(plugin, item, next, lang);
        setWandInHand(player, hand, item);
        showWandMode(player, next);
    }

    private void showWandMode(Player player, WandMode mode) {
        player.sendActionBar(String.format(lang.getMessage("wand.mode.current"), lang.getMessage(mode.languageKey())));
    }

    private void handleAddChest(Player player, Block chestBlock) {
        Network network = getOrCreateNetwork(player);
        if (network == null) {
            return;
        }
        Location normalizedLoc = plugin.getNetworkManager().getNormalizedLocation(chestBlock.getLocation());

        if (network.isChestInNetwork(normalizedLoc)) {
            player.sendMessage(lang.getMessage("wand.chest.already_in_network"));
            return;
        }

        if (!canAddNetworkRole(player, network, normalizedLoc)) {
            return;
        }

        if (isOtherHalfInNetwork(chestBlock, network)) {
            player.sendMessage(lang.getMessage("wand.double_chest.other_half_in_network"));
            player.sendMessage(lang.getMessage("wand.double_chest.unit_hint"));
            return;
        }

        if (network.getChestLocations().size() >= plugin.getConfigManager().getMaxChestsPerNetwork()) {
            player.sendMessage(String.format(lang.getMessage("wand.chest.limit_reached"), plugin.getConfigManager().getMaxChestsPerNetwork()));
            return;
        }

        plugin.getNetworkManager().addChestToNetwork(network, normalizedLoc);
        plugin.getNetworkManager().queueNetworkSave();

        String chestType = getChestType(chestBlock);
        player.sendMessage(String.format(lang.getMessage("wand.chest.added"), chestType, network.getChestLocations().size()));
    }

    private void handleAddSender(Player player, Block chestBlock) {
        Network network = getOrCreateNetwork(player);
        if (network == null) {
            return;
        }
        Location normalizedLoc = plugin.getNetworkManager().getNormalizedLocation(chestBlock.getLocation());

        if (network.isSenderChestInNetwork(normalizedLoc)) {
            player.sendMessage(lang.getMessage("wand.sender_chest.already"));
            return;
        }

        if (!canAddNetworkRole(player, network, normalizedLoc)) {
            return;
        }

        if (isOtherHalfInNetwork(chestBlock, network)) {
            player.sendMessage(lang.getMessage("wand.sender_chest.other_half"));
            player.sendMessage(lang.getMessage("wand.sender_chest.unit_hint"));
            return;
        }

        if (network.getSenderChestLocations().size() >= plugin.getConfigManager().getMaxSenderChestsPerNetwork()) {
            player.sendMessage(String.format(lang.getMessage("wand.sender_chest.limit_reached"), plugin.getConfigManager().getMaxSenderChestsPerNetwork()));
            return;
        }

        plugin.getNetworkManager().addSenderChestToNetwork(network, normalizedLoc);
        plugin.getNetworkManager().queueNetworkSave();

        String chestType = getChestType(chestBlock);
        player.sendMessage(String.format(lang.getMessage("wand.sender_chest.added"), chestType, network.getSenderChestLocations().size()));
    }

    private void handleAddTerminal(Player player, Block chestBlock) {
        Network network = getOrCreateNetwork(player);
        if (network == null) {
            return;
        }
        Location normalizedLoc = plugin.getNetworkManager().getNormalizedLocation(chestBlock.getLocation());

        if (network.isTerminalInNetwork(normalizedLoc)) {
            player.sendMessage(lang.getMessage("wand.terminal.already"));
            return;
        }

        if (!canAddNetworkRole(player, network, normalizedLoc)) {
            return;
        }

        if (isOtherHalfInNetwork(chestBlock, network)) {
            player.sendMessage(lang.getMessage("wand.terminal.other_half"));
            player.sendMessage(lang.getMessage("wand.terminal.unit_hint"));
            return;
        }

        if (network.getTerminalLocations().size() >= plugin.getConfigManager().getMaxTerminalsPerNetwork()) {
            player.sendMessage(String.format(lang.getMessage("wand.terminal.limit_reached"), plugin.getConfigManager().getMaxTerminalsPerNetwork()));
            return;
        }

        plugin.getNetworkManager().addTerminalToNetwork(network, normalizedLoc);
        plugin.getNetworkManager().queueNetworkSave();

        String chestType = getChestType(chestBlock);
        player.sendMessage(String.format(lang.getMessage("wand.terminal.added"), chestType, network.getTerminalLocations().size()));
    }

    private void handleRemove(Player player, Block chestBlock) {
        Network network = getOrCreateNetwork(player);
        if (network == null) {
            return;
        }
        Location normalizedLoc = plugin.getNetworkManager().getNormalizedLocation(chestBlock.getLocation());

        boolean wasChest = network.isChestInNetwork(normalizedLoc);
        boolean wasTerminal = network.isTerminalInNetwork(normalizedLoc);
        boolean wasSenderChest = network.isSenderChestInNetwork(normalizedLoc);

        if (!wasChest && !wasTerminal && !wasSenderChest) {
            player.sendMessage(lang.getMessage("wand.chest.not_in_network"));
            return;
        }

        plugin.getNetworkManager().removeTrackedLocation(network, normalizedLoc);
        plugin.getNetworkManager().queueNetworkSave();

        String chestType = getChestType(chestBlock);
        if (wasChest) {
            player.sendMessage(String.format(lang.getMessage("wand.chest.removed"), chestType, network.getChestLocations().size()));
        } else if (wasTerminal) {
            player.sendMessage(String.format(lang.getMessage("wand.terminal.removed"), chestType, network.getTerminalLocations().size()));
        } else {
            player.sendMessage(String.format(lang.getMessage("wand.sender_chest.removed"), chestType, network.getSenderChestLocations().size()));
        }
    }

    private Network getOrCreateNetwork(Player player) {
        Network network = plugin.getNetworkManager().getOrCreatePlayerNetwork(player);
        if (network == null) {
            player.sendMessage(lang.getMessage("network.error.create"));
        }
        return network;
    }

    private boolean canAddNetworkRole(Player player, Network network, Location normalizedLoc) {
        Network existingNetwork = plugin.getNetworkManager().getNetworkByLocation(normalizedLoc);
        if (existingNetwork != null && existingNetwork != network) {
            player.sendMessage(lang.getMessage("wand.chest.in_other_network"));
            return false;
        }

        if (isAnyRoleInNetwork(network, normalizedLoc)) {
            player.sendMessage(lang.getMessage("wand.chest.already_assigned"));
            return false;
        }

        return true;
    }

    private boolean isAnyRoleInNetwork(Network network, Location location) {
        return network.isChestInNetwork(location)
                || network.isTerminalInNetwork(location)
                || network.isSenderChestInNetwork(location);
    }

    private boolean isOtherHalfInNetwork(Block chestBlock, Network network) {
        Location canonical = plugin.getNetworkManager().getNormalizedLocation(chestBlock.getLocation());
        return network.isChestInNetwork(canonical)
                || network.isTerminalInNetwork(canonical)
                || network.isSenderChestInNetwork(canonical);
    }

    private String getChestType(Block chestBlock) {
        if (BlockUtils.getOtherDoubleChestHalf(chestBlock, plugin.getConfigManager()::isNetworkContainerBlock) != null) {
            return "double chest";
        }
        String typeName = chestBlock.getType().name().toLowerCase().replace("_", " ");
        return typeName;
    }

    private void setWandInHand(Player player, EquipmentSlot hand, ItemStack item) {
        if (hand == EquipmentSlot.OFF_HAND) {
            player.getInventory().setItemInOffHand(item);
        } else {
            player.getInventory().setItemInMainHand(item);
        }
    }

    private WandMode getWandMode(ItemStack item, LanguageManager lang) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return WandMode.ADD_CHEST;
        }

        String stored = meta.getPersistentDataContainer().get(getWandModeKey(plugin), PersistentDataType.STRING);
        WandMode mode = WandMode.fromStored(stored);
        if (!mode.name().equals(stored) || !buildLore(mode, lang).equals(meta.getLore())) {
            applyWandMode(plugin, item, mode, lang);
        }
        return mode;
    }

    private static void applyWandMode(NetworkStoragePlugin plugin,
                                      ItemStack item,
                                      WandMode mode,
                                      LanguageManager lang) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }

        meta.getPersistentDataContainer().set(getWandModeKey(plugin), PersistentDataType.STRING, mode.name());
        meta.setLore(buildLore(mode, lang));
        item.setItemMeta(meta);
    }

    private static List<String> buildLore(WandMode mode, LanguageManager lang) {
        String modes = Arrays.stream(WandMode.values())
                .map(value -> lang.getMessage(value.languageKey()))
                .collect(Collectors.joining("§7, "));
        List<String> lore = new ArrayList<>();
        lore.add(String.format(lang.getMessage("wand.lore1"), lang.getMessage(mode.languageKey())));
        lore.add(lang.getMessage("wand.lore2"));
        lore.add(String.format(lang.getMessage("wand.lore3"), modes));
        lore.add(lang.getMessage("wand.lore4"));
        return lore;
    }

    public static ItemStack createStorageWand(NetworkStoragePlugin plugin) {
        LanguageManager lang = plugin.getLanguageManager();
        ItemStack wand = new ItemStack(plugin.getConfigManager().getWandMaterial());
        ItemMeta meta = wand.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(lang.getMessage("wand.name"));
            meta.setLore(buildLore(WandMode.ADD_CHEST, lang));
            ItemUtils.applyCustomModelData(meta, plugin.getConfigManager().getStorageWandCustomModelData());
            meta.getPersistentDataContainer().set(getStorageWandKey(plugin), PersistentDataType.BYTE, (byte) 1);
            meta.getPersistentDataContainer().set(getWandModeKey(plugin), PersistentDataType.STRING, WandMode.ADD_CHEST.name());
            wand.setItemMeta(meta);
        }

        return wand;
    }

    public static boolean isStorageWand(ItemStack item, NetworkStoragePlugin plugin) {
        if (item == null || item.getType() != plugin.getConfigManager().getWandMaterial()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(getStorageWandKey(plugin), PersistentDataType.BYTE);
    }

    private static NamespacedKey getStorageWandKey(NetworkStoragePlugin plugin) {
        return new NamespacedKey(plugin, "storage_wand");
    }

    private static NamespacedKey getWandModeKey(NetworkStoragePlugin plugin) {
        return new NamespacedKey(plugin, "storage_wand_mode");
    }
}
