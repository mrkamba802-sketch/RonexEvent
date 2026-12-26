package ru.server.gianthouse.structure;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import ru.server.gianthouse.GiantHousePlugin;
import java.util.LinkedHashMap;
import java.util.Map;

/** Creates a furnished giant bedroom. Coordinates are relative to the floor center. */
public final class HouseBuilder {
    private final GiantHousePlugin plugin;
    private final int width, depth, height, hx, hz;
    private final Material floor, yellow, white, ceiling;
    private final Map<BlockPos, Material> blocks = new LinkedHashMap<BlockPos, Material>();

    public HouseBuilder(GiantHousePlugin plugin) {
        this.plugin = plugin;
        FileConfiguration cfg = plugin.getConfig();
        this.width = odd(clamp(cfg.getInt("structure.width", 41), 31, 81));
        this.depth = odd(clamp(cfg.getInt("structure.depth", 31), 25, 71));
        this.height = clamp(cfg.getInt("structure.height", 18), 14, 32);
        this.hx = width / 2; this.hz = depth / 2;
        this.floor = material(cfg.getString("structure.floor-material"), Material.OAK_PLANKS);
        this.yellow = material(cfg.getString("structure.wall-yellow-material"), Material.YELLOW_TERRACOTTA);
        this.white = material(cfg.getString("structure.wall-white-material"), Material.WHITE_TERRACOTTA);
        this.ceiling = material(cfg.getString("structure.ceiling-material"), Material.DARK_OAK_PLANKS);
    }
    public int getWidth() { return width; }
    public int getDepth() { return depth; }
    public int getHeight() { return height; }

    public Map<BlockPos, Material> build(int[][] surfaceHeights) {
        blocks.clear();
        makeFloor(); makeWalls(); makeCeiling(); makePillars(surfaceHeights);
        makeEntranceSteps(); makeWindows(); makeFurniture();
        return blocks;
    }

    private void makeFloor() {
        box(-hx, 0, -hz, hx, 0, hz, floor);
        box(-hx + 3, 1, -hz + 3, hx - 3, 1, hz - 3, Material.RED_CARPET);
        for (int x = -hx + 5; x <= hx - 5; x += 5)
            for (int z = -hz + 5; z <= hz - 5; z += 5) put(x, 1, z, Material.WHITE_CARPET);
        for (int x = -hx + 2; x <= hx - 2; x++) {
            put(x, 1, -hz + 2, Material.OAK_SLAB);
            put(x, 1, hz - 2, Material.OAK_SLAB);
        }
        for (int z = -hz + 2; z <= hz - 2; z++) {
            put(-hx + 2, 1, z, Material.OAK_SLAB);
            put(hx - 2, 1, z, Material.OAK_SLAB);
        }
    }

    private void makeWalls() {
        int top = height - 2;
        for (int y = 1; y <= top; y++) {
            for (int x = -hx; x <= hx; x++) {
                put(x, y, -hz, stripeMaterial(x, y));
                if (Math.abs(x) > 1 || y > 4) put(x, y, hz, stripeMaterial(x, y));
            }
            for (int z = -hz; z <= hz; z++) {
                put(-hx, y, z, stripeMaterial(z, y));
                put(hx, y, z, stripeMaterial(z + 2, y));
            }
        }
        for (int x = -hx; x <= hx; x += 5) {
            box(x, 1, -hz - 1, x, top, -hz - 1, Material.STRIPPED_DARK_OAK_LOG);
            if (Math.abs(x) > 2) box(x, 1, hz + 1, x, top, hz + 1, Material.STRIPPED_DARK_OAK_LOG);
        }
        for (int z = -hz; z <= hz; z += 5) {
            box(-hx - 1, 1, z, -hx - 1, top, z, Material.STRIPPED_DARK_OAK_LOG);
            box(hx + 1, 1, z, hx + 1, top, z, Material.STRIPPED_DARK_OAK_LOG);
        }
        box(-2, 1, hz, -2, 5, hz, Material.STRIPPED_DARK_OAK_LOG);
        box(2, 1, hz, 2, 5, hz, Material.STRIPPED_DARK_OAK_LOG);
        box(-2, 5, hz, 2, 5, hz, Material.DARK_OAK_PLANKS);
    }

    private Material stripeMaterial(int coordinate, int y) {
        if (y % 6 == 0) return Material.ORANGE_TERRACOTTA;
        return Math.floorMod(coordinate, 6) < 3 ? yellow : white;
    }

    private void makeCeiling() {
        box(-hx, height - 1, -hz, hx, height - 1, hz, ceiling);
        box(-hx, height - 1, -hz, hx, height - 1, -hz + 1, Material.SPRUCE_PLANKS);
        box(-hx, height - 1, hz - 1, hx, height - 1, hz, Material.SPRUCE_PLANKS);
        box(-hx, height - 1, -hz, -hx + 1, height - 1, hz, Material.SPRUCE_PLANKS);
        box(hx - 1, height - 1, -hz, hx, height - 1, hz, Material.SPRUCE_PLANKS);
    }

    private void makePillars(int[][] surfaceHeights) {
        int[] px = {-hx + 1, hx - 1}; int[] pz = {-hz + 1, hz - 1};
        for (int x : px) for (int z : pz) box(x, 1, z, x, height - 2, z, Material.DARK_OAK_LOG);
        if (surfaceHeights != null && surfaceHeights.length == width) {
            for (int x : px) for (int z : pz) {
                int surface = surfaceHeights[x + hx][z + hz];
                for (int y = surface + 1; y < 0; y++) put(x, y, z, Material.DARK_OAK_LOG);
            }
        }
    }

    private void makeEntranceSteps() {
        box(-2, 0, hz + 1, 2, 0, hz + 1, Material.OAK_PLANKS);
        box(-2, 1, hz + 2, 2, 1, hz + 2, Material.OAK_PLANKS);
    }

    private void makeWindows() {
        int bottom = 5, top = Math.min(height - 5, 11);
        for (int x : new int[]{-hx + 7, hx - 7}) {
            box(x - 2, bottom, -hz, x + 2, top, -hz, Material.LIGHT_BLUE_STAINED_GLASS);
            box(x, bottom, -hz, x, top, -hz, Material.BLACK_STAINED_GLASS_PANE);
            box(x - 2, bottom + 2, -hz, x + 2, bottom + 2, -hz, Material.WHITE_TERRACOTTA);
        }
        for (int z : new int[]{-hz + 7, hz - 7}) {
            box(-hx, bottom, z - 2, -hx, top, z + 2, Material.LIGHT_BLUE_STAINED_GLASS);
            box(hx, bottom, z - 2, hx, top, z + 2, Material.LIGHT_BLUE_STAINED_GLASS);
        }
        for (int x : new int[]{-hx + 7, hx - 7}) {
            box(x - 3, bottom - 1, -hz, x + 3, bottom - 1, -hz, Material.STRIPPED_DARK_OAK_LOG);
            box(x - 3, top + 1, -hz, x + 3, top + 1, -hz, Material.STRIPPED_DARK_OAK_LOG);
        }
    }

    private void makeFurniture() {
        box(-hx + 4, 2, -4, -hx + 12, 3, 4, Material.YELLOW_CONCRETE);
        box(-hx + 5, 4, -3, -hx + 11, 4, 3, Material.BLUE_CARPET);
        box(-hx + 5, 4, -4, -hx + 7, 4, -2, Material.LIGHT_BLUE_CARPET);
        box(-hx + 4, 2, -5, -hx + 12, 8, -5, Material.BIRCH_PLANKS);
        box(-hx + 6, 5, -5, -hx + 10, 5, -5, Material.GRAY_CARPET);
        box(-hx + 13, 2, -4, -hx + 15, 3, -2, Material.YELLOW_TERRACOTTA);
        box(-hx + 14, 4, -3, -hx + 14, 6, -3, Material.END_ROD);
        put(-hx + 14, 7, -3, Material.SEA_LANTERN);
        box(-4, 3, -hz + 3, 5, 3, -hz + 7, Material.SPRUCE_PLANKS);
        box(-4, 2, -hz + 4, -3, 2, -hz + 6, Material.DARK_OAK_LOG);
        box(4, 2, -hz + 4, 5, 2, -hz + 6, Material.DARK_OAK_LOG);
        box(0, 2, -hz + 8, 1, 4, -hz + 9, Material.OAK_PLANKS);
        box(hx - 5, 2, -4, hx - 2, 10, 4, Material.BOOKSHELF);
        box(hx - 6, 2, -5, hx - 1, 2, 5, Material.DARK_OAK_PLANKS);
        for (int y = 4; y <= 9; y += 2) box(hx - 5, y, -4, hx - 2, y, 4, Material.SPRUCE_SLAB);
        box(hx - 9, 2, hz - 8, hx - 4, 11, hz - 6, Material.DARK_OAK_PLANKS);
        box(hx - 8, 3, hz - 5, hx - 5, 9, hz - 5, Material.WHITE_TERRACOTTA);
        box(-4, 8, -hz, 4, 13, -hz, Material.BROWN_TERRACOTTA);
        box(-3, 9, -hz - 1, 3, 12, -hz - 1, Material.LIGHT_GRAY_WOOL);
        put(0, 10, -hz - 2, Material.REDSTONE_BLOCK);
        box(8, 10, -hz, 12, 14, -hz, Material.DARK_OAK_PLANKS);
        box(9, 11, -hz - 1, 11, 13, -hz - 1, Material.YELLOW_TERRACOTTA);
        put(10, 12, -hz - 2, Material.GOLD_BLOCK);
        box(-2, 3, 1, 2, 3, 4, Material.SPRUCE_PLANKS);
        box(-2, 2, 2, -1, 2, 3, Material.DARK_OAK_LOG);
        box(1, 2, 2, 2, 2, 3, Material.DARK_OAK_LOG);
        box(-1, 4, 2, 1, 4, 3, Material.CAKE);
        box(7, 2, 7, 10, 4, 10, Material.RED_TERRACOTTA);
        box(8, 5, 8, 9, 7, 9, Material.ORANGE_WOOL);
        box(hx - 8, 2, -1, hx - 3, 6, 1, Material.STONE_BRICKS);
        box(hx - 7, 2, 0, hx - 4, 4, 1, Material.BLACKSTONE);
        put(hx - 5, 3, 0, Material.MAGMA_BLOCK);
        for (int x = -hx + 4; x <= hx - 4; x += 8) {
            box(x, height - 2, -hz + 3, x, height - 2, hz - 3, Material.STRIPPED_DARK_OAK_LOG);
            put(x, height - 3, 0, Material.CHAIN);
            box(x - 1, height - 4, -1, x + 1, height - 4, 1, Material.GLOWSTONE);
        }
    }

    private void box(int x1, int y1, int z1, int x2, int y2, int z2, Material material) {
        int minX = Math.min(x1, x2), maxX = Math.max(x1, x2);
        int minY = Math.min(y1, y2), maxY = Math.max(y1, y2);
        int minZ = Math.min(z1, z2), maxZ = Math.max(z1, z2);
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++) put(x, y, z, material);
    }
    private void put(int x, int y, int z, Material material) { blocks.put(new BlockPos(x, y, z), material); }
    private Material material(String name, Material fallback) {
        if (name == null) return fallback;
        Material parsed = Material.matchMaterial(name);
        return parsed != null && parsed.isBlock() ? parsed : fallback;
    }
    private int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private int odd(int value) { return value % 2 == 0 ? Math.min(81, value + 1) : value; }
}
