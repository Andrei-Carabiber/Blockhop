package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the WorldLayer class")
public class WorldLayerTest {
    @Nested
    @DisplayName("the constructor")
    class ConstructorTest {

        int[][] validTiles;

        @BeforeEach
        void setUp() {
            validTiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
        }

        @Test
        @DisplayName("Empty constructor creates a grid with correct zise and zero values")
        void emptyConstructorCreatesCorrectGrid() {
            WorldLayer layer = new WorldLayer();
            int[][] tiles = layer.getTiles();

            assertEquals(WorldLayer.HEIGHT, tiles.length);
            assertEquals(WorldLayer.WIDTH, tiles[0].length);

            for (int y = 0; y < WorldLayer.HEIGHT; y++) {
                for (int x = 0; x < WorldLayer.WIDTH; x++) {
                    assertEquals(0, tiles[y][x]);
                }
            }
        }

        @Test
        @DisplayName("constructor with tiles copies grid correctly")
        void constructorCopiesTilesCorrectly() {
            validTiles[3][5] = 7;
            WorldLayer layer = new WorldLayer(validTiles);

            assertEquals(7, layer.getTile(5, 3));
        }

        @Test
        @DisplayName("constructor throws exception when height is invalid")
        void constructorThrowsWhenHeightIsInvalid() {
            int[][] invalid = new int[1][WorldLayer.WIDTH];

            assertThrows(IllegalArgumentException.class,
                    () -> new WorldLayer(invalid));
        }

        @Test
        @DisplayName("constructor throws exception when width is invalid")
        void constructorThrowsWhenWidthIsInvalid() {
            int[][] invalid = new int[WorldLayer.HEIGHT][1];

            assertThrows(IllegalArgumentException.class,
                    () -> new WorldLayer(invalid));
        }

        @Test
        @DisplayName("constructor performs defensive copy of tiles array")
        void constructorDefensiveCopy() {
            int[][] tiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
            tiles[2][2] = 5;

            WorldLayer layer = new WorldLayer(tiles);

            // modify original array AFTER construction
            tiles[2][2] = 99;

            // layer must not be affected
            assertEquals(5, layer.getTile(2, 2));
        }

        @Test
        @DisplayName("copy constructor creates independent copy")
        void copyConstructorIndependence() {
            WorldLayer original = new WorldLayer();
            original.setTile(3, 3, 7);

            WorldLayer copy = new WorldLayer(original);

            // modify copy
            copy.setTile(3, 3, 99);

            // original must stay unchanged
            assertEquals(7, original.getTile(3, 3));
            assertEquals(99, copy.getTile(3, 3));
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
            String result = layer.toString();

            assertTrue(result.contains("WorldLayer"));
            assertTrue(result.contains("width=" + WorldLayer.WIDTH));
            assertTrue(result.contains("height=" + WorldLayer.HEIGHT));
            assertTrue(result.contains("tiles="));
        }

    }

    @Nested
    @DisplayName("equals()")
    class EqualsTest {
        int[][] tiles;

        @BeforeEach
        void setUp() {
            tiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
        }

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            WorldLayer layer = new WorldLayer();

            assertEquals(layer, layer);
        }

        @Test
        @DisplayName("returns true when tile grids are identical")
        void equalsSameTiles() {
            tiles[2][4] = 9;

            WorldLayer firstLayer = new WorldLayer(tiles);
            WorldLayer secondLayer = new WorldLayer(tiles);

            assertEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when tile grids differ")
        void equalsDifferentTiles() {
            int[][] tiles1 = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
            int[][] tiles2 = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];

            tiles1[1][1] = 2;
            tiles2[1][1] = 6;

            WorldLayer firstLayer = new WorldLayer(tiles1);
            WorldLayer secondLayer = new WorldLayer(tiles2);

            assertNotEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when comparing with different type")
        void equalsDifferentType() {
            WorldLayer layer = new WorldLayer();

            assertNotEquals("string", layer);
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
            int[][] tiles = layer.getTiles();

            assertEquals(WorldLayer.HEIGHT, tiles.length);
            assertEquals(WorldLayer.WIDTH, tiles[0].length);
        }

        @Test
        @DisplayName("returns a copy and not the internal array")
        void getTilesReturnsCopy() {
            int[][] tiles = layer.getTiles();
            tiles[0][0] = 99;

            assertEquals(0, layer.getTile(0, 0));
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

            assertEquals(7, layer.getTile(4, 2));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void getTileThrowsInvalidX() {
            assertThrows(IllegalArgumentException.class,
                    () -> layer.getTile(-1, 0));
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void getTileThrowsInvalidY() {
            assertThrows(IllegalArgumentException.class,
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
        @DisplayName("hashcode must be consistent")
        void hashCodeConsistent() {
            int first = layer.hashCode();
            int second = layer.hashCode();

            assertEquals(first, second);
        }

        @Test
        @DisplayName("equal objects must have same hashcode")
        void sameTilesSameHashCode() {
            int[][] tiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
            tiles[4][10] = 3;

            WorldLayer first = new WorldLayer(tiles);
            WorldLayer second = new WorldLayer(tiles);

            assertEquals(first.hashCode(), second.hashCode());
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

            assertEquals(9, layer.getTile(5, 3));
        }

        @Test
        @DisplayName("throws exception when gid is negative")
        void setTileNegativeGid() {
            assertThrows(IllegalArgumentException.class, () -> layer.setTile(5, 3, -1));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void setTileXOutOfBounds() {
            assertThrows(IllegalArgumentException.class, () -> layer.setTile(WorldLayer.WIDTH, 5, 1));
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void setTileYOutOfBounds() {
            assertThrows(IllegalArgumentException.class, () -> layer.setTile(5, WorldLayer.HEIGHT, 1));
        }

        @Test
        @DisplayName("throws exception when coordinates are negative")
        void setTileNegativeCoordinates() {
            assertThrows(IllegalArgumentException.class, () -> layer.setTile(-1, -1, 3));
        }

    }

    @Nested
    @DisplayName("checkBounds()")
    class checkBoundsTest {

        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid coordinates")
        void validCoordinates() {
            assertDoesNotThrow(() -> layer.checkBounds(0, 0));
            assertDoesNotThrow(() -> layer.checkBounds(WorldLayer.WIDTH - 1, WorldLayer.HEIGHT - 1));
        }

        @Test
        @DisplayName("throws exception when x is negative")
        void xNegative() {
            assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(-1, 0));
        }

        @Test
        @DisplayName("throws exception when y is negative")
        void yNegative() {
            assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(0, -1));
        }

        @Test
        @DisplayName("throws exception when x >= WIDTH")
        void xTooLarge() {
            assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(WorldLayer.WIDTH, 0));
        }

        @Test
        @DisplayName("throws exception when y >= HEIGHT")
        void yTooLarge() {
            assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(0, WorldLayer.HEIGHT));
        }

    }

    @Nested
    @DisplayName("isTilesValid()")
    class isTilesValidTest {
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid tiles array")
        void validTiles() {
            int[][] validTiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];

            assertDoesNotThrow(() -> layer.isTilesValid(validTiles));
        }

        @Test
        @DisplayName("throws exception when height is incorrect")
        void invalidHeight() {
            int[][] invalid = new int[10][WorldLayer.WIDTH];

            assertThrows(IllegalArgumentException.class, () -> layer.isTilesValid(invalid));
        }

        @Test
        @DisplayName("throws exception when width is incorrect")
        void invalidWidth() {
            int[][] invalid = new int[WorldLayer.HEIGHT][10];

            assertThrows(IllegalArgumentException.class, () -> layer.isTilesValid(invalid));
        }
    }
}