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
///Tests for the PlacedObject class.
///
@DisplayName("In the PlacedObject class")
class PlacedObjectTest{ /* default */

    ///
    /// Provide valid box test data for the
    /// PlacedObject(ObjectType, ObjectType) constructor.
    ///
    private static Stream<Arguments> validContentsProvider(){
        return Stream.of(
            // Valid box contents
            Arguments.arguments(ObjectType.BOX, ObjectType.NONE),
            Arguments.arguments(ObjectType.BOX, ObjectType.COIN_BRONZE),
            Arguments.arguments(ObjectType.BOX, ObjectType.COIN_SILVER),
            Arguments.arguments(ObjectType.BOX, ObjectType.COIN_GOLD),

            // Valid non-box contents
            Arguments.arguments(ObjectType.KEY, ObjectType.NONE),
            Arguments.arguments(ObjectType.EXIT, ObjectType.NONE),
            Arguments.arguments(ObjectType.DECORATION, ObjectType.NONE),
            Arguments.arguments(ObjectType.ENEMY_SLIME, ObjectType.NONE)
        );
    }

    ///
    /// Provide invalid box test data for the
    /// PlacedObject(ObjectType, ObjectType) constructor.
    ///
    private static Stream<Arguments> invalidBoxContentsProvider(){
        return Stream.of(
            Arguments.arguments(ObjectType.BOX, ObjectType.BOX),
            Arguments.arguments(ObjectType.BOX, ObjectType.KEY),
            Arguments.arguments(ObjectType.BOX, ObjectType.EXIT),
            Arguments.arguments(ObjectType.BOX, ObjectType.DECORATION),
            Arguments.arguments(ObjectType.BOX, ObjectType.ENEMY_SLIME),
            Arguments.arguments(ObjectType.BOX, ObjectType.ENEMY_SNAIL)
        );
    }

    ///
     /// Provide invalid non-box test data for the
     /// PlacedObject(ObjectType, ObjectType) constructor.
     ///
    private static Stream<Arguments> invalidNonBoxObjectsProvider(){
        return Stream.of(
            Arguments.arguments(ObjectType.KEY, ObjectType.COIN_BRONZE),
            Arguments.arguments(ObjectType.EXIT, ObjectType.KEY),
            Arguments.arguments(ObjectType.DECORATION, ObjectType.COIN_GOLD),
            Arguments.arguments(ObjectType.ENEMY_SLIME, ObjectType.BOX),
            Arguments.arguments(ObjectType.ENEMY_SNAIL, ObjectType.EXIT)
        );
    }

    @ParameterizedTest(name = "Constructor creates a (in)valid box with type={0} and content={1}")
    @MethodSource("validContentsProvider")
    void constructorCreatesValidBoxes(ObjectType type, ObjectType content){
        final PlacedObject placedObject = new PlacedObject(type, content);

        Assertions.assertAll(
            () -> Assertions.assertEquals(type, placedObject.getType(),
                () -> "Constructor didn't store the type correctly"),
            () -> Assertions.assertEquals(content, placedObject.getContent(),
                () -> "Constructor didn't store the content correctly")
        );
    }

    @ParameterizedTest(name = "Constructor rejects a box with content {1}")
    @MethodSource("invalidBoxContentsProvider")
    @DisplayName("Constructor rejects boxes with invalid content")
    void constructorRejectsBoxesWithInvalidContent(ObjectType type, ObjectType content){
        final Executable executable = () -> {
            PlacedObject _ = new PlacedObject(type, content);
        };

        Assertions.assertThrows(
            IllegalArgumentException.class, 
            executable,
            () -> "Constructor accepted a box with invalid content " + content);
    }

    @ParameterizedTest(name = "Constructor rejects non-box object with type={0} and content={1}")
    @MethodSource("invalidNonBoxObjectsProvider")
    @DisplayName("Constructor rejects non-box objects with non-NONE content")
    void constructorRejectsInvalidNonBoxObjects(ObjectType type, ObjectType content){
        final Executable executable = () -> {
            PlacedObject _ = new PlacedObject(type, content);
        };

        Assertions.assertThrows(
            IllegalArgumentException.class,
            executable,
            () -> "Constructor accepted a non-box object with invalid content " + content
        );
    }

    @Test
    @DisplayName("Copy constructor creates an equal but distinct placed object")
    void copyConstructorCreatesEqualButDistinctPlacedObject(){
        final PlacedObject original = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject copy = new PlacedObject(original);

        Assertions.assertAll(
            () -> Assertions.assertEquals(original, copy, 
                () -> "Copy constructor should create an equal placed object"
            ),
            () -> Assertions.assertNotSame(original, copy, 
            () -> "Copy constructor should create a distinct object"
            )
        );
    }

    @Test
    @DisplayName("Getters return the current type and content")
    void gettersReturnCurrentValues(){
        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

        Assertions.assertAll(
            () -> Assertions.assertEquals(ObjectType.BOX, placedObject.getType(),
                () -> "getType() didn't return the expected value"),
            () -> Assertions.assertEquals(ObjectType.COIN_GOLD, placedObject.getContent(),
                () -> "getContent() didn't return the expected value")
        );
    }

    @Test
    @DisplayName("toString() returns the expected string representation")
    void toStringReturnsExpectedRepresentation(){
        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        Assertions.assertEquals("PlacedObject{type=BOX, content=COIN_GOLD}", placedObject.toString(),
            () -> "toString() didn't return the expected representation");
    }

    @Test
    @DisplayName("equals() returns true for placed objects with the same type and content")
    void equalsReturnsTrueForSameTypeAndContent(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        Assertions.assertEquals(first, second, 
            () -> "Two placed objects with the same type and content should be equal"
        );
    }

    @Test
    @DisplayName("equals() returns false for placed objects with different type or content")
    void equalsReturnsFalseForDifferentTypeOrContent(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.NONE);
        Assertions.assertNotEquals(first, second, 
            () -> "Two placed objects with different type or content shouldn't be equal"
        );
    }

    @Test
    @DisplayName("hashCode() returns the same value for equal placed objects")
    void hashCodeIsConsistentWithEquals(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        Assertions.assertEquals(first.hashCode(), second.hashCode(), 
            () -> "Equal placed objects should have the same hash code");
    }
}