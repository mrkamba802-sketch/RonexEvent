package ru.server.gianthouse.command;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.server.gianthouse.GiantHousePlugin;
import ru.server.gianthouse.data.DataStore;
import ru.server.gianthouse.event.EventManager;

public final class GiantHouseCommand implements CommandExecutor {
    private final GiantHousePlugin plugin;
    private final EventManager eventManager;
    private final DataStore dataStore;

    public GiantHouseCommand(GiantHousePlugin plugin, EventManager eventManager, DataStore dataStore) {
        this.plugin = plugin;
        this.eventManager = eventManager;
        this.dataStore = dataStore;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) { send(sender, "command-usage"); return true; }
        String sub = args[0].toLowerCase();
        if (sub.equals("balance")) { balance(sender, args); return true; }
        if (!sender.hasPermission("ronexevent.admin")) { send(sender, "no-permission"); return true; }

        if (sub.equals("start")) {
            if (eventManager.startEvent(true)) sender.sendMessage(prefix() + color("&aДом начинает генерироваться. Через несколько секунд ивент будет открыт."));
            else if (eventManager.getState() != EventManager.State.IDLE) send(sender, "already-running");
            return true;
        }
        if (sub.equals("stop")) {
            if (eventManager.getState() == EventManager.State.IDLE) send(sender, "event-not-running");
            else { eventManager.endEvent(true); send(sender, "event-stopped-by-admin"); }
            return true;
        }
        if (sub.equals("reload")) { plugin.reloadConfig(); plugin.updateConfigDefaults(); eventManager.reloadSettings(); send(sender, "reload"); return true; }
        if (sub.equals("info")) {
            if (eventManager.isActive()) {
                String message = plugin.getConfig().getString("messages.event-running", "Ивент активен.")
                        .replace("{time}", formatTime(eventManager.getTimeLeftSeconds()))
                        .replace("{spawned}", String.valueOf(eventManager.getTotalSpawned()));
                sender.sendMessage(prefix() + color(message));
                sendEventLocation(sender);
            } else if (eventManager.isBuilding()) {
                sender.sendMessage(prefix() + color("&eДом Великана сейчас строится."));
                sendEventLocation(sender);
            }
            else sender.sendMessage(prefix() + color("&7Ивент не активен. Следующий запуск: &e" + formatTimestamp(eventManager.getNextStartAt())));
            return true;
        }
        if (sub.equals("give") || sub.equals("take") || sub.equals("set")) { updateBalance(sender, args, sub); return true; }
        send(sender, "command-usage");
        return true;
    }

    private void sendEventLocation(CommandSender sender) {
        if (!plugin.getConfig().getBoolean("messages.show-event-coordinates-on-info", true)) return;
        String location = eventManager.getEventLocationMessage();
        if (location != null && !location.trim().isEmpty()) sender.sendMessage(location);
    }

    private void balance(CommandSender sender, String[] args) {
        if (args.length > 1) {
            if (!sender.hasPermission("ronexevent.admin")) { send(sender, "no-permission"); return; }
            OfflinePlayer target = findPlayer(args[1]);
            if (target == null) { send(sender, "player-not-found"); return; }
            String msg = plugin.getConfig().getString("messages.balance-other", "Баланс {player}: {balance}")
                    .replace("{player}", safeName(target)).replace("{balance}", String.valueOf(dataStore.getBalance(target)));
            sender.sendMessage(prefix() + color(msg));
            return;
        }
        if (!(sender instanceof Player)) { send(sender, "player-only"); return; }
        Player player = (Player) sender;
        if (!player.hasPermission("ronexevent.balance")) { send(sender, "no-permission"); return; }
        String msg = plugin.getConfig().getString("messages.balance", "Баланс: {balance}")
                .replace("{balance}", String.valueOf(dataStore.getBalance(player)));
        sender.sendMessage(prefix() + color(msg));
    }

    private void updateBalance(CommandSender sender, String[] args, String operation) {
        if (args.length < 3) { send(sender, "command-usage"); return; }
        OfflinePlayer target = findPlayer(args[1]);
        if (target == null) { send(sender, "player-not-found"); return; }
        long amount;
        try { amount = Long.parseLong(args[2]); if (amount < 0L) throw new NumberFormatException(); }
        catch (NumberFormatException exception) { send(sender, "amount-invalid"); return; }
        long balance;
        if (operation.equals("give")) balance = dataStore.addBalance(target.getUniqueId(), amount);
        else if (operation.equals("take")) {
            long current = dataStore.getBalance(target);
            if (current < amount) {
                String message = plugin.getConfig().getString("messages.not-enough-balance", "Недостаточно подарков.")
                        .replace("{required}", String.valueOf(amount)).replace("{balance}", String.valueOf(current));
                sender.sendMessage(prefix() + color(message)); return;
            }
            balance = dataStore.takeBalance(target.getUniqueId(), amount);
        } else balance = dataStore.setBalance(target.getUniqueId(), amount);
        String msg = plugin.getConfig().getString("messages.balance-updated", "Баланс {player}: {balance}")
                .replace("{player}", safeName(target)).replace("{balance}", String.valueOf(balance));
        sender.sendMessage(prefix() + color(msg));
    }

    private OfflinePlayer findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) return online;
        OfflinePlayer offline = Bukkit.getOfflinePlayer(name);
        return offline.hasPlayedBefore() || offline.isOnline() ? offline : null;
    }
    private String safeName(OfflinePlayer player) { return player.getName() == null ? player.getUniqueId().toString() : player.getName(); }
    private void send(CommandSender sender, String key) { sender.sendMessage(prefix() + color(plugin.getConfig().getString("messages." + key, ""))); }
    private String prefix() { return color(plugin.getConfig().getString("messages.prefix", "")); }
    private String color(String value) { return value == null ? "" : value.replace('&', '§'); }
    private String formatTime(long seconds) { return String.format("%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60); }
    private String formatTimestamp(long millis) {
        if (millis <= 0L) return "не назначен";
        return new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new java.util.Date(millis));
    }
}
