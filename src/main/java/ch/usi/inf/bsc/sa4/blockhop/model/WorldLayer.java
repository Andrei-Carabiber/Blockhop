package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;
import java.util.Objects;

public class WorldLayer {

    public static final int HEIGHT = 14;
    public static final int WIDTH = 256;
    private final int[][] tiles;

    /// Creates an empty WorldLayer.
    ///
    /// @spec.requires nothing.
    /// @spec.effects Creates a new WorldLayer with tile grid that has dimensions HEIGHT×WIDTH
    ///                and every tile value is 0.
    public WorldLayer() {
        this.tiles = new int[HEIGHT][WIDTH];
    }

    /// Returns a string representation of the WorldLayer.
    ///
    /// @spec.requires nothing.
    /// @return a string containing the width, height, and the contents of the tile
    ///         grid of this WorldLayer.
    @Override
    public String toString() {
        return "WorldLayer{" + "width=" + WIDTH + ", height=" + HEIGHT + ", tiles=" + Arrays.deepToString(tiles) + "}";
    }

    // Nicolo:
    // constructor for world layer with existing tile grid
    public WorldLayer(int[][] tiles) {
        isTilesValid(tiles);
        // clone every element (array)
        this.tiles = Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);

    }

    // getTiles
    public int[][] getTiles() {
        // return copy so that real array can not get mutated
        return Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
    }

    // setter for the whole tile grid is useless because the entire world layer grid
    // is never fully replaced
    public int getTile(int x, int y) {
        checkBounds(x, y);
        return tiles[y][x];
    }

    // TODO: import tileset to check if the gid is effectively a block or a ground
    // type
    public void setTile(int x, int y, int gid) {
        checkBounds(x, y);
        if (gid < 0) {
            throw new IllegalArgumentException("invalid tile gid");
        }
        tiles[y][x] = gid;
    }

    // TODO: maybe use position instead of x, y integers
    // validation
    public void checkBounds(int x, int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new IllegalArgumentException("Position outside of bounds");
        }
    }

    public void isTilesValid(int[][] tiles) {

        if (tiles == null) {
            throw new IllegalArgumentException("Tiles cannot be null");
        }
        if (tiles.length != HEIGHT) {
            throw new IllegalArgumentException("tiles provided do not respect system requirements: height");
        }
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].length != WIDTH) {
                throw new IllegalArgumentException("tiles provided do not respect system requirements: width");
            }
        }

    }

    public boolean isEmpty(int x, int y) {
        return tiles[y][x] == 0;
    }

    // equals
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        WorldLayer other = (WorldLayer) obj;
        return Arrays.deepEquals(this.tiles, other.getTiles());
    }

    // hashCode
    @Override
    public int hashCode() {
        return Objects.hash(WIDTH, HEIGHT, Arrays.deepHashCode(tiles));
    }
}
