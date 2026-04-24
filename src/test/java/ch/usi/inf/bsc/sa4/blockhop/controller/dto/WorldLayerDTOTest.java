package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the WorldLayerDTO class")
public class WorldLayerDTOTest {

    private int[][] tiles;

    @BeforeEach
    void setUp() {
        tiles = new int[14][256];
    }

    @Nested
    @DisplayName("equals()")
    class EqualsTest {

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            WorldLayerDTO dto = new WorldLayerDTO(tiles);
            assertEquals(dto, dto);
        }

        @Test
        @DisplayName("returns true when tile contents are identical")
        void equalsSameTileContent() {
            tiles[2][4] = 9;
            WorldLayerDTO first = new WorldLayerDTO(tiles);
            WorldLayerDTO second = new WorldLayerDTO(tiles);
            assertEquals(first, second);
        }

        @Test
        @DisplayName("returns false when tile contents differ")
        void equalsDifferentTileContent() {
            int[][] otherTiles = new int[14][256];
            tiles[0][0] = 1;
            otherTiles[0][0] = 2;
            WorldLayerDTO first = new WorldLayerDTO(tiles);
            WorldLayerDTO second = new WorldLayerDTO(otherTiles);
            assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when comparing with a different type")
        void equalsDifferentType() {
            WorldLayerDTO dto = new WorldLayerDTO(tiles);
            assertNotEquals("string", dto);
        }

        @Test
        @DisplayName("returns false when comparing with null")
        void equalsNull() {
            WorldLayerDTO dto = new WorldLayerDTO(tiles);
            assertNotEquals(null, dto);
        }
    }

    @Nested
    @DisplayName("hashCode()")
    class HashCodeTest {

        @Test
        @DisplayName("hash code is consistent across calls")
        void hashCodeConsistent() {
            WorldLayerDTO dto = new WorldLayerDTO(tiles);
            assertEquals(dto.hashCode(), dto.hashCode());
        }

        @Test
        @DisplayName("equal DTOs have the same hash code")
        void equalDTOsSameHashCode() {
            tiles[1][3] = 5;
            WorldLayerDTO first = new WorldLayerDTO(tiles);
            WorldLayerDTO second = new WorldLayerDTO(tiles);
            assertEquals(first.hashCode(), second.hashCode());
        }
    }

    @Nested
    @DisplayName("toString()")
    class ToStringTest {

        @Test
        @DisplayName("contains class name and tiles field")
        void toStringContainsExpectedContent() {
            WorldLayerDTO dto = new WorldLayerDTO(tiles);
            String result = dto.toString();
            assertTrue(result.contains("WorldLayerDTO"));
            assertTrue(result.contains("tiles="));
        }
    }
}
