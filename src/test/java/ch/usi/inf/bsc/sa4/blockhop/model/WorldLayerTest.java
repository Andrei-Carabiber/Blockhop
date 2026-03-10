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
        @DisplayName("returns false when comparing to null")
        void equalsNull() {
            WorldLayer layer = new WorldLayer();

            assertNotEquals(layer,null);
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
    class GetTilesTest{
        WorldLayer layer;

        @BeforeEach
        void setUp(){
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("returns grid with correct dimensions")
        void getTilesReturnsCorrectDimensions(){
            int[][] tiles = layer.getTiles();

            assertEquals(WorldLayer.HEIGHT, tiles.length);
            assertEquals(WorldLayer.WIDTH, tiles[0].length);
        }

        @Test
        @DisplayName("returns a copy and not the internal array")
        void getTilesReturnsCopy(){
            int[][] tiles = layer.getTiles();
            tiles[0][0] = 99;

            assertEquals(0, layer.getTile(0, 0));
        }
    }

    @Nested
    @DisplayName("getTile()")
    class GetTileTest{
        WorldLayer layer;

        @BeforeEach
        void setUp(){
            layer = new WorldLayer();
        }

        @Test
        @DisplayName("returns correct tile value")
        void getTileReturnsCorrectValue(){
            layer.setTile(4,2,7);

            assertEquals(7,layer.getTile(4,2));
        }

        @Test
        @DisplayName("throws exception when x is out of bounds")
        void getTileThrowsInvalidX(){
            assertThrows(IllegalArgumentException.class,
                () -> layer.getTile(-1,0)
            );
        }

        @Test
        @DisplayName("throws exception when y is out of bounds")
        void getTileThrowsInvalidY(){
            assertThrows(IllegalArgumentException.class,
                () -> layer.getTile(0, -1)
            );
        }
    }
}