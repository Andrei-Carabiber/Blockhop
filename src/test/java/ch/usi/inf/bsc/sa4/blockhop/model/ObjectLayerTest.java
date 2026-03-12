package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.core.parameters.P;

import java.lang.reflect.Executable;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the ObjectLayer class")
public class ObjectLayerTest {

    @Test
    @DisplayName("method ObjectLayer() should work as expected")
    public void testObjectLayerEmptyConstructor() {
        ObjectLayer objectLayer = new ObjectLayer();

        assertNotNull(objectLayer);
        assertTrue(objectLayer.getObjects().isEmpty());
    }

    public static Stream<Arguments> objectLayerConstructorTestProvider() {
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

    @ParameterizedTest(name = "the map should contain the two pairs: " +
            "<position = {0}, placedObject = {2}> and <position2 = {1}, placedObject2 = {3}>")
    @MethodSource("objectLayerConstructorTestProvider")
    public void testObjectLayerConstructor(Position position, Position position2, PlacedObject placedObject, PlacedObject placedObject2) {

        Map<Position, PlacedObject> objects = new HashMap<>();
        objects.put(position, placedObject);
        objects.put(position2, placedObject2);

        ObjectLayer objectLayer = new ObjectLayer(objects);

        assertNotNull(objectLayer);
        assertFalse(objectLayer.getObjects().isEmpty());
        assertEquals(objects, objectLayer.getObjects());
        assertEquals(placedObject, objectLayer.getObjects().get(position));
        assertEquals(placedObject2, objectLayer.getObjects().get(position2));
    }

    @Test
    @DisplayName("getObjects() should work as expected")
    public void testObjectLayerObjectsGetter() {
        Map<Position, PlacedObject> objects = Map.of(
                new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                new Position(1,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD));
        ObjectLayer objectLayer = new ObjectLayer(objects);

        assertNotNull(objectLayer);
        assertEquals(objects, objectLayer.getObjects());
    }

    @Test
    @DisplayName("getObjects() should return an unmodifiable map.")
    public void testObjectLayerGetObjectsUnmodifiable() {
        ObjectLayer objectLayer = new ObjectLayer(Map.of());
        Map<Position, PlacedObject> objects = objectLayer.getObjects();

        assertThrows(UnsupportedOperationException.class, () -> objects.put(new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

    }

    public static Stream<Arguments> objectLayerObjectGetterTestProvider() {
        return Stream.of(
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )), new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)),
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )), new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))
        );
    }

    @ParameterizedTest(name = "calling getObjectAt(final Position {1}) on {0} should return {2}.")
    @MethodSource("objectLayerObjectGetterTestProvider")
    public void testObjectLayerObjectGetter(ObjectLayer objectLayer, Position position, PlacedObject expectedResult) {
        PlacedObject result = objectLayer.getObjectAt(position);
        assertEquals(expectedResult, result);
    }

    public static Stream<Arguments> objectLayerObjectGetterInvalidTestProvider() {
        return Stream.of(
                Arguments.of(new ObjectLayer(Map.of()), new Position(1, 1)),
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )), new Position(4,4))
        );
    }

    @ParameterizedTest(name = "calling getObjectAt(final Position {1}) on {0} should throw an IllegalArgumentException.")
    @MethodSource("objectLayerObjectGetterInvalidTestProvider")
    public void testObjectLayerObjectGetterInvalidPosition(ObjectLayer objectLayer, Position position) {
        assertThrows(IllegalArgumentException.class, () -> objectLayer.getObjectAt(position));
    }

    public static Stream<Arguments> objectsLayerSetterTestProvider() {
        return Stream.of(
                Arguments.of(Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                    new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )),
                Arguments.of(Map.of(
                    new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )),
                Arguments.of(Map.of())
        );
    }

    @ParameterizedTest(name = "the map should contain the 'objects' parameter pairs:" +
            " {0}")
    @MethodSource("objectsLayerSetterTestProvider")

    public void testSetterObjects(Map<Position, PlacedObject> objects) {
        ObjectLayer objectLayer = new ObjectLayer();
        objectLayer.setObjects(objects);

        assertNotNull(objectLayer.getObjects());
        assertEquals(objects, objectLayer.getObjects());
    }

    public static Stream<Arguments> objectsLayerObjectSetterTestProvider() {
        return Stream.of(
                Arguments.of(new ObjectLayer(Map.of()),
                        new Position[]{new Position(1, 1), new Position(0, 0)},
                        new PlacedObject[]{new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)}
                ),
                Arguments.of(new ObjectLayer(Map.of()),
                        new Position[]{},
                        new PlacedObject[]{}
                        )
        );
    }

    @ParameterizedTest(name = "the ObjectLayer {0} should contain the Position objects {1} mapped with " +
            "the PlacedObject {2} respectively.")
    @MethodSource("objectsLayerObjectSetterTestProvider")
    public void testObjectSetter(ObjectLayer  objectLayer, Position[] positions, PlacedObject[] placedObjects) {
        for (int i = 0; i < positions.length; i++) {
            objectLayer.addObject(positions[i], placedObjects[i]);
        }

        for (int i = 0; i < placedObjects.length; i++) {
            assertNotNull(objectLayer.getObjectAt(positions[i]));
            assertEquals(placedObjects[i], objectLayer.getObjectAt(positions[i]));
        }
    }

    public static Stream<Arguments> objectsLayerObjectRemoveTestProvider() {
        return Stream.of(
                Arguments.of(new ObjectLayer(Map.of(
                      new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                      new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                )),
                        new Position(0,0)),
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )),
                        new Position(1,1))
        );
    }

    @ParameterizedTest(name = "the objectLayer {0} should not contain the PlacedObject mapped with the Position {1}.")
    @MethodSource("objectsLayerObjectRemoveTestProvider")
    public void objectsLayerObjectRemove(ObjectLayer objectLayer, Position pos) {
        objectLayer.removeObject(pos);
        assertTrue(!objectLayer.getObjects().containsKey(pos));
    }

    public static Stream<Arguments> objectsLayerObjectRemoveInvalidTestProvider() {
        return Stream.of(
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                )),
                        new Position(2,0)),
                Arguments.of(new ObjectLayer(Map.of(
                        new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )),
                        new Position(3,1))
        );
    }

    @ParameterizedTest(name = "calling removeObject(Position {1}) on {0} should throw an IllegalArgumentException.")
    @MethodSource("objectsLayerObjectRemoveInvalidTestProvider")
    public void testObjectRemoveInvalid(ObjectLayer objectLayer, Position pos) {
        assertThrows(IllegalArgumentException.class, () -> objectLayer.removeObject(pos));
    }

    public static Stream<Arguments> objectsLayerEqualsTestProvider() {
        ObjectLayer objectLayer = new ObjectLayer();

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
    @MethodSource("objectsLayerEqualsTestProvider")
    public void testObjectLayerEquals(ObjectLayer objectLayer, Object object, boolean expected) {
        assertEquals(expected, objectLayer.equals(object));
    }


    @Test
    @DisplayName("method toString() should work as expected")
    public void testObjectLayerToString() {
        ObjectLayer objectLayer = new ObjectLayer(Map.of(
                new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                new Position(1,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
        ));

        String result = objectLayer.toString();

        assertTrue(result.startsWith("ObjectLayer{objects="));
        assertTrue(result.contains("Position{x=1, y=1}=PlacedObject{type=BOX, content=COIN_SILVER}"));
        assertTrue(result.contains("Position{x=1, y=2}=PlacedObject{type=BOX, content=COIN_GOLD}"));
    }

    @Test
    @DisplayName("hashCode() should work as expected.")
    public void testObjectLayerHashCode() {
        Map<Position, PlacedObject> objects = Map.of(
                new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                new Position(2,1), new PlacedObject(ObjectType.COIN_GOLD, ObjectType.NONE)
        );

        ObjectLayer objectLayer = new ObjectLayer(objects);
        ObjectLayer objectLayer2 = new ObjectLayer(objects);

        assertTrue(objectLayer.equals(objectLayer2));
        assertEquals(objectLayer.hashCode(), objectLayer2.hashCode());
    }
}