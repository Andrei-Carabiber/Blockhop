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
class WorldTileDeleteDTOTest {

    /// Default constructor.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new WorldTileDeleteDTOTest instance
    ///
    WorldTileDeleteDTOTest() {
        // required by SonarQube: each class must declare at least one constructor
    }

    @Test
    @DisplayName("default constructor creates a DTO with x equal to 0")
    void defaultConstructorCreatesWithZeroX() {
        final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
        assertEquals(0, dto.getX());
    }

    @Test
    @DisplayName("default constructor creates a DTO with y equal to 0")
    void defaultConstructorCreatesWithZeroY() {
        final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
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
    class ConstructorTest {

        @Test
        @DisplayName("default constructor initializes x to 0")
        void defaultConstructorInitializesXToZero() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            assertEquals(0, dto.getX());
        }

        @Test
        @DisplayName("default constructor initializes y to 0")
        void defaultConstructorInitializesYToZero() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            assertEquals(0, dto.getY());
        }

        @Test
        @DisplayName("parameterized constructor sets x correctly")
        void parameterizedConstructorSetsX() {
            final int x = 5;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(x, 0);
            assertEquals(x, dto.getX());
        }

        @Test
        @DisplayName("parameterized constructor sets y correctly")
        void parameterizedConstructorSetsY() {
            final int y = 7;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, y);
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
    class GetterSetterTest {

        @Test
        @DisplayName("setX updates the x coordinate")
        void setXUpdatesX() {
            final int newX = 10;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
            dto.setX(newX);
            assertEquals(newX, dto.getX());
        }

        @Test
        @DisplayName("setY updates the y coordinate")
        void setYUpdatesY() {
            final int newY = 3;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO();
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
    class EqualsTest {

        @Test
        @DisplayName("returns true when comparing object to itself")
        void equalsSameObject() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertEquals(dto, dto);
        }

        @Test
        @DisplayName("returns true when x and y are identical")
        void equalsSameCoordinates() {
            final int x = 3;
            final int y = 4;
            final WorldTileDeleteDTO first = new WorldTileDeleteDTO(x, y);
            final WorldTileDeleteDTO second = new WorldTileDeleteDTO(x, y);
            assertEquals(first, second);
        }

        @Test
        @DisplayName("returns false when x differs")
        void equalsDifferentX() {
            final WorldTileDeleteDTO first = new WorldTileDeleteDTO(1, 4);
            final WorldTileDeleteDTO second = new WorldTileDeleteDTO(2, 4);
            assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when y differs")
        void equalsDifferentY() {
            final WorldTileDeleteDTO first = new WorldTileDeleteDTO(1, 4);
            final WorldTileDeleteDTO second = new WorldTileDeleteDTO(1, 5);
            assertNotEquals(first, second);
        }

        @Test
        @DisplayName("returns false when comparing with a different type")
        void equalsDifferentType() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertNotEquals("string", dto);
        }

        @Test
        @DisplayName("returns false when comparing with null")
        void equalsNull() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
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
    class HashCodeTest {

        @Test
        @DisplayName("hash code is consistent across calls")
        void hashCodeConsistent() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertEquals(dto.hashCode(), dto.hashCode());
        }

        @Test
        @DisplayName("equal DTOs have the same hash code")
        void equalDTOsSameHashCode() {
            final int x = 3;
            final int y = 4;
            final WorldTileDeleteDTO first = new WorldTileDeleteDTO(x, y);
            final WorldTileDeleteDTO second = new WorldTileDeleteDTO(x, y);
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
    class ToStringTest {

        @Test
        @DisplayName("string representation includes class name")
        void stringRepresentationIncludesClassName() {
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(1, 2);
            assertTrue(dto.toString().contains("WorldTileDeleteDTO"));
        }

        @Test
        @DisplayName("string representation includes x coordinate")
        void stringRepresentationIncludesX() {
            final int x = 5;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(x, 0);
            assertTrue(dto.toString().contains("x=" + x));
        }

        @Test
        @DisplayName("string representation includes y coordinate")
        void stringRepresentationIncludesY() {
            final int y = 8;
            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, y);
            assertTrue(dto.toString().contains("y=" + y));
        }
    }
}
