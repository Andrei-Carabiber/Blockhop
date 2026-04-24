package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Tests for the WorldTileDeleteDTO class.
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects verifies the behaviour of WorldTileDeleteDTO
///
@DisplayName("In the WorldTileDeleteDTO class")
/* default */ class WorldTileDeleteDTOTest {

    @Test
    @DisplayName("default constructor creates a DTO with x equal to 0")
    void defaultConstructorCreatesWithZeroX() {
        WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
        assertEquals(0, dto.getX());
    }

    @Test
    @DisplayName("default constructor creates a DTO with y equal to 0")
    void defaultConstructorCreatesWithZeroY() {
        WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
        assertEquals(0, dto.getY());
    }

    /// Tests for the constructors.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects verifies constructor behaviour
    ///
    @Nested
    @DisplayName("the constructor")
    /* default */ class ConstructorTest {

        @Test
        @DisplayName("default constructor initializes x to 0")
        void defaultConstructorInitializesXToZero() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            assertEquals(0, dto.getX());
        }

        @Test
        @DisplayName("default constructor initializes y to 0")
        void defaultConstructorInitializesYToZero() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            assertEquals(0, dto.getY());
        }

        @Test
        @DisplayName("parameterized constructor sets x correctly")
        void parameterizedConstructorSetsX() {
            int x = 5;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(x, 0);
            assertEquals(x, dto.getX());
        }

        @Test
        @DisplayName("parameterized constructor sets y correctly")
        void parameterizedConstructorSetsY() {
            int y = 7;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, y);
            assertEquals(y, dto.getY());
        }
    }

    /// Tests for the getters and setters.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects verifies getter and setter behaviour
    ///
    @Nested
    @DisplayName("getters and setters")
    /* default */ class GetterSetterTest {

        @Test
        @DisplayName("setX updates the x coordinate")
        void setXUpdatesX() {
            int newX = 10;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            dto.setX(newX);
            assertEquals(newX, dto.getX());
        }

        @Test
        @DisplayName("setY updates the y coordinate")
        void setYUpdatesY() {
            int newY = 3;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            dto.setY(newY);
            assertEquals(newY, dto.getY());
        }
    }

    /// Tests for the equals method.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects verifies equality behaviour
    ///
    @Nested
    @DisplayName("equals()")
    /* default */ class EqualsTest {

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertEquals(dto, dto);
        }

        @Test
        @DisplayName("returns true when x and y are identical")
        void equalsSameCoordinates() {
            int x = 3;
            int y = 4;
            WorldTileDeleteDTO first = new WorldTileDeleteDTO(x, y);
            WorldTileDeleteDTO second = new WorldTileDeleteDTO(x, y);
            assertEquals(first, second);
        }

        @Test
        @DisplayName("returns false when x differs")
        void equalsDifferentX() {
            WorldTileDeleteDTO first = new WorldTileDeleteDTO(1, 4);
            WorldTileDeleteDTO second = new WorldTileDeleteDTO(2, 4);
            assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when y differs")
        void equalsDifferentY() {
            WorldTileDeleteDTO first = new WorldTileDeleteDTO(1, 4);
            WorldTileDeleteDTO second = new WorldTileDeleteDTO(1, 5);
            assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when comparing with a different type")
        void equalsDifferentType() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertNotEquals("string", dto);
        }

        @Test
        @DisplayName("returns false when comparing with null")
        void equalsNull() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertNotEquals(null, dto);
        }
    }

    /// Tests for the hashCode method.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects verifies hash code behaviour
    ///
    @Nested
    @DisplayName("hashCode()")
    /* default */ class HashCodeTest {

        @Test
        @DisplayName("hash code is consistent across calls")
        void hashCodeConsistent() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertEquals(dto.hashCode(), dto.hashCode());
        }

        @Test
        @DisplayName("equal DTOs have the same hash code")
        void equalDTOsSameHashCode() {
            int x = 3;
            int y = 4;
            WorldTileDeleteDTO first = new WorldTileDeleteDTO(x, y);
            WorldTileDeleteDTO second = new WorldTileDeleteDTO(x, y);
            assertEquals(first.hashCode(), second.hashCode());
        }
    }

    /// Tests for the toString method.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects verifies string representation behaviour
    ///
    @Nested
    @DisplayName("toString()")
    /* default */ class ToStringTest {

        @Test
        @DisplayName("contains class name")
        void toStringContainsClassName() {
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertTrue(dto.toString().contains("WorldTileDeleteDTO"));
        }

        @Test
        @DisplayName("contains x coordinate")
        void toStringContainsX() {
            int x = 5;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(x, 0);
            assertTrue(dto.toString().contains("x=" + x));
        }

        @Test
        @DisplayName("contains y coordinate")
        void toStringContainsY() {
            int y = 8;
            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, y);
            assertTrue(dto.toString().contains("y=" + y));
        }
    }
}