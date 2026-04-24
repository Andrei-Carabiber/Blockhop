package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Arrays;
import java.util.Objects;
import org.springframework.data.annotation.PersistenceCreator;

public class WorldLayer {

    public static final int HEIGHT = 14;
    public static final int WIDTH = 256;

    //@Id
   // private String id;


    private int[][] tiles;

    /// Creates an empty WorldLayer.
    ///
    /// @spec.requires nothing.
    /// @spec.effects Creates a new WorldLayer with tile grid that has dimensions
    ///               HEIGHT×WIDTH and every tile value is 0.
    @PersistenceCreator
    public WorldLayer(/*String id*/) {
        //this.id = id;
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

    /// Creates a new WorldLayer object given some tiles
    /// @param tiles an array
    /// @spec.requires the length should respect int[14][256] size
    /// @spec.effects creates a new object with the deep copy of the provided array
    /// @throws IllegalArgumentException if tiles do not respect height or width
    public WorldLayer(/*String id,*/int[][] tiles) {
        isTilesValid(tiles);
        // clone every element (array)
        this.tiles = Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
        //this.id = id;
    }


    ///
    /// Copy constructor for WorldLayer
    ///     
    /// @spec.requires other to be not null
    /// @spec.effects creates a new WorldLayer with the deep copy of the provided WorldLayer
    ///
    public WorldLayer(WorldLayer other) {
        this.tiles = new int[HEIGHT][WIDTH];
        if (other != null && other.tiles != null) {
            for (int y = 0; y < Math.min(other.tiles.length, HEIGHT); y++) {
                this.tiles[y] = Arrays.copyOf(other.tiles[y], WIDTH);
            }
        }
    }

    ///
    /// Gets the width
    /// 
    /// @spec.requires nothing.
    /// @spec.effects nothing.
    /// @return the width
    public int getWidth() {
        return WIDTH;
    }

    ///
    /// Gets the height
    /// 
    /// @spec.requires nothing.
    /// @spec.effects nothing.
    /// @return the height
    public int getHeight() {
        return HEIGHT;
    }

    /// Returns a copy of the tiles grid
    /// 
    /// @spec.requires nothing
    /// @spec.effects returns the copy of the bidimensional array
    /// @return an array int[14][256] representing the grid
    public int[][] getTiles() {
        // return copy so that real array can not get mutated
        return Arrays.stream(tiles).map(int[]::clone).toArray(int[][]::new);
    }

    /// Return a specific tile at position x,y in the grid
    /// 
    /// @param x an integer
    /// @param y an integer
    /// @spec.requires x,y to be inside the grid's bounds
    /// @spec.effects returns the tile at {@code tiles[y][x]}
    /// @return an integer representing the gid of the tile
    /// @throws IllegalArgumentException if the position is out of bounds
    public int getTile(int x, int y) {
        checkBounds(x, y);
        return tiles[y][x];
    }

    /// Modifies a specific tile at position x,y in the grid with a gid
    /// 
    /// @param x   an integer
    /// @param y   an integer
    /// @param gid an integer
    /// @spec.requires x,y to be inside of gird's bounds and gid to be positive,
    ///                existing and of type block or ground
    /// @spec.effects modifies the entry {@code tiles[y][x]} with the given gid
    /// @throws IllegalArgumentException if x and y are out of bounds or tile gid
    ///                                  is invalid
    public void setTile(int x, int y, int gid) {
        checkBounds(x, y);
        // add another condition for inexistent gids
        if (gid < 0) {
            throw new IllegalArgumentException("invalid tile gid");
        }
        tiles[y][x] = gid;
    }

    /// TODO: maybe use position instead of x, y integers Checks the bounds of a
    /// specific position
    /// 
    /// @param x an integer
    /// @param y an integer
    /// @spec.requires nothing
    /// @throws IllegalArgumentException if x and y are out of bounds
    public void checkBounds(int x, int y) {
        if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT) {
            throw new IllegalArgumentException("Position outside of bounds");
        }
    }

    /// Checks the validity of a tiles array's size
    /// 
    /// @param tiles an array
    /// @spec.requires nothing
    /// @throws IllegalArgumentException if the height is not 14 or if the width is
    ///                                  not 256
    public void isTilesValid(int[][] tiles) {

        if (tiles.length != HEIGHT) {
            throw new IllegalArgumentException("tiles provided do not respect system requirements: height");
        }
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i].length != WIDTH) {
                throw new IllegalArgumentException("tiles provided do not respect system requirements: width");
            }
        }

    }

    /// Checks if a specific tile is an empty tile
    /// 
    /// @param x an integer
    /// @param y an integer
    /// @spec.requires x,y to be inside of gird's bounds
    /// @spec.effects returns true if it's empty (0), false if it's not
    /// @return a boolean
    /// @throws IllegalArgumentException if the position is out of bounds
    public boolean isEmpty(int x, int y) {
        checkBounds(x, y);
        return tiles[y][x] == 0;
    }

    /// Checks if the caller and the object are equals
    /// 
    /// @param obj an object
    /// @spec.requires nothing
    /// @spec.effects returns true if the objects are equal, false if they are not
    /// @return a boolean
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }

        WorldLayer other = (WorldLayer) obj;
        return Arrays.deepEquals(this.tiles, other.getTiles());
    }

    /// Returns a string representing the hashcode of an object
    /// 
    /// @spec.requires nothing
    /// @spec.effects returns a string hashcode based on the fields
    /// @return a string
    @Override
    public int hashCode() {
        return Objects.hash(WIDTH, HEIGHT, Arrays.deepHashCode(tiles));
    }
}