package ru.server.gianthouse.structure;

import java.util.Objects;

/** Immutable world block coordinates. */
public final class BlockPos {
    public final int x;
    public final int y;
    public final int z;

    public BlockPos(int x, int y, int z) {
        this.x = x; this.y = y; this.z = z;
    }
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof BlockPos)) return false;
        BlockPos that = (BlockPos) other;
        return x == that.x && y == that.y && z == that.z;
    }
    @Override public int hashCode() { return Objects.hash(x, y, z); }
    @Override public String toString() { return x + "," + y + "," + z; }
    public static BlockPos parse(String value) {
        String[] parts = value.split(",");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid block position: " + value);
        return new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }
}
