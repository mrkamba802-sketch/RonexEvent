package ru.server.gianthouse.data;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.server.gianthouse.GiantHousePlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.logging.Level;

public final class DataStore {
    private final GiantHousePlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public DataStore(GiantHousePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");
        load();
    }

    private void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Не удалось создать папку плагина.");
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public synchronized long getBalance(OfflinePlayer player) {
        return getBalance(player.getUniqueId());
    }

    public synchronized long getBalance(UUID uuid) {
        return Math.max(0L, data.getLong("balances." + uuid, 0L));
    }

    public synchronized long addBalance(UUID uuid, long amount) {
        if (amount <= 0L) return getBalance(uuid);
        long current = getBalance(uuid);
        long updated = current > Long.MAX_VALUE - amount ? Long.MAX_VALUE : current + amount;
        data.set("balances." + uuid, updated);
        saveIfConfigured();
        return updated;
    }

    public synchronized long takeBalance(UUID uuid, long amount) {
        if (amount <= 0L) return getBalance(uuid);
        long current = getBalance(uuid);
        long updated = Math.max(0L, current - amount);
        data.set("balances." + uuid, updated);
        save();
        return updated;
    }

    public synchronized long setBalance(UUID uuid, long amount) {
        long updated = Math.max(0L, amount);
        data.set("balances." + uuid, updated);
        save();
        return updated;
    }

    public synchronized long getNextStartAt() {
        return data.getLong("schedule.next-start-at", 0L);
    }

    public synchronized void setNextStartAt(long timestamp) {
        data.set("schedule.next-start-at", timestamp);
        save();
    }

    private void saveIfConfigured() {
        if (plugin.getConfig().getBoolean("gifts.save-balance-after-each-pickup", true)) save();
    }

    public synchronized void save() {
        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().log(Level.SEVERE, "Не удалось сохранить data.yml", exception);
        }
    }
}
