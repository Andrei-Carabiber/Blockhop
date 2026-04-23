package ch.usi.inf.bsc.sa4.blockhop.model;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/**
 * Test class for the Position model class.
 */
class PositionTest { /* default */
    static Stream<Arguments> validPositionsProvider(){ /* default */
        return Stream.of(
            arguments(0, 0),
            arguments(1, 2),
            arguments(10, 20)
        );
    }

    static Stream<Arguments> invalidPositionsProvider(){ /* default */
        return Stream.of(
            arguments(-1, 0),
            arguments(0, -1),
            arguments(-1, -1)
        );
    }

    @Test
    @DisplayName("Default constructor creates a position at coordinates (0, 0)")
    void defaultConstructorCreatesOriginalPosition(){
        final Position position = new Position();

        assertAll(
            () -> assertEquals(0, position.getX(), () -> "Default constructor didn't set x to 0"),
            () -> assertEquals(0, position.getY(), () -> "Default constructor didn't set y to 0")    
        );
    }

    @ParameterizedTest(name = "Constructor creates a position with x={0} and y={1}")
    @MethodSource("validPositionsProvider")
    @DisplayName("Parameterized constructor creates a valid position")
    void parameterizedConstructorCreatesValidPosition(int x, int y){
        final Position position = new Position(x, y);

        assertAll(
            () -> assertEquals(x, position.getX(), () -> "Constructor didn't set x correctly"),
            () -> assertEquals(y, position.getY(), () -> "Constructor didn't set y correctly")
        );
    }
     
    @ParameterizedTest(name = "Constructor doesn't create a position with x={0} and y={1}")
    @MethodSource("invalidPositionsProvider")
    @DisplayName("Constructor doesn't create a position with negative coordinates")
    void constructorDoesNotCreatePositionWithNegativeCoordinates(int x, int y){
        final Executable executable = () -> new Position(x, y);

        assertThrows(
            IllegalArgumentException.class,
            executable,
            () -> "Constructor accepted invalid coordinates x=" + x + ", y=" + y);
    }

    @Test
    @DisplayName("Copy constructor creates an equal but distinct position")
    void copyConstructorCreatesEqualButDistinctPosition(){
        final Position original = new Position(3, 5);
        final Position copy = new Position(original);

        assertAll(
            () -> assertEquals(original, copy, 
                () -> "Copy constructor should create an equal position"
            ),
            () -> assertNotSame(original, copy, 
                () -> "Copy constructor should create a distinct object"
            )
        );
    }

    @Test
    @DisplayName("Getters return the current coordinates")
    void gettersReturnCurrentCoordinates(){
        final Position position = new Position(3, 5);

        assertAll(
            () -> assertEquals(3, position.getX(), () -> "getX() didn't return the expected value"),
            () -> assertEquals(5, position.getY(), () -> "getY() didn't return the expected value")
        );
    }

    @Test
    @DisplayName("toString() returns the expected string representation")
    void toStringReturnsExpectedRepresentation(){
        final Position position = new Position(3, 5);
        assertEquals("Position{x=3, y=5}", position.toString(),
        () -> "toString() didn't return the expected representation");
    }
    
    @Test
    @DisplayName("equals() returns true for positions with the same coordinates")
    void equalsReturnsTrueForSameCoordinates(){
        final Position first = new Position(3, 5);
        final Position second = new Position(3, 5);
        assertEquals(first, second, 
            () -> "Two positions with the same coordinates should be equal"
        );
    }

    @Test
    @DisplayName("equals() returns false for positions with different coordinates")
    void equalsReturnsFalseForDifferentCoordinates(){
        final Position first = new Position(3, 5);
        final Position second = new Position(5, 3);
        assertNotEquals(first, second, 
            () -> "Two positions with different coordinates shouldn't be equal"
        );
    }

    @Test
    @DisplayName("hashCode() returns the same value for equal positions")
    void hashCodeIsConsistentWithEquals(){
        final Position first = new Position(3, 5);
        final Position second = new Position(3, 5);
        assertEquals(first.hashCode(), second.hashCode(), 
            () -> "Equal positions should have the same hash code");
    }
}
