package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/// Tests for the WorldLayer class.
@DisplayName("In the WorldLayer class")
public class WorldLayerTest {

    /// Cached height constant to avoid direct foreign field access.
    private static final int HEIGHT = WorldLayer.HEIGHT;
    /// Cached width constant to avoid direct foreign field access.
    private static final int WIDTH = WorldLayer.WIDTH;

    @Nested
    @DisplayName("the constructor")
    class ConstructorTest {

        int[][] validTiles;

        @BeforeEach
        void setUp() {
            validTiles = new int[HEIGHT][WIDTH];
        }

        @Test
        @DisplayName("Empty constructor creates a grid with correct size and zero values")
        void emptyConstructorCreatesCorrectGrid() {
            final WorldLayer layer = new WorldLayer();
            final int[][] tiles = layer.getTiles();

            Assertions.assertEquals(HEIGHT, tiles.length);
            Assertions.assertEquals(WIDTH, tiles[0].length);

            for (int y = 0; y < HEIGHT; y++) {
                for (int x = 0; x < WIDTH; x++) {
                    Assertions.assertEquals(0, tiles[y][x]);
                }
            }
        }

        @Test
        @DisplayName("constructor with tiles copies grid correctly")
        void constructorCopiesTilesCorrectly() {
            validTiles[3][5] = 7;
            final WorldLayer layer = WorldLayer.fromTiles(validTiles);

            Assertions.assertEquals(7, layer.getTile(5, 3));
        }

        @Test
        @DisplayName("constructor throws exception when height is invalid")
        void constructorThrowsWhenHeightIsInvalid() {
            final int[][] invalid = new int[1][WIDTH];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> WorldLayer.fromTiles(invalid));
        }

        @Test
        @DisplayName("constructor throws exception when width is invalid")
        void constructorThrowsWhenWidthIsInvalid() {
            final int[][] invalid = new int[HEIGHT][1];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> WorldLayer.fromTiles(invalid));
        }

        @Test
        @DisplayName("copy constructor creates a new object independent of the original")
        void copyConstructorIndependence() {
            final WorldLayer original = new WorldLayer();

            original.setTile(2, 1, 10);

            final WorldLayer copy = new WorldLayer(original);
            copy.setTile(2, 1, 20);

            Assertions.assertEquals(10, original.getTile(2, 1));
            Assertions.assertNotSame(original, copy);
        }

        @Test
        @DisplayName("constructor performs defensive copy of tiles array")
        void constructorDefensiveCopy() {
            final int[][] tiles = new int[HEIGHT][WIDTH];
            tiles[2][2] = 5;

            final WorldLayer layer = WorldLayer.fromTiles(tiles);

            // modify original array AFTER construction
            tiles[2][2] = 99;

            // layer must not be affected
            Assertions.assertEquals(5, layer.getTile(2, 2));
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("contains width height and tile information")
        void toStringContainsExpectedFields() {
            final String result = layer.toString();

            Assertions.assertTrue(result.contains("WorldLayer"));
            Assertions.assertTrue(result.contains("width=" + WIDTH));
            Assertions.assertTrue(result.contains("height=" + HEIGHT));
            Assertions.assertTrue(result.contains("tiles="));
        }
    }

    @Nested
    @DisplayName("equals()")
    class EqualsTest {
        int[][] tiles;

        @BeforeEach
        void setUp() {
            tiles = new int[HEIGHT][WIDTH];
        }

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            final WorldLayer layer = new WorldLayer();

            Assertions.assertEquals(layer, layer);
        }

        @Test
        @DisplayName("returns true when tile grids are identical")
        void equalsSameTiles() {
            tiles[2][4] = 9;

            final WorldLayer firstLayer = WorldLayer.fromTiles(tiles);
            final WorldLayer secondLayer = WorldLayer.fromTiles(tiles);

            Assertions.assertEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when tile grids differ")
        void equalsDifferentTiles() {
            final int[][] tiles1 = new int[HEIGHT][WIDTH];
            final int[][] tiles2 = new int[HEIGHT][WIDTH];

            tiles1[1][1] = 2;
            tiles2[1][1] = 6;

            final WorldLayer firstLayer = WorldLayer.fromTiles(tiles1);
            final WorldLayer secondLayer = WorldLayer.fromTiles(tiles2);

            Assertions.assertNotEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when comparing with different type")
        void equalsDifferentType() {
            final WorldLayer layer = new WorldLayer();

            Assertions.assertNotEquals("string", layer);
        }
    }

    @Nested
    @DisplayName("getTiles()")
    class GetTilesTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("returns grid with correct dimensions")
        void getTilesReturnsCorrectDimensions() {
            final int[][] tiles = layer.getTiles();

            Assertions.assertEquals(HEIGHT, tiles.length);
            Assertions.assertEquals(WIDTH, tiles[0].length);
        }

        @Test
        @DisplayName("returns a copy and not the internal array")
        void getTilesReturnsCopy() {
            final int[][] tiles = layer.getTiles();
            tiles[0][0] = 99;

            Assertions.assertEquals(0, layer.getTile(0, 0));
        }
    }

    @Nested
    @DisplayName("getTile()")
    class GetTileTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("returns correct tile value")
        void getTileReturnsCorrectValue() {
            layer.setTile(4, 2, 7);

            Assertions.assertEquals(7, layer.getTile(4, 2));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void getTileThrowsInvalidX() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.getTile(-1, 0));
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void getTileThrowsInvalidY() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.getTile(0, -1));
        }
    }

    @Nested
    @DisplayName("hashcode()")
    class HashcodeTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("hashcode must be consistent across equal objects")
        void hashCodeConsistent() {
            final int[][] tiles = new int[HEIGHT][WIDTH];
            final int tileY = tiles.length / 2;
            final int tileX = tiles[0].length / 2;
            tiles[tileY][tileX] = 3;

            final WorldLayer first = WorldLayer.fromTiles(tiles);
            final WorldLayer second = WorldLayer.fromTiles(tiles);

            Assertions.assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        @DisplayName("equal objects must have same hashcode")
        void sameTilesSameHashCode() {
            final int[][] tiles = new int[HEIGHT][WIDTH];
            final int tileY = tiles.length / 2;
            final int tileX = tiles[0].length / 2;
            tiles[tileY][tileX] = 3;

            final WorldLayer first = WorldLayer.fromTiles(tiles);
            final WorldLayer second = WorldLayer.fromTiles(tiles);

            Assertions.assertEquals(first.hashCode(), second.hashCode());
        }
    }

    @Nested
    @DisplayName("setTile()")
    class SetTileTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("sets tile correctly for valid coordinates and valid gid")
        void setTileValid() {
            layer.setTile(5, 3, 9);

            Assertions.assertEquals(9, layer.getTile(5, 3));
        }

        @Test
        @DisplayName("throws exception when gid is negative")
        void setTileNegativeGid() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.setTile(5, 3, -1));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void setTileXOutOfBounds() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.setTile(WIDTH, 5, 1));
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void setTileYOutOfBounds() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.setTile(5, HEIGHT, 1));
        }

        @Test
        @DisplayName("throws exception when coordinates are negative")
        void setTileNegativeCoordinates() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.setTile(-1, -1, 3));
        }
    }

    /// Tests for the checkBounds method.
    @Nested
    @DisplayName("checkBounds()")
    class CheckBoundsTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid coordinates")
        void validCoordinates() {
            Assertions.assertDoesNotThrow(() -> layer.checkBounds(0, 0));
            Assertions.assertDoesNotThrow(
                    () -> layer.checkBounds(WIDTH - 1, HEIGHT - 1));
        }

        @Test
        @DisplayName("throws exception when x is negative")
        void xNegative() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.checkBounds(-1, 0));
        }

        @Test
        @DisplayName("throws exception when y is negative")
        void yNegative() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.checkBounds(0, -1));
        }

        @Test
        @DisplayName("throws exception when x >= WIDTH")
        void xTooLarge() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.checkBounds(WIDTH, 0));
        }

        @Test
        @DisplayName("throws exception when y >= HEIGHT")
        void yTooLarge() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.checkBounds(0, HEIGHT));
        }
    }

    /// Tests for the isTilesValid method.
    @Nested
    @DisplayName("isTilesValid()")
    class IsTilesValidTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid tiles array")
        void validTiles() {
            final int[][] validTiles = new int[HEIGHT][WIDTH];

            Assertions.assertDoesNotThrow(() -> layer.isTilesValid(validTiles));
        }

        @Test
        @DisplayName("throws exception when height is incorrect")
        void invalidHeight() {
            final int[][] invalid = new int[10][WIDTH];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.isTilesValid(invalid));
        }

        @Test
        @DisplayName("throws exception when width is incorrect")
        void invalidWidth() {
            final int[][] invalid = new int[HEIGHT][10];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> layer.isTilesValid(invalid));
        }
    }
}