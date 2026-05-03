package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

///
/// Tests for the WorldLayer class.
///
@DisplayName("In the WorldLayer class")
class WorldLayerTest { /* default */

    ///
    /// The layer to get the width and height.
    ///
    private final WorldLayer worldLayer = new WorldLayer();
    
    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        // This test ensures the class is not considered to have zero tests
        Assertions.assertNotNull(new Object(), "Mock test to prevent 0 tests warning");
    }

    ///
    ///Tests for the WorldLayer constructor
    ///
    @Nested
    @DisplayName("the constructor")
    class ConstructorTest { /* default */

        /// The valid tiles array used for constructor tests.
        int[][] validTiles;

        @BeforeEach
        void setUp() {
            validTiles = new int[worldLayer.getHeight()][worldLayer.getWidth()];
        }

        @Test
        @DisplayName("Empty constructor creates a grid with correct size and zero values")
        void emptyConstructorCreatesCorrectGrid() {
            final WorldLayer layer = new WorldLayer();
            final int[][] tiles = layer.getTiles();

            Assertions.assertAll(
                () -> Assertions.assertEquals(layer.getHeight(), tiles.length),
                () -> Assertions.assertEquals(layer.getWidth(), tiles[0].length)
            );

            for (int y = 0; y < layer.getHeight(); y++) {
                for (int x = 0; x < layer.getWidth(); x++) {
                    Assertions.assertEquals(0, tiles[y][x]);
                }
            }
        }

        @Test
        @DisplayName("constructor with tiles copies grid correctly")
        void constructorCopiesTilesCorrectly() {
            final int row = 3;
            final int col = 5;
            final int value = 7;

            validTiles[row][col] = value;
            final WorldLayer layer = WorldLayer.fromTiles(validTiles);

            Assertions.assertEquals(value, layer.getTile(col, row));
        }

        @Test
        @DisplayName("constructor throws exception when height is invalid")
        void constructorThrowsWhenHeightIsInvalid() {
            final int[][] invalid = new int[1][worldLayer.getWidth()];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> WorldLayer.fromTiles(invalid));
        }

        @Test
        @DisplayName("constructor throws exception when width is invalid")
        void constructorThrowsWhenWidthIsInvalid() {
            final int[][] invalid = new int[worldLayer.getHeight()][1];

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> WorldLayer.fromTiles(invalid));
        }

        @Test
        @DisplayName("copy constructor creates a new object independent of the original")
        void copyConstructorIndependence(){
            final WorldLayer original = new WorldLayer();

            original.setTile(2, 1, 10);

            final WorldLayer copy = new WorldLayer(original);
            copy.setTile(2,1,20);

            Assertions.assertAll(
                () -> Assertions.assertEquals(10, original.getTile(2, 1)),
                () -> Assertions.assertNotSame(original, copy)
            );
        }

        @Test
        @DisplayName("constructor performs defensive copy of tiles array")
        void constructorDefensiveCopy() {
            final int row = 2;
            final int col = 2;
            final int originalValue = 5;
            final int mutatedValue = 99;

            final int[][] tiles = new int[worldLayer.getHeight()][worldLayer.getWidth()];
            tiles[row][col] = originalValue;

            final WorldLayer layer = WorldLayer.fromTiles(tiles);

            // modify original array AFTER construction
            tiles[row][col] = mutatedValue;

            // layer must not be affected
            Assertions.assertEquals(originalValue, layer.getTile(col, row));
        }
    }

    ///
    /// Tests for the toString() method.
    ///
    @Nested
    @DisplayName("toString()")
    class ToStringTest { /* default */
        /// The world layer instance under test.
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("contains width height and tile information")
        void toStringContainsExpectedFields() {
            final String result = layer.toString();

            Assertions.assertAll(
                () -> Assertions.assertTrue(result.contains("WorldLayer")),
                () -> Assertions.assertTrue(result.contains("width=" + worldLayer.getWidth())),
                () -> Assertions.assertTrue(result.contains("height=" + worldLayer.getHeight())),
                () -> Assertions.assertTrue(result.contains("tiles="))
            );
        }
    }

    ///
    /// Tests for the equals() method.
    ///
    @Nested
    @DisplayName("equals()")
    class EqualsTest { /* default */

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            final WorldLayer layer = new WorldLayer();

            Assertions.assertEquals(layer, layer);
        }

        @Test
        @DisplayName("returns true when tile grids are identical")
        void equalsSameTiles() {
            final WorldLayer firstLayer = new WorldLayer();
            final WorldLayer secondLayer = new WorldLayer();

            firstLayer.setTile(4, 2, 9);
            secondLayer.setTile(4, 2, 9);

            Assertions.assertEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when tile grids differ")
        void equalsDifferentTiles() {
            final WorldLayer firstLayer = new WorldLayer();
            final WorldLayer secondLayer = new WorldLayer();

            firstLayer.setTile(1, 1, 2);
            secondLayer.setTile(1, 1, 6);

            Assertions.assertNotEquals(firstLayer, secondLayer);
        }

        @Test
        @DisplayName("returns false when comparing with different type")
        void equalsDifferentType() {
            final WorldLayer layer = new WorldLayer();

            Assertions.assertNotEquals("string", layer);
        }
    }

    ///
    /// Tests for the getTiles() method.
    ///
    @Nested
    @DisplayName("getTiles()")
    class GetTilesTest{ /* default */
        /// The world layer instance under test.
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("returns grid with correct dimensions")
        void getTilesReturnsCorrectDimensions(){
            final int[][] tiles = layer.getTiles();

            Assertions.assertAll(
                () -> Assertions.assertEquals(worldLayer.getHeight(), tiles.length),
                () -> Assertions.assertEquals(worldLayer.getWidth(), tiles[0].length)
            );
        }

        @Test
        @DisplayName("returns a copy and not the internal array")
        void getTilesReturnsCopy(){
            final int[][] tiles = layer.getTiles();
            tiles[0][0] = 99;

            Assertions.assertEquals(0, layer.getTile(0, 0));
        }
    }

    ///
    /// Tests for the getTile() method.
    ///
    @Nested
    @DisplayName("getTile()")
    class GetTileTest{ /* default */

        /// The world layer instance under test.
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

    ///
    /// Tests for the hashcode() method.
    ///
    @Nested
    @DisplayName("hashcode()")
    class HashcodeTest { /* default */

        @Test
        @DisplayName("equal objects must have same hashcode")
        void sameTilesSameHashCode() {
            final WorldLayer first = new WorldLayer();
            final WorldLayer second = new WorldLayer();

            first.setTile(10, 4, 3);
            second.setTile(10, 4, 3);

            Assertions.assertEquals(first.hashCode(), second.hashCode());
        }
    }

    ///
    /// Tests for the setTile() method.
    ///
    @Nested
    @DisplayName("setTile()")
    class SetTileTest { /* default */

        /// The world layer instance under test.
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
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.setTile(5, 3, -1));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void setTileXOutOfBounds() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.setTile(worldLayer.getWidth(), 5, 1));
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void setTileYOutOfBounds() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.setTile(5, worldLayer.getHeight(), 1));
        }

        @Test
        @DisplayName("throws exception when coordinates are negative")
        void setTileNegativeCoordinates() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.setTile(-1, -1, 3));
        }
    }

    ///
    /// Tests for the checkBounds() method.
    ///
    @Nested
    @DisplayName("checkBounds()")
    class CheckBoundsTest { /* default */

        /// The world layer instance under test.
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid coordinates")
        void validCoordinates() {
            Assertions.assertAll(
                () -> Assertions.assertDoesNotThrow(() -> layer.checkBounds(0, 0)),
                () -> Assertions.assertDoesNotThrow(() -> layer.checkBounds(worldLayer.getWidth() - 1, worldLayer.getHeight() - 1))
            );
        }

        @Test
        @DisplayName("throws exception when x is negative")
        void xNegative() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(-1, 0));
        }

        @Test
        @DisplayName("throws exception when y is negative")
        void yNegative() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(0, -1));
        }

        @Test
        @DisplayName("throws exception when x >= WIDTH")
        void xTooLarge() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(worldLayer.getWidth(), 0));
        }

        @Test
        @DisplayName("throws exception when y >= HEIGHT")
        void yTooLarge() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.checkBounds(0, worldLayer.getHeight()));
        }
    }

    ///
    /// Tests for the isTilesValid() method.
    ///
    @Nested
    @DisplayName("isTilesValid()")
    class IsTilesValidTest { /* default */

        /// The world layer instance under test.
        WorldLayer layer;

        @BeforeEach
        void setUp() {
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("does not throw for valid tiles array")
        void validTiles() {
            final int[][] validTiles = new int[worldLayer.getHeight()][worldLayer.getWidth()];

            Assertions.assertDoesNotThrow(() -> layer.isTilesValid(validTiles));
        }

        @Test
        @DisplayName("throws exception when height is incorrect")
        void invalidHeight() {
            final int[][] invalid = new int[10][worldLayer.getWidth()];

            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.isTilesValid(invalid));
        }

        @Test
        @DisplayName("throws exception when width is incorrect")
        void invalidWidth() {
            final int[][] invalid = new int[worldLayer.getHeight()][10];

            Assertions.assertThrows(IllegalArgumentException.class, () -> layer.isTilesValid(invalid));
        }
    }
}