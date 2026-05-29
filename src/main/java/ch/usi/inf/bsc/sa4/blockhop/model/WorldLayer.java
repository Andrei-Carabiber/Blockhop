/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;
import java.util.Objects;
import org.springframework.data.annotation.PersistenceCreator;

///
/// Represents the world (tile) layer of a level.
///
public final class WorldLayer {

    /// The height of the tile grid.
    public static final int HEIGHT = 14;

    /// The width of the tile grid.
    public static final int WIDTH = 256;

    /// The two-dimensional array of tile GIDs representing the grid.
    private int[][] tiles;


    /* CONSTRUCTORS */

    ///
    /// Creates an empty WorldLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new WorldLayer with a HEIGHT×WIDTH grid of 0s
    ///
    @PersistenceCreator
    public WorldLayer() {
        this.tiles = new int[HEIGHT][WIDTH];
    }

    ///
    /// Static factory method that creates a WorldLayer from a tiles array.
    ///
    /// @spec.requires tiles must have dimensions HEIGHT×WIDTH
    /// @spec.modifies nothing
    /// @spec.effects returns a new WorldLayer with a deep copy of the array
    /// @param tiles a two-dimensional array of tile gids
    /// @return a new WorldLayer built from the given tiles
    /// @throws IllegalArgumentException if tiles dimensions are invalid
    ///
    public static WorldLayer fromTiles(final int[]... tiles) {
        validateTiles(tiles);
        final WorldLayer wl = new WorldLayer();
        wl.tiles = Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
        return wl;
    }

    ///
    /// Copy constructor for WorldLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new WorldLayer with a deep copy of other
    /// @param other the WorldLayer to copy
    ///
    public WorldLayer(final WorldLayer other) {
        this.tiles = new int[HEIGHT][WIDTH];
        if (other != null && other.tiles != null) {
            for (int y = 0; y < Math.min(other.tiles.length, HEIGHT); y++) {
                this.tiles[y] = Arrays.copyOf(other.tiles[y], WIDTH);
            }
        }
    }

    ///
    /// Gets the width.
    ///
    /// @return the width
    ///
    public int getWidth() {
        return WIDTH;
    }

    ///
    /// Gets the height.
    ///
    /// @return the height
    ///
    public int getHeight() {
        return HEIGHT;
    }

    ///
    /// Returns a copy of the tiles grid.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a deep copy of the tile grid
    /// @return an int[HEIGHT][WIDTH] array representing the grid
    ///
    public int[][] getTiles() {
        return Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
    }

    ///
    /// Returns the tile gid at position (x, y).
    ///
    /// @spec.requires x and y must be within grid bounds
    /// @spec.modifies nothing
    /// @spec.effects returns the tile at position (x, y) in the grid
    /// @param x the x coordinate
    /// @param y the y coordinate
    /// @return an integer representing the gid of the tile
    /// @throws IllegalArgumentException if the position is out of bounds
    ///
    public int getTile(final int x, final int y) {
        checkBounds(x, y);
        return tiles[y][x];
    }

    ///
    /// Returns whether the tile at (x, y) is empty.
    ///
    /// @spec.requires x and y must be within grid bounds
    /// @spec.modifies nothing
    /// @spec.effects returns true if the tile gid == 0, false otherwise
    /// @param x the x coordinate
    /// @param y the y coordinate
    /// @return true if the tile is empty, false otherwise
    /// @throws IllegalArgumentException if the position is out of bounds
    ///
    public boolean isEmpty(final int x, final int y) {
        checkBounds(x, y);
        return tiles[y][x] == 0;
    }


    /* MUTATORS */

    ///
    /// Sets the tile gid at position (x, y).
    ///
    /// @spec.requires x and y within bounds, gid must be non-negative
    /// @spec.modifies this
    /// @spec.effects sets the tile at position (x, y) to the given gid
    /// @param x   the x coordinate
    /// @param y   the y coordinate
    /// @param gid the tile gid to set
    /// @throws IllegalArgumentException if position is out of bounds or gid &lt; 0
    ///
    public void setTile(final int x, final int y, final int gid) {
        checkBounds(x, y);
        if (gid < 0) {
            throw new IllegalArgumentException("invalid tile gid");
        }
        tiles[y][x] = gid;
    }


    /* VALIDATORS */

    ///
    /// Checks that the given position is within bounds.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the position is out of bounds
    /// @param x the x coordinate
    /// @param y the y coordinate
    /// @throws IllegalArgumentException if x or y are out of bounds
    ///
    public void checkBounds(final int x, final int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new IllegalArgumentException("Position outside of bounds");
        }
    }

    ///
    /// Validates the dimensions of a tiles array.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the array does not have the required dimensions
    /// @param tiles the array to validate
    /// @throws IllegalArgumentException if dimensions are not HEIGHT×WIDTH
    ///
    public static void validateTiles(final int[]... tiles) {
        if (tiles.length != HEIGHT) {
            throw new IllegalArgumentException(
                    "tiles provided do not respect system requirements: height");
        }
        for (final int[] row : tiles) {
            if (row.length != WIDTH) {
                throw new IllegalArgumentException(
                        "tiles provided do not respect system requirements: width");
            }
        }
    }

    ///
    /// Kept for backwards compatibility. Delegates to validateTiles.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the array does not have the required dimensions
    /// @param tiles the array to validate
    /// @throws IllegalArgumentException if dimensions are not HEIGHT×WIDTH
    ///
    public void isTilesValid(final int[]... tiles) {
        validateTiles(tiles);
    }


    /* OVERRIDDEN METHODS */

    ///
    /// Returns a string representation of the WorldLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string with the width, height, and tile grid
    /// @return a string containing the width, height, and the tile grid
    ///
    @Override
    public String toString() {
        return "WorldLayer{" + "width=" + WIDTH + ", height=" + HEIGHT
                + ", tiles=" + Arrays.deepToString(tiles) + "}";
    }

    ///
    /// Checks whether this WorldLayer equals another object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the objects have identical tile grids
    /// @param obj the object to compare with
    /// @return true if the objects are equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof WorldLayer other
                && Arrays.deepEquals(this.tiles, other.getTiles()));
    }

    ///
    /// Returns the hash code of this WorldLayer.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the hash code based on the tile grid
    /// @return the hash code of this WorldLayer
    ///
    @Override
    public int hashCode() {
        return Objects.hash(WIDTH, HEIGHT, Arrays.deepHashCode(tiles));
    }
}