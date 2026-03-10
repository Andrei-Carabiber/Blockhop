package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the WorldLayer class")
public class WorldLayerTest{
    @Nested
    @DisplayName("the constructor")
    class ConstructorTest{

        int[][] validTiles;

        @BeforeEach
        void setUp(){
            validTiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
        }

        @Test
        @DisplayName("Empty constructor creates a grid with correct zise and zero values")
        void emptyConstructorCreatesCorrectGrid(){
            WorldLayer layer = new WorldLayer();
            int[][] tiles = layer.getTiles();

            assertEquals(WorldLayer.HEIGHT, tiles.length);
            assertEquals(WorldLayer.WIDTH, tiles[0].length);

            for(int y = 0; y <WorldLayer.HEIGHT; y++){
                for(int x = 0; x < WorldLayer.WIDTH; x++){
                    assertEquals(0, tiles[y][x]);
                }
            }
        }

        @Test
        @DisplayName("constructor with tiles copies grid correctly")
        void constructorCopiesTilesCorrectly(){
            validTiles[3][5] = 7;
            WorldLayer layer = new WorldLayer(validTiles);

            assertEquals(7,layer.getTile(5,3));
        }

        @Test
        @DisplayName("constructor throws exception when tiles are null")
        void constructorThrowsWhenTilesNull(){
            assertThrows(IllegalArgumentException.class,
                () -> new WorldLayer(null)
            );
        }

        @Test
        @DisplayName("constructor throws exception when height is invalid")
        void constructorThrowsWhenHeightIsInvalid(){
            int[][] invalid = new int[1][WorldLayer.WIDTH];

            assertThrows(IllegalArgumentException.class,
                () -> new WorldLayer(invalid)
            );
        }

        @Test
        @DisplayName("constructor throws exception when width is invalid")
        void constructorThrowsWhenWidthIsInvalid(){
            int[][] invalid = new int[WorldLayer.HEIGHT][1];

            assertThrows(IllegalArgumentException.class,
                () -> new WorldLayer(invalid)
            );
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTest{
        WorldLayer layer;
        
        @BeforeEach
        void setUp(){
            layer = new WorldLayer();
        }

        //TODO: test if string contains width, height, tile

    }

    @Nested
    @DisplayName("equals()")
    class EqualsTest{
        int[][] tiles;

        @BeforeEach
        void setUp(){
            tiles = new int[WorldLayer.HEIGHT][WorldLayer.WIDTH];
        }
        //TODO: test if it returns true when comparing to itself
        //TODO: test if it returns true when comparing to identical one
        //TODO: test if it returns false when comparing to one with different grid
        //TODO: test if it returns false when comparing to null
        //TODO: test if it returns true when comparing to another object of diff type
        
    }
}