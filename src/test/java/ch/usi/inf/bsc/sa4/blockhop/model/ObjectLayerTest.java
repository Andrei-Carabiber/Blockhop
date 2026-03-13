package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the ObjectLayer class")
public class ObjectLayerTest {

    @Nested
    @DisplayName("the constructors:")
    class Constructor {

        @Test
        @DisplayName("method ObjectLayer() should work as expected")
        public void testObjectLayerEmpty() {
            ObjectLayer objectLayer = new ObjectLayer();

            assertTrue(objectLayer.getObjects().isEmpty());
        }

        public static Stream<Arguments> mapConstructorTestProvider() {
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
        public void testObjectLayerMap(Position position, Position position2, PlacedObject placedObject, PlacedObject placedObject2) {

            Map<Position, PlacedObject> objects = new HashMap<>();
            objects.put(position, placedObject);
            objects.put(position2, placedObject2);

            ObjectLayer objectLayer = new ObjectLayer(objects);

            assertFalse(objectLayer.getObjects().isEmpty());
            assertEquals(objects, objectLayer.getObjects());
            assertEquals(placedObject, objectLayer.getObjects().get(position));
            assertEquals(placedObject2, objectLayer.getObjects().get(position2));
        }

        @Test
        @DisplayName("copy constructor creates a deep copy of the object layer")
        public void testCopyConstructorCreatesDeepCopy(){
            Position position = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
            ObjectLayer original = new ObjectLayer(Map.of(position, placedObject));
            ObjectLayer copy = new ObjectLayer(original);

            assertEquals(original, copy);
            assertNotSame(original, copy);

            Map<Position, PlacedObject> originalObjects = original.getObjects();
            Map<Position, PlacedObject> copiedObjects = copy.getObjects();

            assertEquals(originalObjects, copiedObjects);
            assertNotSame(originalObjects, copiedObjects);

            Position originalPosition = originalObjects.keySet().iterator().next();
            Position copiedPosition = copiedObjects.keySet().iterator().next();

            assertEquals(originalPosition, copiedPosition);
            assertNotSame(originalPosition, copiedPosition);

            PlacedObject originalPlacedObject = originalObjects.values().iterator().next();
            PlacedObject copiedPlacedObject = copiedObjects.values().iterator().next();

            assertEquals(originalPlacedObject, copiedPlacedObject);
            assertNotSame(originalPlacedObject, copiedPlacedObject);
        }

        public static Stream<Arguments> copyConstructorTestProvider() {
            return Stream.of(
                    Arguments.of(new ObjectLayer(Map.of(
                        new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                        new Position(1,1), new PlacedObject(ObjectType.BOX,ObjectType.COIN_SILVER)
                    )), new Position[]{new Position(0,0), new Position(1,1)}),
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(1,0), new PlacedObject(ObjectType.COIN_GOLD, ObjectType.NONE),
                            new Position(2,0), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )), new Position[]{new Position(1,0), new Position(2,0)})
            );
        }

        @ParameterizedTest(name = "this.objects should contain a copy of the " +
                "objectLayer map: {0}")
        @MethodSource("copyConstructorTestProvider")
        public void testObjectLayerCopy(ObjectLayer objectLayer, Position[] positions) {
            Map<Position, PlacedObject> objects = objectLayer.getObjects();
            ObjectLayer copyLayer = new ObjectLayer(objectLayer);
            IntStream.range(0, objects.size()).forEach(i -> objectLayer.removeObject(positions[i]));
            assertFalse(copyLayer.getObjects().isEmpty());
            IntStream.range(0, positions.length).forEach(i -> assertTrue(copyLayer.getObjects().containsKey(positions[i])));
        }
    }

    @Nested
    @DisplayName("the getters:")
    class Getters {

        @Test
        @DisplayName("method getObjects() should work as expected")
        public void testGetObjects() {
            Map<Position, PlacedObject> objects = new HashMap<>();
            objects.put(new Position(0,0), new PlacedObject(ObjectType.BOX, ObjectType.NONE));
            objects.put(new Position(0,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE));

            ObjectLayer objectLayer = new ObjectLayer(objects);

            Map<Position, PlacedObject> gotObjects = objectLayer.getObjects();
            assertEquals(objects, gotObjects);

            objects.clear();
            assertFalse(objectLayer.getObjects().isEmpty());
        }

        @Test
        @DisplayName("getObjects() returns a deep copy of the objects map")
        public void testGetObjectsReturnsDeepCopy(){
            Position position = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            Map<Position, PlacedObject> objects = Map.of(position, placedObject);
            ObjectLayer objectLayer = new ObjectLayer(objects);
            Map<Position, PlacedObject> result = objectLayer.getObjects();
            assertEquals(objects, result);
            assertNotSame(objects, result);
            Position copiedPosition = result.keySet().iterator().next();
            PlacedObject copiedPlacedObject = result.values().iterator().next();
            assertEquals(position, copiedPosition);
            assertNotSame(position, copiedPosition);
            assertEquals(placedObject, copiedPlacedObject);
            assertNotSame(placedObject, copiedPlacedObject);
        }

        public static Stream<Arguments> getObjectAtTestProvider() {
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE);
            PlacedObject placedObject2 = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            return Stream.of(
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(1,1), placedObject,
                            new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                            new Position(3,3), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                    )), new Position(1,1), placedObject),
                    Arguments.of(new ObjectLayer(Map.of(
                            new Position(2,2), placedObject2
                    )), new Position(2, 2), placedObject2)
            );
        }

        @ParameterizedTest(name = "calling getObjectAt(final Position {1}) on {0} should return {2}.")
        @MethodSource("getObjectAtTestProvider")
        public void testGetObjectAt(ObjectLayer objectLayer, Position position, PlacedObject expectedResult) {
            PlacedObject result = objectLayer.getObjectAt(position);
            assertEquals(expectedResult, result);

            expectedResult = new PlacedObject(ObjectType.COIN_BRONZE, ObjectType.NONE);
            assertNotEquals(expectedResult, result);

        }

        @Test
        @DisplayName("getObjectAt() returns an equal but distinct placed object")
        public void testGetObjectAtReturnsCopy(){
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));
            PlacedObject result = objectLayer.getObjectAt(position);
            assertEquals(originalObject, result);
            assertNotSame(originalObject, result);
        }

        public static Stream<Arguments> getObjectAtInvalidPositionTestProvider() {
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
        @MethodSource("getObjectAtInvalidPositionTestProvider")
        public void testGetObjectAtInvalidPosition(ObjectLayer objectLayer, Position position) {
            assertThrows(IllegalArgumentException.class, () -> objectLayer.getObjectAt(position));
        }

        public static Stream<Arguments> existsObjectAtTestProvider() {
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

        @ParameterizedTest(name = "calling existsObjectAt(Position {1}) on {0} should return {2}")
        @MethodSource("existsObjectAtTestProvider")
        public void testExistsObjectAt(ObjectLayer objectLayer, Position position, boolean expected){
            assertEquals(expected, objectLayer.existsObjectAt(position));
        }

        public static Stream<Arguments> validateCoordinatesTestProvider(){
            return Stream.of(
                    Arguments.of(new Position(0, 0), true),
                    Arguments.of(new Position(255, 13), true),
                    Arguments.of(new Position(256, 0), false),
                    Arguments.of(new Position(0, 14), false),
                    Arguments.of(new Position(256, 14), false)
            );
        }

        @ParameterizedTest(name = "validateCoordinates(Position {0}) should return {1}")
        @MethodSource("validateCoordinatesTestProvider")
        public void testValidateCoordinates(Position position, boolean expected){
            ObjectLayer objectLayer = new ObjectLayer();

            assertEquals(expected, objectLayer.validateCoordinates(position));
        }
    }

    @Nested
    @DisplayName("the setters:")
    class Setters {

        public static Stream<Arguments> addObjectTestProvider() {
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
                "the PlacedObject objects {2} respectively.")
        @MethodSource("addObjectTestProvider")
        public void testAddObject(ObjectLayer  objectLayer, Position[] positions, PlacedObject[] placedObjects) {
            IntStream.range(0, positions.length).forEach(i -> objectLayer.addObject(positions[i], placedObjects[i]));
            IntStream.range(0, placedObjects.length).forEach(i -> assertEquals(placedObjects[i], objectLayer.getObjectAt(positions[i])));
        }

        @Test
        @DisplayName("method addObject(Position pos, PlacedObject object) should throw an IllegalArgumentException if " +
                "a PlacedObject is already mapped with the given Position.")
        public void testAddObjectWithAlreadyCreatedMapping() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
            ));

            assertThrows(IllegalArgumentException.class, () -> objectLayer.addObject(new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.NONE)));
        }

        public static Stream<Arguments> removeObjectTestProvider() {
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

        @ParameterizedTest(name = "objectLayer {0} should not contain a PlacedObject mapped with the Position {1}.")
        @MethodSource("removeObjectTestProvider")
        public void testRemoveObject(ObjectLayer objectLayer, Position pos) {
            objectLayer.removeObject(pos);
            assertFalse(objectLayer.getObjects().containsKey(pos));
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


        public static Stream<Arguments> updateObjectPropertyValidProvider(){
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
                                    new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                            )),
                            new Position(2, 2),
                            ObjectType.NONE,
                            new PlacedObject(ObjectType.BOX, ObjectType.NONE)
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(3, 3), new PlacedObject(ObjectType.KEY, ObjectType.NONE)
                            )),
                            new Position(3, 3),
                            ObjectType.NONE,
                            new PlacedObject(ObjectType.KEY, ObjectType.NONE)
                    )
            );
        }

        @ParameterizedTest(name = "calling updateObjectProperty(Position {1}, ObjectType {2}) on {0} should update the object to {3}")
        @MethodSource("updateObjectPropertyValidProvider")
        public void testUpdateObjectPropertyValid(ObjectLayer objectLayer, Position position, ObjectType newContent,
                                                  PlacedObject expectedResult
        ){
            objectLayer.updateObjectProperty(position, newContent);

            assertEquals(expectedResult, objectLayer.getObjectAt(position));
        }

        public static Stream<Arguments> updateObjectPropertyInvalidProvider(){
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                            )),
                            new Position(2,2 ),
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

        @ParameterizedTest(name = "calling updateObjectProperty(Position {1}, ObjectType {2}) on {0} should throw an IllegalArgumentException")
        @MethodSource("updateObjectPropertyInvalidProvider")
        public void testUpdateObjectPropertyInvalid(ObjectLayer objectLayer, Position position, ObjectType newContent){
            assertThrows(
                    IllegalArgumentException.class,
                    () -> objectLayer.updateObjectProperty(position, newContent));
        }
    }

    @Nested
    @DisplayName("the overridden methods:")
    class ObjectLayerOverriddenMethods {
        public static Stream<Arguments> equalsTestProvider() {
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
        @MethodSource("equalsTestProvider")
        public void testEquals(ObjectLayer objectLayer, Object object, boolean expected) {
            assertEquals(expected, objectLayer.equals(object));
        }


        @Test
        @DisplayName("method toString() should work as expected")
        public void testToString() {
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
        public void testHashCode() {
            Map<Position, PlacedObject> objects = Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                    new Position(2,1), new PlacedObject(ObjectType.COIN_GOLD, ObjectType.NONE)
            );

            ObjectLayer objectLayer = new ObjectLayer(objects);
            ObjectLayer objectLayer2 = new ObjectLayer(objects);

            assertEquals(objectLayer, objectLayer2);
            assertEquals(objectLayer.hashCode(), objectLayer2.hashCode());
        }
    }
}