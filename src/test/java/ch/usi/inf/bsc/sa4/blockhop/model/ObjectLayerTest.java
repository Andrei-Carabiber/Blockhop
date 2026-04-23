package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the ObjectLayer model class.
 */
@DisplayName("In the ObjectLayer class")
class ObjectLayerTest { /* default */

    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        // This test ensures the class is not considered to have zero tests
        assertNotNull(new Object(), "Mock test to prevent 0 tests warning");
    }

    /**
     * Test class for the ObjectLayer constructors.
     */
    @Nested
    @DisplayName("the constructors:")
    class Constructor { /* default */

        @Test
        @DisplayName("method ObjectLayer() should work as expected")
        void testObjectLayerEmpty() {
            ObjectLayer objectLayer = new ObjectLayer();

            assertTrue(objectLayer.getObjects().isEmpty());
        }

        /**
         * Provide test data for the ObjectLayer(Map<Position, 
         * PlacedObject> objects) constructor
         */
        static Stream<Arguments> mapConstructorTestProvider() { /* default */
            return Stream.of(
                    Arguments.of(new Position(0,0),
                            new Position(1,0),
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new PlacedObject(ObjectType.COIN_BRONZE, ObjectType.NONE)),
                    Arguments.of(new Position(1,1),
                            new Position(2,0),
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)),
                    Arguments.of(new Position(1,1),
                            new Position(0,0),
                            new PlacedObject(ObjectType.COIN_BRONZE, ObjectType.NONE),
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))
                            );
        }

        @ParameterizedTest(name = "this.objects should contain the two pairs: " +
                "<position = {0}, placedObject = {2}> and <position = {1}, placedObject = {3}>")
        @MethodSource("mapConstructorTestProvider")
        void testObjectLayerMap(final Position position, final Position position2, final PlacedObject placedObject, final PlacedObject placedObject2) {

            final Map<Position, PlacedObject> objects = new ConcurrentHashMap<>();
            objects.put(position, placedObject);
            objects.put(position2, placedObject2);

            final ObjectLayer objectLayer = new ObjectLayer(objects);

            assertAll(
                () -> assertFalse(objectLayer.getObjects().isEmpty()),
                () -> assertEquals(objects, objectLayer.getObjects()),
                () -> assertEquals(placedObject, objectLayer.getObjects().get(position)),
                () -> assertEquals(placedObject2, objectLayer.getObjects().get(position2))
            );
        }

        @Test
        @DisplayName("copy constructor creates a deep copy of the object layer")
        void testCopyConstructorCreatesDeepCopy(){
            final Position position = new Position(1, 1);
            final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
            final ObjectLayer original = new ObjectLayer(Map.of(position, placedObject));
            final ObjectLayer copy = new ObjectLayer(original);

            final Map<Position, PlacedObject> originalObjects = original.getObjects();
            final Map<Position, PlacedObject> copiedObjects = copy.getObjects();

            final Position originalPosition = originalObjects.keySet().iterator().next();
            final Position copiedPosition = copiedObjects.keySet().iterator().next();

            final PlacedObject originalPlacedObject = originalObjects.values().iterator().next();
            final PlacedObject copiedPlacedObject = copiedObjects.values().iterator().next();

            assertAll(
                () -> assertEquals(original, copy),
                () -> assertNotSame(original, copy),
    
                () -> assertEquals(originalObjects, copiedObjects),
                () -> assertNotSame(originalObjects, copiedObjects),
    
                () -> assertEquals(originalPosition, copiedPosition),
                () -> assertNotSame(originalPosition, copiedPosition),
                
                () -> assertEquals(originalPlacedObject, copiedPlacedObject),
                () -> assertNotSame(originalPlacedObject, copiedPlacedObject)
            );
        }
    }

    /**
     * Test class for the ObjectLayer getters.
     */
    @Nested
    @DisplayName("the getters:")
    class Getters { /* default */

        @Test
        @DisplayName("method getObjects() should work as expected")
        void testGetObjects() {
            final Map<Position, PlacedObject> objects = new ConcurrentHashMap<>();
            objects.put(new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.NONE));
            objects.put(new Position(0,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE));

            final ObjectLayer objectLayer = new ObjectLayer(objects);

            final Map<Position, PlacedObject> gotObjects = objectLayer.getObjects();
            
            assertAll(
                () -> assertEquals(objects, gotObjects),
                () -> {
                    objects.clear();
                    assertFalse(objectLayer.getObjects().isEmpty());
                }
            );

        }

        @Test
        @DisplayName("getObjects() returns a deep copy of the objects map")
        void testGetObjectsReturnsDeepCopy(){
            final Position position = new Position(1, 1);
            final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            final Map<Position, PlacedObject> objects = Map.of(position, placedObject);
            final ObjectLayer objectLayer = new ObjectLayer(objects);
            final Map<Position, PlacedObject> result = objectLayer.getObjects();
            final Position copiedPosition = result.keySet().iterator().next();
            final PlacedObject copiedPlacedObject = result.values().iterator().next();
            
            assertAll(
                () -> assertEquals(objects, result),
                () -> assertNotSame(objects, result),
                () -> assertEquals(position, copiedPosition),
                () -> assertNotSame(position, copiedPosition),
                () -> assertEquals(placedObject, copiedPlacedObject),
                () -> assertNotSame(placedObject, copiedPlacedObject)
            );
        }

        /**
         * Provide test data for the getObjectAt() method.
         */
        static Stream<Arguments> getObjectAtTestProvider() { /* default */
            return Stream.of(
                Arguments.of(
                    new ObjectLayer(Map.of(
                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    )),
                    new Position(1, 1),
                    new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )
            );
        }

        @ParameterizedTest(name = "getObjectAt(Position {1}) should return {2}")
        @MethodSource("getObjectAtTestProvider")
        void testGetObjectAt(final ObjectLayer objectLayer, final Position position, final PlacedObject expectedResult) {
            final PlacedObject result = objectLayer.getObjectAt(position);
            assertEquals(expectedResult, result);
        }

        @Test
        @DisplayName("getObjectAt() returns an equal but distinct placed object")
        void testGetObjectAtReturnsCopy() {
            final Position position = new Position(1, 1);
            final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
            final ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));

            final PlacedObject result = objectLayer.getObjectAt(position);

            assertAll(
                () -> assertEquals(originalObject, result),
                () -> assertNotSame(originalObject, result)
            );
        }

        /**
         * Provide test data for the testGetObjectAtInvalidPosition test.
         */
        static Stream<Arguments> getObjectAtInvalidProvider() { /* default */
            return Stream.of(
                Arguments.of(new ObjectLayer(Map.of()), new Position(1, 1)),
                Arguments.of(
                    new ObjectLayer(Map.of(
                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )),
                    new Position(4, 4)
                )
            );
        }

        @ParameterizedTest(name = "getObjectAt(Position {1}) should throw an NoSuchElementException")
        @MethodSource("getObjectAtInvalidProvider")
        void testGetObjectAtInvalidPosition(final ObjectLayer objectLayer, final Position position) {
            assertThrows(NoSuchElementException.class, () -> objectLayer.getObjectAt(position));
        }
    }

    /**
     * Test class for the ObjectLayer overridden methods.
     */
    @Nested
    @DisplayName("the overridden methods:")
    class ObjectLayerOverriddenMethods { /* default */

        /**
         * Provide test data for the equals() method.
         */
        static Stream<Arguments> equalsTestProvider() { /* default */
            final ObjectLayer objectLayer = new ObjectLayer();

            return Stream.of(
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                    )), new ObjectLayer(Map.of(
                            new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                    )), true),
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                    )), new ObjectLayer(Map.of(
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )), true),
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                    )), new ObjectLayer(Map.of(
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    )), false),
                    Arguments.of(objectLayer, objectLayer, true),
                    Arguments.of(objectLayer, "This is not equal.", false)
            );
        }

        @ParameterizedTest(name = "calling equals(Object {1}) on {0} should return {2}")
        @MethodSource("equalsTestProvider")
        void testEquals(final ObjectLayer objectLayer, final Object object, final boolean expected) {
            assertEquals(expected, objectLayer.equals(object));
        }


        @Test
        @DisplayName("method toString() should work as expected")
        void testToString() {
            final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(1,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
            ));

            final String result = objectLayer.toString();

            assertAll(
                () -> assertTrue(result.startsWith("ObjectLayer{objects=")),
                () ->  assertTrue(result.contains("Position{x=1, y=1}=PlacedObject{type=BOX, content=COIN_SILVER}")),
                () ->  assertTrue(result.contains("Position{x=1, y=2}=PlacedObject{type=BOX, content=COIN_GOLD}"))
            );
        }

        @Test
        @DisplayName("hashCode() should work as expected.")
        void testHashCode() {
            final Map<Position, PlacedObject> objects = Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(2,1), new PlacedObject(ObjectType.COIN_GOLD, ObjectType.NONE)
            );

            final ObjectLayer objectLayer = new ObjectLayer(objects);
            final ObjectLayer objectLayer2 = new ObjectLayer(objects);

            assertAll(
                () -> assertEquals(objectLayer, objectLayer2),
                () -> assertEquals(objectLayer.hashCode(), objectLayer2.hashCode())
            );
        }
    }
}