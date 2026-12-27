package ru.server.gianthouse.hook;

import org.bukkit.World;
import org.bukkit.entity.Player;
import ru.server.gianthouse.GiantHousePlugin;
import java.lang.reflect.Method;
import java.util.UUID;
import java.util.logging.Level;

/** Optional WorldGuard integration loaded reflectively. */
public final class WorldGuardBridge {
    private final GiantHousePlugin plugin;
    public WorldGuardBridge(GiantHousePlugin plugin) { this.plugin = plugin; }

    public String createEventRegion(World world, int centerX, int centerZ, double radius) {
        if (!plugin.getConfig().getBoolean("protection.enabled", true)
                || !plugin.getConfig().getBoolean("protection.worldguard-region.enabled", true)
                || !plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return null;
        String id = "ronex_event_" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        try {
            Object manager = getRegionManager(world);
            if (manager == null) return null;
            Class<?> vector = Class.forName("com.sk89q.worldedit.math.BlockVector3");
            Method at = vector.getMethod("at", int.class, int.class, int.class);
            int r = (int) Math.ceil(radius);
            Object min = at.invoke(null, centerX - r, getMinHeight(world), centerZ - r);
            Object max = at.invoke(null, centerX + r, world.getMaxHeight() - 1, centerZ + r);
            Class<?> regionType = Class.forName("com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion");
            Object region = regionType.getConstructor(String.class, vector, vector).newInstance(id, min, max);
            regionType.getMethod("setPriority", int.class).invoke(region,
                    plugin.getConfig().getInt("protection.worldguard-region.priority", Integer.MAX_VALUE));
            boolean breakBlocks = plugin.getConfig().getBoolean("protection.block-break", true);
            boolean placeBlocks = plugin.getConfig().getBoolean("protection.block-place", true);
            if (breakBlocks && placeBlocks) setFlag(region, "BUILD", "DENY");
            else {
                if (breakBlocks) setFlag(region, "BLOCK_BREAK", "DENY");
                if (placeBlocks) setFlag(region, "BLOCK_PLACE", "DENY");
            }
            setFlag(region, "INTERACT", "ALLOW");
            setFlag(region, "CHEST_ACCESS", "ALLOW");
            if (plugin.getConfig().getBoolean("protection.worldguard-region.pvp", true)) setFlag(region, "PVP", "ALLOW");
            setFlag(region, "RAVAGER_GRIEF", "DENY");
            Class<?> protectedRegion = Class.forName("com.sk89q.worldguard.protection.regions.ProtectedRegion");
            manager.getClass().getMethod("addRegion", protectedRegion).invoke(manager, region);
            return id;
        } catch (Throwable ex) {
            plugin.getLogger().log(Level.WARNING, "Не удалось создать регион WorldGuard; встроенная защита активна.", ex);
            return null;
        }
    }

    public void removeEventRegion(World world, String id) {
        if (world == null || id == null || !plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return;
        try {
            Object manager = getRegionManager(world);
            if (manager != null) manager.getClass().getMethod("removeRegion", String.class).invoke(manager, id);
        } catch (Throwable ex) {
            plugin.getLogger().log(Level.WARNING, "Не удалось удалить временный регион WorldGuard: " + id, ex);
        }
    }

    public boolean isInsideExistingRegion(World world, int x, int y, int z) {
        if (!plugin.getConfig().getBoolean("auto-placement.avoid-worldguard-regions", true)
                || !plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return false;
        try {
            Object manager = getRegionManager(world);
            if (manager == null) return false;
            Class<?> vector = Class.forName("com.sk89q.worldedit.math.BlockVector3");
            Object point = vector.getMethod("at", int.class, int.class, int.class).invoke(null, x, y, z);
            Method applicable = null;
            for (Method method : manager.getClass().getMethods()) {
                if (method.getName().equals("getApplicableRegions") && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isAssignableFrom(vector)) { applicable = method; break; }
            }
            if (applicable == null) return false;
            Object regions = applicable.invoke(manager, point).getClass().getMethod("getRegions").invoke(applicable.invoke(manager, point));
            if (regions instanceof Iterable) {
                for (Object region : (Iterable<?>) regions) {
                    Object regionId = region.getClass().getMethod("getId").invoke(region);
                    if (regionId != null && !"__global__".equalsIgnoreCase(String.valueOf(regionId))) return true;
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /**
     * Tests a house footprint using one RegionManager lookup instead of
     * resolving WorldGuard's platform/container for every sample coordinate.
     */
    public boolean intersectsExistingRegion(World world, int centerX, int y, int centerZ,
                                             int halfWidth, int halfDepth) {
        if (!plugin.getConfig().getBoolean("auto-placement.avoid-worldguard-regions", true)
                || !plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return false;
        try {
            Object manager = getRegionManager(world);
            if (manager == null) return false;
            Class<?> vector = Class.forName("com.sk89q.worldedit.math.BlockVector3");
            Method at = vector.getMethod("at", int.class, int.class, int.class);
            Method applicable = null;
            for (Method method : manager.getClass().getMethods()) {
                if (method.getName().equals("getApplicableRegions") && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isAssignableFrom(vector)) {
                    applicable = method;
                    break;
                }
            }
            if (applicable == null) return false;
            int[] xs = {centerX, centerX - halfWidth, centerX + halfWidth};
            int[] zs = {centerZ, centerZ - halfDepth, centerZ + halfDepth};
            for (int x : xs) {
                for (int z : zs) {
                    Object point = at.invoke(null, x, y, z);
                    Object set = applicable.invoke(manager, point);
                    Object regions = set.getClass().getMethod("getRegions").invoke(set);
                    if (regions instanceof Iterable) {
                        for (Object region : (Iterable<?>) regions) {
                            Object regionId = region.getClass().getMethod("getId").invoke(region);
                            if (regionId != null && !"__global__".equalsIgnoreCase(String.valueOf(regionId))) return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
        return false;
    }

    public boolean selectionIntersectsEvent(Player player, World eventWorld, int cx, int cz, double radius) {
        if (player == null || eventWorld == null || !player.getWorld().equals(eventWorld)
                || !plugin.getServer().getPluginManager().isPluginEnabled("WorldGuard")) return false;
        try {
            Class<?> we = Class.forName("com.sk89q.worldedit.WorldEdit");
            Object instance = we.getMethod("getInstance").invoke(null);
            Object sessions = we.getMethod("getSessionManager").invoke(instance);
            Class<?> adapter = Class.forName("com.sk89q.worldguard.bukkit.BukkitAdapter");
            Object localPlayer = adapter.getMethod("adapt", Player.class).invoke(null, player);
            Method getSession = null;
            for (Method method : sessions.getClass().getMethods()) {
                if (method.getName().equals("get") && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isInstance(localPlayer)) { getSession = method; break; }
            }
            if (getSession == null) return playerInside(player, cx, cz, radius);
            Object session = getSession.invoke(sessions, localPlayer);
            Object adaptedWorld = adapter.getMethod("adapt", World.class).invoke(null, eventWorld);
            Class<?> weWorld = Class.forName("com.sk89q.worldedit.world.World");
            Object selection = session.getClass().getMethod("getSelection", weWorld).invoke(session, adaptedWorld);
            if (selection == null) return playerInside(player, cx, cz, radius);
            Object min = selection.getClass().getMethod("getMinimumPoint").invoke(selection);
            Object max = selection.getClass().getMethod("getMaximumPoint").invoke(selection);
            int minX = ((Number) min.getClass().getMethod("getBlockX").invoke(min)).intValue();
            int minZ = ((Number) min.getClass().getMethod("getBlockZ").invoke(min)).intValue();
            int maxX = ((Number) max.getClass().getMethod("getBlockX").invoke(max)).intValue();
            int maxZ = ((Number) max.getClass().getMethod("getBlockZ").invoke(max)).intValue();
            double closestX = Math.max(minX, Math.min(cx, maxX));
            double closestZ = Math.max(minZ, Math.min(cz, maxZ));
            double dx = closestX - cx, dz = closestZ - cz;
            return dx * dx + dz * dz <= radius * radius;
        } catch (Throwable ex) {
            return playerInside(player, cx, cz, radius);
        }
    }

    private boolean playerInside(Player player, int cx, int cz, double radius) {
        double dx = player.getLocation().getX() - cx;
        double dz = player.getLocation().getZ() - cz;
        return dx * dx + dz * dz <= radius * radius;
    }

    private Object getRegionManager(World world) throws Exception {
        Class<?> wg = Class.forName("com.sk89q.worldguard.WorldGuard");
        Object instance = wg.getMethod("getInstance").invoke(null);
        Object platform = wg.getMethod("getPlatform").invoke(instance);
        Object container = platform.getClass().getMethod("getRegionContainer").invoke(platform);
        Class<?> weWorld = Class.forName("com.sk89q.worldedit.world.World");
        Class<?> adapter = Class.forName("com.sk89q.worldguard.bukkit.BukkitAdapter");
        Object adapted = adapter.getMethod("adapt", World.class).invoke(null, world);
        return container.getClass().getMethod("get", weWorld).invoke(container, adapted);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void setFlag(Object region, String name, String stateName) {
        try {
            Class<?> flags = Class.forName("com.sk89q.worldguard.protection.flags.Flags");
            Object flag = flags.getField(name).get(null);
            Class<?> flagType = Class.forName("com.sk89q.worldguard.protection.flags.Flag");
            Class<?> stateType = Class.forName("com.sk89q.worldguard.protection.flags.StateFlag$State");
            Object state = Enum.valueOf((Class<? extends Enum>) stateType, stateName);
            region.getClass().getMethod("setFlag", flagType, Object.class).invoke(region, flag, state);
        } catch (NoSuchFieldException ignored) {
        } catch (Throwable ex) {
            plugin.getLogger().fine("WorldGuard flag " + name + " unavailable: " + ex.getMessage());
        }
    }

    private int getMinHeight(World world) {
        try { return (Integer) world.getClass().getMethod("getMinHeight").invoke(world); }
        catch (Throwable ignored) { return 0; }
    }
}
