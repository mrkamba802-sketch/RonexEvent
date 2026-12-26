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
