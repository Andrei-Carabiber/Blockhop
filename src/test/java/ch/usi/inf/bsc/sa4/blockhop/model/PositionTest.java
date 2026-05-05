package ch.usi.inf.bsc.sa4.blockhop.model;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

///
/// Tests for the Position class.
///
@DisplayName("In the Position class")
class PositionTest { /* default */

    ///
    /// Provider for the validPositions test.
    ///
    private static Stream<Arguments> validPositionsProvider(){
        return Stream.of(
            Arguments.arguments(0, 0),
            Arguments.arguments(1, 2),
            Arguments.arguments(10, 20)
        );
    }

    ///
    /// Provider for the invalidPositions test.
    ///
    private static Stream<Arguments> invalidPositionsProvider(){
        return Stream.of(
            Arguments.arguments(-1, 0),
            Arguments.arguments(0, -1),
            Arguments.arguments(-1, -1)
        );
    }

    @Test
    @DisplayName("Default constructor creates a position at coordinates (0, 0)")
    void defaultConstructorCreatesOriginalPosition(){
        final Position position = new Position();

        Assertions.assertAll(
            () -> Assertions.assertEquals(0, position.getX(), () -> "Default constructor didn't set x to 0"),
            () -> Assertions.assertEquals(0, position.getY(), () -> "Default constructor didn't set y to 0")    
        );
    }

    @ParameterizedTest(name = "Constructor creates a position with x={0} and y={1}")
    @MethodSource("validPositionsProvider")
    @DisplayName("Parameterized constructor creates a valid position")
    void parameterizedConstructorCreatesValidPosition(int x, int y){
        final Position position = new Position(x, y);

        Assertions.assertAll(
            () -> Assertions.assertEquals(x, position.getX(), () -> "Constructor didn't set x correctly"),
            () -> Assertions.assertEquals(y, position.getY(), () -> "Constructor didn't set y correctly")
        );
    }
     
    @ParameterizedTest(name = "Constructor doesn't create a position with x={0} and y={1}")
    @MethodSource("invalidPositionsProvider")
    @DisplayName("Constructor doesn't create a position with negative coordinates")
    void constructorDoesNotCreatePositionWithNegativeCoordinates(int x, int y){
        final Executable executable = () -> {
            Position _ = new Position(x, y);
        };

        Assertions.assertThrows(
            IllegalArgumentException.class,
            executable,
            () -> "Constructor accepted invalid coordinates x=" + x + ", y=" + y);
    }

    @Test
    @DisplayName("Copy constructor creates an equal but distinct position")
    void copyConstructorCreatesEqualButDistinctPosition(){
        final Position original = new Position(3, 5);
        final Position copy = new Position(original);

        Assertions.assertAll(
            () -> Assertions.assertEquals(original, copy, 
                () -> "Copy constructor should create an equal position"
            ),
            () -> Assertions.assertNotSame(original, copy, 
                () -> "Copy constructor should create a distinct object"
            )
        );
    }

    @Test
    @DisplayName("Getters return the current coordinates")
    void gettersReturnCurrentCoordinates(){
        final Position position = new Position(3, 5);

        Assertions.assertAll(
            () -> Assertions.assertEquals(3, position.getX(), () -> "getX() didn't return the expected value"),
            () -> Assertions.assertEquals(5, position.getY(), () -> "getY() didn't return the expected value")
        );
    }

    @Test
    @DisplayName("toString() returns the expected string representation")
    void toStringReturnsExpectedRepresentation(){
        final Position position = new Position(3, 5);
        Assertions.assertEquals("Position{x=3, y=5}", position.toString(),
        () -> "toString() didn't return the expected representation");
    }
    
    @Test
    @DisplayName("equals() returns true for positions with the same coordinates")
    void equalsReturnsTrueForSameCoordinates(){
        final Position first = new Position(3, 5);
        final Position second = new Position(3, 5);
        Assertions.assertEquals(first, second, 
            () -> "Two positions with the same coordinates should be equal"
        );
    }

    @Test
    @DisplayName("equals() returns false for positions with different coordinates")
    void equalsReturnsFalseForDifferentCoordinates(){
        final Position first = new Position(3, 5);
        final Position second = new Position(5, 3);
        Assertions.assertNotEquals(first, second, 
            () -> "Two positions with different coordinates shouldn't be equal"
        );
    }

    @Test
    @DisplayName("hashCode() returns the same value for equal positions")
    void hashCodeIsConsistentWithEquals(){
        final Position first = new Position(3, 5);
        final Position second = new Position(3, 5);
        Assertions.assertEquals(first.hashCode(), second.hashCode(), 
            () -> "Equal positions should have the same hash code");
    }

    @Test
    @DisplayName("equals() returns false when compared to null")
    void equalsReturnsFalseForNull() {
        final Position position = new Position(3, 5);
        Assertions.assertNotEquals(null, position);
    }

    @Test
    @DisplayName("equals() returns false when compared to a different type")
    void equalsReturnsFalseForDifferentType() {
        final Position position = new Position(3, 5);
        Assertions.assertNotEquals("not a position", position);
    }

    @Test
    @DisplayName("equals() returns false when x is equal but y differs")
    void equalsReturnsFalseWhenOnlyXMatches() {
        final Position first = new Position(3, 5);
        final Position second = new Position(3, 9);
        Assertions.assertNotEquals(first, second);
    }
}
