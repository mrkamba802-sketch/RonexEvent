package ru.server.gianthouse.hook;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import ru.server.gianthouse.GiantHousePlugin;
import ru.server.gianthouse.data.DataStore;
import ru.server.gianthouse.event.EventManager;

public final class GiantHouseExpansion extends PlaceholderExpansion {
    private final GiantHousePlugin plugin;
    private final EventManager eventManager;
    private final DataStore dataStore;

    public GiantHouseExpansion(GiantHousePlugin plugin, EventManager eventManager, DataStore dataStore) {
        this.plugin = plugin; this.eventManager = eventManager; this.dataStore = dataStore;
    }
    @Override public String getIdentifier() { return "ronexevent"; }
    @Override public String getAuthor() { return "Its_Ronex"; }
    @Override public String getVersion() { return plugin.getDescription().getVersion(); }
    @Override public boolean persist() { return true; }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params == null) return "";
        String key = params.toLowerCase();
        if (key.equals("active")) return eventManager.isActive() ? "true" : "false";
        if (key.equals("building")) return eventManager.isBuilding() ? "true" : "false";
        if (key.equals("leader")) return eventManager.isActive() ? eventManager.getLeaderName() : inactiveValue();
        if (key.equals("time_left")) return eventManager.isActive() ? String.valueOf(eventManager.getTimeLeftSeconds()) : inactiveValue();
        if (key.equals("spawned")) return eventManager.isActive() ? String.valueOf(eventManager.getTotalSpawned()) : inactiveValue();
        if (key.equals("active_gifts")) return eventManager.isActive() ? String.valueOf(eventManager.getActiveGiftCount()) : inactiveValue();
        if (key.equals("next_start")) return String.valueOf(Math.max(0L, (eventManager.getNextStartAt() - System.currentTimeMillis()) / 1000L));
        if (player == null) return "";
        if (key.equals("balance")) return String.valueOf(dataStore.getBalance(player));
        if (key.equals("gifts")) return eventManager.isActive() ? String.valueOf(eventManager.getScore(player.getUniqueId())) : inactiveValue();
        return null;
    }
    private String inactiveValue() { return plugin.getConfig().getString("placeholders.inactive-value", ""); }
}
