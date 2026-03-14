package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the ObjectLayerService class")
public class ObjectLayerServiceTest {

    public static Stream<Arguments> objectLayerValidateCoordinatesTestProvider() {
        return Stream.of(
            Arguments.of(new Position(0, 0), true),
            Arguments.of(new Position(255, 13), true),
            Arguments.of(new Position(256, 0), false),
            Arguments.of(new Position(0, 14), false),
            Arguments.of(new Position(256, 14), false)
        );
    }

    @ParameterizedTest(name = "validateCoordinates(Position {0}) should return {1}")
    @MethodSource("objectLayerValidateCoordinatesTestProvider")
    public void testValidateCoordinates(Position position, boolean expected) {
        ObjectLayerService service = new ObjectLayerService();

        assertEquals(expected, service.validateCoordinates(position));
    }

    public static Stream<Arguments> objectLayerExistsObjectAtTestProvider() {
        return Stream.of(
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                )),
                new Position(1, 1),
                true
            ),
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                )),
                new Position(3, 3),
                false
            ),
            Arguments.of(
                new ObjectLayer(Map.of()),
                new Position(0, 0),
                false
            )
        );
    }

    @ParameterizedTest(name = "existsObjectAt(ObjectLayer, Position {1}) should return {2}")
    @MethodSource("objectLayerExistsObjectAtTestProvider")
    public void testExistsObjectAt(ObjectLayer objectLayer, Position position, boolean expected) {
        ObjectLayerService service = new ObjectLayerService();

        assertEquals(expected, service.existsObjectAt(objectLayer, position));
    }

    public static Stream<Arguments> objectLayerObjectGetterTestProvider() {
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

    @ParameterizedTest(name = "getObjectAt(ObjectLayer, Position {1}) should return {2}")
    @MethodSource("objectLayerObjectGetterTestProvider")
    public void testGetObjectAt(ObjectLayer objectLayer, Position position, PlacedObject expectedResult) {
        ObjectLayerService service = new ObjectLayerService();

        PlacedObject result = service.getObjectAt(objectLayer, position);
        assertEquals(expectedResult, result);
    }

    @Test
    @DisplayName("getObjectAt() returns an equal but distinct placed object")
    public void testGetObjectAtReturnsCopy() {
        ObjectLayerService service = new ObjectLayerService();
        Position position = new Position(1, 1);
        PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
        ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));

        PlacedObject result = service.getObjectAt(objectLayer, position);

        assertEquals(originalObject, result);
        assertNotSame(originalObject, result);
    }

    public static Stream<Arguments> objectLayerObjectGetterInvalidTestProvider() {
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

    @ParameterizedTest(name = "getObjectAt(ObjectLayer, Position {1}) should throw an IllegalArgumentException")
    @MethodSource("objectLayerObjectGetterInvalidTestProvider")
    public void testGetObjectAtInvalidPosition(ObjectLayer objectLayer, Position position) {
        ObjectLayerService service = new ObjectLayerService();

        assertThrows(IllegalArgumentException.class, () -> service.getObjectAt(objectLayer, position));
    }

    @Test
    @DisplayName("addObject() should return a layer containing the new object")
    public void testAddObject() {
        ObjectLayerService service = new ObjectLayerService();
        ObjectLayer objectLayer = new ObjectLayer();
        Position position = new Position(1, 1);
        PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

        ObjectLayer updatedLayer = service.addObject(objectLayer, position, placedObject);

        assertTrue(service.existsObjectAt(updatedLayer, position));
        assertEquals(placedObject, service.getObjectAt(updatedLayer, position));
    }

    @Test
    @DisplayName("removeObject() should return a layer without the removed object")
    public void testRemoveObject() {
        ObjectLayerService service = new ObjectLayerService();
        Position position = new Position(1, 1);
        ObjectLayer objectLayer = new ObjectLayer(Map.of(
            position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
        ));

        ObjectLayer updatedLayer = service.removeObject(objectLayer, position);

        assertFalse(service.existsObjectAt(updatedLayer, position));
    }

    @Test
    @DisplayName("removeObject() should throw an IllegalArgumentException for missing position")
    public void testRemoveObjectInvalid() {
        ObjectLayerService service = new ObjectLayerService();
        ObjectLayer objectLayer = new ObjectLayer(Map.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> service.removeObject(objectLayer, new Position(1, 1))
        );
    }

    public static Stream<Arguments> objectLayerUpdateObjectPropertyValidProvider() {
        return Stream.of(
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )),
                new Position(1, 1),
                ObjectType.COIN_GOLD,
                new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
            ),
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                )),
                new Position(2, 2),
                ObjectType.NONE,
                new PlacedObject(ObjectType.BOX, ObjectType.NONE)
            )
        );
    }

    @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should update the object to {3}")
    @MethodSource("objectLayerUpdateObjectPropertyValidProvider")
    public void testUpdateObjectPropertyValid(ObjectLayer objectLayer, Position position, ObjectType newContent, PlacedObject expectedResult) {
        ObjectLayerService service = new ObjectLayerService();

        ObjectLayer updatedLayer = service.updateObjectProperty(objectLayer, position, newContent);

        assertEquals(expectedResult, service.getObjectAt(updatedLayer, position));
    }

    public static Stream<Arguments> objectLayerUpdateObjectPropertyInvalidProvider() {
        return Stream.of(
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )),
                new Position(2, 2),
                ObjectType.COIN_GOLD
            ),
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                )),
                new Position(1, 1),
                ObjectType.KEY
            ),
            Arguments.of(
                new ObjectLayer(Map.of(
                    new Position(3, 3), new PlacedObject(ObjectType.KEY, ObjectType.NONE)
                )),
                new Position(3, 3),
                ObjectType.COIN_BRONZE
            )
        );
    }

    @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should throw an IllegalArgumentException")
    @MethodSource("objectLayerUpdateObjectPropertyInvalidProvider")
    public void testUpdateObjectPropertyInvalid(ObjectLayer objectLayer, Position position, ObjectType newContent) {
        ObjectLayerService service = new ObjectLayerService();

        assertThrows(
            IllegalArgumentException.class,
            () -> service.updateObjectProperty(objectLayer, position, newContent)
        );
    }
}