package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/// Tests for the WorldLayerDTO class.
@DisplayName("In the WorldLayerDTO class")
/* default */ class WorldLayerDTOTest {

    /// Shared tile grid used across tests.
    private int[][] tiles;

    /// Default constructor.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new WorldLayerDTOTest instance
    ///
    /* default */ WorldLayerDTOTest() {
        // required by SonarQube: each class must declare at least one constructor
    }

    @BeforeEach
    void setUp() {
        tiles = new int[14][256];
    }

    /// Tests for the equals method.
    @Nested
    @DisplayName("equals()")
    /* default */ class EqualsTest {

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            final WorldLayerDTO dto = new WorldLayerDTO(tiles);
            Assertions.assertEquals(dto, dto);
        }

        @Test
        @DisplayName("returns true when tile contents are identical")
        void equalsSameTileContent() {
            final int tileY = tiles.length / 2;
            final int tileX = tiles[0].length / 2;
            tiles[tileY][tileX] = 9;
            final WorldLayerDTO first = new WorldLayerDTO(tiles);
            final WorldLayerDTO second = new WorldLayerDTO(tiles);
            Assertions.assertEquals(first, second);
        }

        @Test
        @DisplayName("returns false when tile contents differ")
        void equalsDifferentTileContent() {
            final int[][] otherTiles = new int[14][256];
            tiles[0][0] = 1;
            otherTiles[0][0] = 2;
            final WorldLayerDTO first = new WorldLayerDTO(tiles);
            final WorldLayerDTO second = new WorldLayerDTO(otherTiles);
            Assertions.assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when comparing with a different type")
        void equalsDifferentType() {
            final WorldLayerDTO dto = new WorldLayerDTO(tiles);
            Assertions.assertNotEquals("string", dto);
        }

        @Test
        @DisplayName("returns false when comparing with null")
        void equalsNull() {
            final WorldLayerDTO dto = new WorldLayerDTO(tiles);
            Assertions.assertNotEquals(null, dto);
        }
    }

    /// Tests for the hashCode method.
    @Nested
    @DisplayName("hashCode()")
    /* default */ class HashCodeTest {

        @Test
        @DisplayName("hash code is consistent across equal objects")
        void hashCodeConsistent() {
            final int tileY = tiles.length / 2;
            final int tileX = tiles[0].length / 2;
            tiles[tileY][tileX] = 5;
            final WorldLayerDTO first = new WorldLayerDTO(tiles);
            final WorldLayerDTO second = new WorldLayerDTO(tiles);
            Assertions.assertEquals(first.hashCode(), second.hashCode());
        }

        @Test
        @DisplayName("equal DTOs have the same hash code")
        void equalDTOsSameHashCode() {
            final int tileY = tiles.length / 2;
            final int tileX = tiles[0].length / 2;
            tiles[tileY][tileX] = 5;
            final WorldLayerDTO first = new WorldLayerDTO(tiles);
            final WorldLayerDTO second = new WorldLayerDTO(tiles);
            Assertions.assertEquals(first.hashCode(), second.hashCode());
        }
    }

    /// Tests for the toString method.
    @Nested
    @DisplayName("toString()")
    /* default */ class ToStringTest {

        @Test
        @DisplayName("contains class name")
        void stringRepresentationContainsClassName() {
            final WorldLayerDTO dto = new WorldLayerDTO(tiles);
            Assertions.assertTrue(dto.toString().contains("WorldLayerDTO"));
        }

        @Test
        @DisplayName("contains tiles field")
        void stringRepresentationContainsTilesField() {
            final WorldLayerDTO dto = new WorldLayerDTO(tiles);
            Assertions.assertTrue(dto.toString().contains("tiles="));
        }
    }
}