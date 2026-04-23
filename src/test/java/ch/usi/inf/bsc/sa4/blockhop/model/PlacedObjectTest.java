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

class PlacedObjectTest{

    /**
     * Provide valid box test data for the PlacedObject(ObjectType, ObjectType) constructor.
     */
    static Stream<Arguments> validBoxContentsProvider(){
        return Stream.of(
            arguments(ObjectType.BOX, ObjectType.NONE),
            arguments(ObjectType.BOX, ObjectType.COIN_BRONZE),
            arguments(ObjectType.BOX, ObjectType.COIN_SILVER),
            arguments(ObjectType.BOX, ObjectType.COIN_GOLD)
        );
    }

    /**
     * Provide invalid box test data for the PlacedObject(ObjectType, ObjectType) constructor.
     */
    static Stream<Arguments> invalidBoxContentsProvider(){
        return Stream.of(
            arguments(ObjectType.BOX, ObjectType.BOX),
            arguments(ObjectType.BOX, ObjectType.KEY),
            arguments(ObjectType.BOX, ObjectType.EXIT),
            arguments(ObjectType.BOX, ObjectType.DECORATION),
            arguments(ObjectType.BOX, ObjectType.ENEMY_SLIME),
            arguments(ObjectType.BOX, ObjectType.ENEMY_SNAIL)
        );
    }

    /**
     * Provide valid non-box test data for the PlacedObject(ObjectType, ObjectType) constructor.
     */
    static Stream<Arguments> validNonBoxObjectsProvider() {
        return Stream.of(
            arguments(ObjectType.KEY, ObjectType.NONE),
            arguments(ObjectType.EXIT, ObjectType.NONE),
            arguments(ObjectType.DECORATION, ObjectType.NONE),
            arguments(ObjectType.ENEMY_SLIME, ObjectType.NONE)
        );
    }

    /**
     * Provide invalid non-box test data for the PlacedObject(ObjectType, ObjectType) constructor.
     */
    static Stream<Arguments> invalidNonBoxObjectsProvider(){
        return Stream.of(
            arguments(ObjectType.KEY, ObjectType.COIN_BRONZE),
            arguments(ObjectType.EXIT, ObjectType.KEY),
            arguments(ObjectType.DECORATION, ObjectType.COIN_GOLD),
            arguments(ObjectType.ENEMY_SLIME, ObjectType.BOX),
            arguments(ObjectType.ENEMY_SNAIL, ObjectType.EXIT)
        );
    }

    @ParameterizedTest(name = "Constructor creates a valid box with content {1}")
    @MethodSource("validBoxContentsProvider")
    @DisplayName("Constructor creates valid boxes with coin content or NONE")
    void constructorCreatesValidBoxes(ObjectType type, ObjectType content){
        final PlacedObject placedObject = new PlacedObject(type, content);

        assertAll(
            () -> assertEquals(type, placedObject.getType(),
                () -> "Constructor didn't store the type correctly"),
            () -> assertEquals(content, placedObject.getContent(),
                () -> "Constructor didn't store the content correctly")
        );
    }

    @ParameterizedTest(name = "Constructor creates a valid non-box object with type={0} and content={1}")
    @MethodSource("validNonBoxObjectsProvider")
    @DisplayName("Constructor creates valid non-box objects")
    void constructorCreatesValidNonBoxObjects(ObjectType type, ObjectType content){
        final PlacedObject placedObject = new PlacedObject(type, content);

        assertAll(
            () -> assertEquals(type, placedObject.getType(),
                () -> "Constructor didn't store the type correctly"),
            () -> assertEquals(content, placedObject.getContent(),
                () -> "Constructor didn't store the content correctly")  
        );
    }

    @ParameterizedTest(name = "Constructor rejects a box with content {1}")
    @MethodSource("invalidBoxContentsProvider")
    @DisplayName("Constructor rejects boxes with invalid content")
    void constructorRejectsBoxesWithInvalidContent(ObjectType type, ObjectType content){
        Executable executable = () -> new PlacedObject(type, content);
        assertThrows(
            IllegalArgumentException.class, 
            executable,
            () -> "Constructor accepted a box with invalid content " + content);
    }

    @ParameterizedTest(name = "Constructor rejects non-box object with type={0} and content={1}")
    @MethodSource("invalidNonBoxObjectsProvider")
    @DisplayName("Constructor rejects non-box objects with non-NONE content")
    void constructorRejectsInvalidNonBoxObjects(ObjectType type, ObjectType content){
        final Executable executable = () -> new PlacedObject(type, content);
        assertThrows(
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

        assertAll(
            () -> assertEquals(original, copy, 
                () -> "Copy constructor should create an equal placed object"
            ),
            () -> assertNotSame(original, copy, 
            () -> "Copy constructor should create a distinct object"
            )
        );
    }

    @Test
    @DisplayName("Getters return the current type and content")
    void gettersReturnCurrentValues(){
        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

        assertAll(
            () -> assertEquals(ObjectType.BOX, placedObject.getType(),
                () -> "getType() didn't return the expected value"),
            () -> assertEquals(ObjectType.COIN_GOLD, placedObject.getContent(),
                () -> "getContent() didn't return the expected value")
        );
    }

    @Test
    @DisplayName("toString() returns the expected string representation")
    void toStringReturnsExpectedRepresentation(){
        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        assertEquals("PlacedObject{type=BOX, content=COIN_GOLD}", placedObject.toString(),
            () -> "toString() didn't return the expected representation");
    }

    @Test
    @DisplayName("equals() returns true for placed objects with the same type and content")
    void equalsReturnsTrueForSameTypeAndContent(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        assertEquals(first, second, 
            () -> "Two placed objects with the same type and content should be equal"
        );
    }

    @Test
    @DisplayName("equals() returns false for placed objects with different type or content")
    void equalsReturnsFalseForDifferentTypeOrContent(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.NONE);
        assertNotEquals(first, second, 
            () -> "Two placed objects with different type or content shouldn't be equal"
        );
    }

    @Test
    @DisplayName("hashCode() returns the same value for equal placed objects")
    void hashCodeIsConsistentWithEquals(){
        final PlacedObject first = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        final PlacedObject second = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        assertEquals(first.hashCode(), second.hashCode(), 
            () -> "Equal placed objects should have the same hash code");
    }
}