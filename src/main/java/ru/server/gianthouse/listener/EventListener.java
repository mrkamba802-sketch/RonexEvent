package ru.server.gianthouse.listener;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import ru.server.gianthouse.GiantHousePlugin;
import ru.server.gianthouse.event.EventManager;

public final class EventListener implements Listener {
    private final GiantHousePlugin plugin;
    private final EventManager eventManager;

    public EventListener(GiantHousePlugin plugin, EventManager eventManager) {
        this.plugin = plugin; this.eventManager = eventManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.getConfig().getBoolean("protection.block-break", true)
                && eventManager.isInsideProtection(event.getBlock().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (plugin.getConfig().getBoolean("protection.block-place", true)
                && eventManager.isInsideProtection(event.getBlockPlaced().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (plugin.getConfig().getBoolean("protection.deny-chorus-fruit", true)
                && event.getItem() != null && event.getItem().getType() == Material.CHORUS_FRUIT
                && eventManager.isInsideProtection(event.getPlayer().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onGiftClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) return;
        Block clicked = event.getClickedBlock();
        if (clicked == null || !eventManager.isGiftBlock(clicked)) return;
        event.setCancelled(true);
        eventManager.handleGiftPickup(event.getPlayer(), clicked);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (eventManager.isEventBoss(event.getEntity())
                && eventManager.isInsideProtection(event.getBlock().getLocation())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onWorldGuardRegionCommand(PlayerCommandPreprocessEvent event) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return;
        String raw = event.getMessage();
        if (raw == null || !raw.startsWith("/")) return;
        String[] parts = raw.substring(1).trim().split("\\s+");
        if (parts.length < 2) return;
        String root = parts[0].toLowerCase();
        int namespace = root.lastIndexOf(':');
        if (namespace >= 0) root = root.substring(namespace + 1);
        if (!root.equals("rg") && !root.equals("region")) return;
        String sub = parts[1].toLowerCase();
        if (!(sub.equals("define") || sub.equals("def") || sub.equals("d") || sub.equals("create")
                || sub.equals("cre") || sub.equals("c") || sub.equals("redefine") || sub.equals("redef"))) return;
        if (eventManager.isRegionSelectionInProtection(event.getPlayer())) {
            event.setCancelled(true);
            String message = plugin.getConfig().getString("messages.region-claim-denied", "&cВ радиусе Дома Великана нельзя создавать или изменять регионы WorldGuard.");
            event.getPlayer().sendMessage(color(plugin.getConfig().getString("messages.prefix", "") + message));
        }
    }

    @EventHandler public void onPlayerQuit(PlayerQuitEvent event) { eventManager.removePlayerNametag(event.getPlayer().getUniqueId()); }
    @EventHandler(priority = EventPriority.HIGHEST) public void onBossDeath(EntityDeathEvent event) { eventManager.handleEntityDeath(event); }
    private String color(String value) { return value == null ? "" : value.replace('&', '§'); }
}
