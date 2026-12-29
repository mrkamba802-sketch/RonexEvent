package ru.server.gianthouse;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.server.gianthouse.command.GiantHouseCommand;
import ru.server.gianthouse.data.DataStore;
import ru.server.gianthouse.event.EventManager;
import ru.server.gianthouse.listener.EventListener;

public final class GiantHousePlugin extends JavaPlugin {
    private DataStore dataStore;
    private EventManager eventManager;
    private Object expansion;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        updateConfigDefaults();
        this.dataStore = new DataStore(this);
        this.eventManager = new EventManager(this, dataStore);
        getServer().getPluginManager().registerEvents(new EventListener(this, eventManager), this);

        GiantHouseCommand command = new GiantHouseCommand(this, eventManager, dataStore);
        if (getCommand("ronexevent") != null) getCommand("ronexevent").setExecutor(command);

        eventManager.initialize();
        registerPlaceholderExpansion();
        getLogger().info("RonexEvent включён. Paper/Purpur, автоматическая генерация дома активна.");
    }

    @Override
    public void onDisable() {
        if (eventManager != null) eventManager.shutdown();
        if (dataStore != null) dataStore.save();
        if (expansion != null) {
            try { expansion.getClass().getMethod("unregister").invoke(expansion); } catch (Throwable ignored) { }
        }
    }

    /**
     * Adds defaults introduced by newer plugin versions without replacing values
     * already present in the server's config.yml. Also migrates the former
     * boss.boss-bar boolean to the new top-level boss-bar.enabled option.
     */
    public void updateConfigDefaults() {
        boolean hasNewBossBarSetting = getConfig().contains("boss-bar.enabled", true);
        boolean hasLegacyBossBarSetting = getConfig().contains("boss.boss-bar", true);
        boolean legacyBossBarEnabled = getConfig().getBoolean("boss.boss-bar", true);
        getConfig().options().copyDefaults(true);
        if (!hasNewBossBarSetting && hasLegacyBossBarSetting) {
            getConfig().set("boss-bar.enabled", legacyBossBarEnabled);
        }
        saveConfig();
    }

    private void registerPlaceholderExpansion() {
        if (!Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            getLogger().info("PlaceholderAPI не найден — плейсхолдеры будут недоступны до его установки.");
            return;
        }
        try {
            Class<?> expansionClass = Class.forName("ru.server.gianthouse.hook.GiantHouseExpansion");
            expansion = expansionClass.getConstructor(GiantHousePlugin.class, EventManager.class, DataStore.class)
                    .newInstance(this, eventManager, dataStore);
            expansionClass.getMethod("register").invoke(expansion);
            getLogger().info("PlaceholderAPI expansion зарегистрирован: %ronexevent_...%");
        } catch (Throwable throwable) {
            getLogger().warning("Не удалось зарегистрировать PlaceholderAPI expansion: " + throwable.getMessage());
        }
    }

    public EventManager getEventManager() { return eventManager; }
    public DataStore getDataStore() { return dataStore; }
}
