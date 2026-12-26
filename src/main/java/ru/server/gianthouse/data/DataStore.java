package ru.server.gianthouse.data;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.server.gianthouse.GiantHousePlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class DataStore {
    private final GiantHousePlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public DataStore(GiantHousePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "balances.yml");
        load();
    }

    public synchronized void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Не удалось создать папку данных.");
        }
        data = YamlConfiguration.loadConfiguration(file);
    }

    public synchronized long getBalance(UUID uuid) {
        return Math.max(0L, data.getLong("balances." + uuid, 0L));
    }

    public synchronized long getBalance(OfflinePlayer player) {
        return getBalance(player.getUniqueId());
    }

    public synchronized void setBalance(UUID uuid, long amount) {
        data.set("balances." + uuid, Math.max(0L, amount));
        save();
    }

    public synchronized boolean deposit(UUID uuid, long amount) {
        if (amount <= 0L) return false;
        long current = getBalance(uuid);
        if (Long.MAX_VALUE - current < amount) return false;
        data.set("balances." + uuid, current + amount);
        save();
        return true;
    }

    public synchronized boolean withdraw(UUID uuid, long amount) {
        if (amount <= 0L) return false;
        long current = getBalance(uuid);
        if (current < amount) return false;
        data.set("balances." + uuid, current - amount);
        save();
        return true;
    }

    public synchronized void save() {
        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe("Не удалось сохранить balances.yml: " + exception.getMessage());
        }
    }
}
