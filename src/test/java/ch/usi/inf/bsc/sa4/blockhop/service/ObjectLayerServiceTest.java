package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(classes = ObjectLayerService.class)
@DisplayName("In the ObjectLayerService class")
public class ObjectLayerServiceTest {

    @Autowired
    private ObjectLayerService objectLayerService;

    @MockitoBean
    private LevelRepository levelRepository;

    @MockitoBean
    private LevelService levelService;

    @Nested
    public class ValidateCoordinates {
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

            assertEquals(expected, objectLayerService.validateCoordinates(position));
        }
    }

    @Nested
    public class ExistsObjectAt {
        public static Stream<Arguments> objectLayerExistsObjectAtTestProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                            )),
                            1,
                            1,
                            true
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                            )),
                            3,
                            3,
                            false
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of()),
                            0,
                            0,
                            false
                    )
            );
        }

        @ParameterizedTest(name = "existsObjectAt(ObjectLayer, x: {1}, y: {2}) should return {3}")
        @MethodSource("objectLayerExistsObjectAtTestProvider")
        public void testExistsObjectAt(ObjectLayer objectLayer, int x, int y, boolean expected) {

            assertEquals(expected, objectLayerService.existsObjectAt(objectLayer, x, y));
        }

        @Test
        public void testExistsObjectAtWithInvalidPosition() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of());
            assertThrows(IllegalArgumentException.class, () -> {
                objectLayerService.existsObjectAt(objectLayer, 1, 14);
            });
        }

    }

    @Nested
    public class GetObjectLayerFromLevel {

        @Test
        @DisplayName("getObjectLayerFromLevel() should return the correct object layer")
        public void testGetObjectLayerFromLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    )),
                    new ClearCondition()
            );
            when(levelService.getLevelById("level-1")).thenReturn(level);

            ObjectLayer result = objectLayerService.getObjectLayerFromLevel("level-1", "creator");
            assertEquals(level.getObjectLayer(), result);
        }

        @Test
        @DisplayName("getObjectLayerFromLevel() should throw a NoSuchElementException if the level does not exist")
        public void testGetObjectLayerFromLevelWhenLevelDoesNotExist() {
            when(levelService.getLevelById("level-1")).thenThrow(NoSuchElementException.class);

            assertThrows(NoSuchElementException.class, () -> {
                objectLayerService.getObjectLayerFromLevel("level-1", "creator");
            });
        }

        @Test
        @DisplayName("getObjectLayerFromLevel should throw an IllegalStateException if the level is published")
        public void testGetObjectLayerFromLevelWhenLevelIsPublished() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    )),
                    new ClearCondition()
            );
            level.setPublished(true);
            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(IllegalStateException.class, () -> {
                objectLayerService.getObjectLayerFromLevel("level-1", "creator");
            });
        }

        @Test
        @DisplayName("getObjectLayerFromLevel should throw a SecurityException if the user is not the creator of the level")
        public void testGetObjectLayerFromLevelWhenUserIsNotTheCreatorOfTheLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                            new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    )),
                    new ClearCondition()
            );
            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(SecurityException.class, () -> {
                objectLayerService.getObjectLayerFromLevel("level-1", "other-creator");
            });
        }
    }

    @Nested
    public class GetObjectAt {

        public static Stream<Arguments> objectLayerGetObjectAtTestProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                            )),
                            1,
                            1,
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )
            );
        }

        @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should return {3}")
        @MethodSource("objectLayerGetObjectAtTestProvider")
        public void testGetObjectAt(ObjectLayer objectLayer, int x, int y, PlacedObject expectedResult) {

            PlacedObject result = objectLayerService.getObjectAt(objectLayer, x, y);
            assertEquals(expectedResult, result);
        }

        @Test
        @DisplayName("getObjectAt() in the service returns an equal but distinct placed object")
        public void testServiceGetObjectAtReturnsCopy() {
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));

            PlacedObject result = objectLayerService.getObjectAt(objectLayer, 1, 1);

            assertEquals(originalObject, result);
            assertNotSame(originalObject, result);
        }

        public static Stream<Arguments> objectLayerGetObjectAtNoSuchElementProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of()),
                            1,
                            1
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                            )),
                            4,
                            4
                    )
            );
        }

        @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should throw a NoSuchElementException")
        @MethodSource("objectLayerGetObjectAtNoSuchElementProvider")
        public void testGetObjectAtNoSuchElement(ObjectLayer objectLayer, int x, int y) {

            assertThrows(
                    NoSuchElementException.class,
                    () -> objectLayerService.getObjectAt(objectLayer, x, y)
            );
        }

        public static Stream<Arguments> objectLayerGetObjectAtInvalidPositionProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of()),
                            0,
                            14
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                            )),
                            256,
                            0
                    )
            );
        }

        @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should throw an IllegalArgumentException")
        @MethodSource("objectLayerGetObjectAtInvalidPositionProvider")
        public void testGetObjectAtInvalidPosition(ObjectLayer objectLayer, int x, int y) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> objectLayerService.getObjectAt(objectLayer, x, y)
            );
        }
    }

    @Nested
    public class GetObjectAtForLevel {

        @Test
        @DisplayName("getObjectAtForLevel() should return the object at the given position in the level")
        public void testGetObjectAtForLevel() {
            Position position = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(position, placedObject));
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    objectLayer,
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            PlacedObject result = objectLayerService.getObjectAtForLevel("level-1", 1, 1);

            assertEquals(placedObject, result);
            assertNotSame(placedObject, result);
        }

        @Test
        @DisplayName("getObjectAtForLevel() should throw an NoSuchElementException if the level does not exist")
        public void testGetObjectAtForLevelWithMissingLevel() {
            when(levelService.getLevelById("missing-level")).thenThrow(NoSuchElementException.class);

            assertThrows(
                    NoSuchElementException.class,
                    () -> objectLayerService.getObjectAtForLevel("missing-level", 1, 1)
            );
        }

        @Test
        @DisplayName("getObjectAtForLevel() should throw an NoSuchElementException if no object exists at the given position")
        public void testGetObjectAtForLevelWithMissingObject() {
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                    NoSuchElementException.class,
                    () -> objectLayerService.getObjectAtForLevel("level-1", 1, 1)
            );
        }

        @Test
        @DisplayName("getObjectAtForLevel() should throw an IllegalArgumentException for invalid coordinates")
        public void testGetObjectAtForLevelWithInvalidCoordinates() {
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> objectLayerService.getObjectAtForLevel("level-1", 256, 0)
            );
        }
    }

    @Nested
    public class AddObject {

        @Test
        @DisplayName("addObject() should return a layer containing the new object")
        public void testAddObject() {
            ObjectLayer objectLayer = new ObjectLayer();
            Position position = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

            ObjectLayer updatedLayer = objectLayerService.addObject(objectLayer, 1, 1, placedObject);

            assertTrue(objectLayerService.existsObjectAt(updatedLayer, 1, 1));
            assertEquals(placedObject, updatedLayer.getObjectAt(position));
        }

        @Test
        @DisplayName("addObject() should throw an IllegalArgumentException if the given position is outside the boundaries")
        public void testAddObjectWithInvalidPosition() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of());
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            assertThrows(IllegalArgumentException.class, () -> objectLayerService.addObject(objectLayer, 1, 14, placedObject));
        }

        @Test
        @DisplayName("addObject() should throw an IllegalStateException for an occupied position")
        public void testAddObjectDuplicatePosition() {
            Position position = new Position(1, 1);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(
                    position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
            ));
            PlacedObject newObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

            assertThrows(
                    IllegalStateException.class,
                    () -> objectLayerService.addObject(objectLayer, 1, 1, newObject)
            );
        }

        @Test
        @DisplayName("addObject() should not modify the original layer when the position is occupied")
        public void testAddObjectDuplicatePositionDoesNotChangeOriginalLayer() {
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));
            PlacedObject newObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

            assertThrows(
                    IllegalStateException.class,
                    () -> objectLayerService.addObject(objectLayer, 1, 1, newObject)
            );

            assertEquals(originalObject, objectLayer.getObjectAt(position));
        }
    }

    @Nested
    public class AddObjectToLevelMethod {
        @Test
        @DisplayName("addObjectToLevel() should return the updated object layer of the level with the new placed object")
        public void testAddObjectToLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            ObjectLayer oldObjectLayer = level.getObjectLayer();

            when(levelService.getLevelById("level-1")).thenReturn(level);

            Position position = new Position(1, 1);
            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);

            ObjectLayer updatedObjectLayer = objectLayerService.addObjectToLevel("level-1", "creator", 1, 1, placedObject);
            assertNotEquals(updatedObjectLayer, oldObjectLayer);
            assertEquals(placedObject, updatedObjectLayer.getObjectAt(position));
            assertEquals(updatedObjectLayer, level.getObjectLayer());

            verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("addObjectToLevel() should throw an IllegalStateException if the level is published")
        public void testAddObjectToLevelWhenLevelIsPublished() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            level.setPublished(true);

            when(levelService.getLevelById("level-1")).thenReturn(level);

            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);
            assertThrows(IllegalStateException.class, () -> objectLayerService.addObjectToLevel(
                    "level-1",
                    "creator",
                    1,
                    1,
                    placedObject
            ));
            verify(levelRepository, never()).save(any());
        }

        @Test
        @DisplayName("addObjectToLevel() should throw a SecurityException if the user is not the creator of the level")
        public void testAddObjectToLevelWhenUserIsNotTheCreatorOfTheLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);
            assertThrows(SecurityException.class, () -> objectLayerService.addObjectToLevel(
                    "level-1",
                    "not-creator",
                    1,
                    1,
                    placedObject
            ));
            verify(levelRepository, never()).save(any());
        }

        public static Stream<Arguments> addObjectToLevelTestProvider() {
            return Stream.of(
                    Arguments.of(
                            300, 0
                    ),
                    Arguments.of(
                            0, 16
                    )
            );
        }

        @ParameterizedTest(name = "addObjectToLevel() should throw an IllegalArgumentException with the invalid position: {0}")
        @MethodSource("addObjectToLevelTestProvider")
        public void testAddObjectToLevelWhenPositionIsNotValid(int x, int y) {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.NONE);
            assertThrows(IllegalArgumentException.class, () -> objectLayerService.addObjectToLevel(
                    "level-1",
                    "creator",
                    x,
                    y,
                    placedObject
            ));

            verify(levelRepository, never()).save(any());
        }

        @Test
        @DisplayName("addObjectToLevel() should throw a NoSuchElementException if the level doesn't exist")
        public void testAddObjectToLevelWhenLevelDoesNotExist() {
            when(levelService.getLevelById("empty-level")).thenThrow(NoSuchElementException.class);

            assertThrows(NoSuchElementException.class, () -> objectLayerService.addObjectToLevel(
                    "empty-level",
                    "creator",
                    0,
                    0,
                    new PlacedObject(ObjectType.BOX, ObjectType.NONE)
            ));
        }
    }

    @Nested
    public class RemoveObject {

        @Test
        @DisplayName("removeObject() should return a layer without the removed object")
        public void testRemoveObject() {
            Position position = new Position(1, 1);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(
                    position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
            ));

            ObjectLayer updatedLayer = objectLayerService.removeObject(objectLayer, 1, 1);

            assertFalse(objectLayerService.existsObjectAt(updatedLayer, 1, 1));
        }

        @Test
        @DisplayName("removeObject() should throw an IllegalArgumentException if the given position is outside the boundaries")
        public void testRemoveObjectWhenPositionIsOutsideBoundaries() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of(
                    new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
            ));

            assertThrows(IllegalArgumentException.class, () -> objectLayerService.removeObject(objectLayer, 1 , 14));
        }

        @Test
        @DisplayName("removeObject() should throw a NoSuchElementException for missing mapping")
        public void testRemoveObjectInvalid() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of());

            assertThrows(
                    NoSuchElementException.class,
                    () -> objectLayerService.removeObject(objectLayer, 1, 1)
            );
        }
    }

    @Nested
    public class RemoveObjectFromLevelMethod {
        @Test
        @DisplayName("removeObjectFromLevel() should return the updated object layer of the level that should not contain" +
                "the placed object at the given position")
        public void testRemoveObjectFromLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(
                            Map.of(new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE))
                    ),
                    new ClearCondition()
            );

            ObjectLayer oldObjectLayer = level.getObjectLayer();

            when(levelService.getLevelById("level-1")).thenReturn(level);

            ObjectLayer updatedObjectLayer = objectLayerService.removeObjectFromLevel("level-1", "creator", 1, 1);
            assertNotEquals(updatedObjectLayer, oldObjectLayer);
            assertEquals(updatedObjectLayer, level.getObjectLayer());
            assertTrue(updatedObjectLayer.getObjects().isEmpty());

            verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("removeObjectFromLevel() should throw an IllegalStateException if the level is published")
        public void testRemoveObjectFromLevelWhenLevelIsPublished() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(
                            Map.of(new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE))
                    ),
                    new ClearCondition()
            );

            level.setPublished(true);

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(IllegalStateException.class, () -> objectLayerService.removeObjectFromLevel(
                    "level-1",
                    "creator",
                    1,
                    1
            ));
            verify(levelRepository, never()).save(any());
        }

        @Test
        @DisplayName("removeObjectFromLevel() should throw a SecurityException if the user is not the creator of the level")
        public void testRemoveObjectFromLevelWhenUserIsNotTheCreatorOfTheLevel() {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(
                            Map.of(new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE))
                    ),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(SecurityException.class, () -> objectLayerService.removeObjectFromLevel(
                    "level-1",
                    "not-creator",
                    1,
                    1
            ));
            verify(levelRepository, never()).save(any());
        }

        public static Stream<Arguments> removeObjectFromLevelPositionTestProvider() {
            return Stream.of(
                    Arguments.of(
                            300, 0
                    ),
                    Arguments.of(
                            0, 16
                    )
            );
        }

        @ParameterizedTest(name = "removeObjectFromLevel() should throw an IllegalArgumentException with the invalid x: {0} and y: {1}")
        @MethodSource("removeObjectFromLevelPositionTestProvider")
        public void testRemoveObjectFromLevelWhenPositionIsNotValid(int x, int y) {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(
                            Map.of(new Position(1,1), new PlacedObject(ObjectType.BOX, ObjectType.NONE))
                    ),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(IllegalArgumentException.class, () -> objectLayerService.removeObjectFromLevel(
                    "level-1",
                    "creator",
                    x,
                    y
            ));

            verify(levelRepository, never()).save(any());
        }

        public static Stream<Arguments> removeObjectFromLevelObjectLayerTestProvider() {
            return Stream.of(
                    Arguments.of(new ObjectLayer(Map.of(new Position(2,2), new PlacedObject(ObjectType.BOX, ObjectType.NONE)))),
                    Arguments.of(new ObjectLayer(Map.of()))
            );
        }

        @ParameterizedTest(name = "removeObjectFromLevel() should throw an NoSuchElementException with {0} as ObjectLayer of the level" +
                "and position = new Position(1,1)")
        @MethodSource("removeObjectFromLevelObjectLayerTestProvider")
        public void testRemoveObjectFromLevelWhenObjectLayerMapContainsNoMapping(ObjectLayer objectLayer) {
            Level level = new Level(
                    "Test level",
                    "creator",
                    "description",
                    new WorldLayer(),
                    objectLayer,
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);
            assertThrows(NoSuchElementException.class, () -> objectLayerService.removeObjectFromLevel(
                    "level-1",
                    "creator",
                    1,
                    1
            ));
        }

        @Test
        @DisplayName("removeObjectFromLevel() should throw an NoSuchElementException if the level doesn't exist")
        public void testRemoveObjectFromLevelWhenLevelDoesNotExist() {
            when(levelService.getLevelById("empty-level")).thenThrow(NoSuchElementException.class);

            assertThrows(NoSuchElementException.class, () -> objectLayerService.removeObjectFromLevel(
                    "empty-level",
                    "creator",
                    0,
                    0
            ));
        }
    }

    @Nested
    public class UpdateObjectProperty {

        public static Stream<Arguments> objectLayerUpdateObjectPropertyValidProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                            )),
                            1,
                            1,
                            ObjectType.COIN_GOLD,
                            new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(2, 2), new PlacedObject(ObjectType.BOX, ObjectType.COIN_BRONZE)
                            )),
                            2,
                            2,
                            ObjectType.NONE,
                            new PlacedObject(ObjectType.BOX, ObjectType.NONE)
                    )
            );
        }

        @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should update the object to {3}")
        @MethodSource("objectLayerUpdateObjectPropertyValidProvider")
        public void testUpdateObjectPropertyValid(ObjectLayer objectLayer, int x, int y, ObjectType newContent, PlacedObject expectedResult) {

            Position position = new Position(x,y);
            ObjectLayer updatedLayer = objectLayerService.updateObjectProperty(objectLayer, x, y, newContent);
            assertEquals(expectedResult, updatedLayer.getObjectAt(position));
        }

        public static Stream<Arguments> objectLayerUpdateObjectPropertyInvalidContentProvider() {
            return Stream.of(
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                            )),
                            1,
                            1,
                            ObjectType.KEY
                    ),
                    Arguments.of(
                            new ObjectLayer(Map.of(
                                    new Position(3, 3), new PlacedObject(ObjectType.KEY, ObjectType.NONE)
                            )),
                            3,
                            3,
                            ObjectType.COIN_BRONZE
                    )
            );
        }

        @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should throw an IllegalArgumentException")
        @MethodSource("objectLayerUpdateObjectPropertyInvalidContentProvider")
        public void testUpdateObjectPropertyWithInvalidContent(ObjectLayer objectLayer, int x, int y, ObjectType newContent) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> objectLayerService.updateObjectProperty(objectLayer, x, y, newContent)
            );
        }

        @Test
        @DisplayName("updateObjectProperty() should throw a NoSuchElementException if there are no mappings with the given position.")
        public void testUpdateObjectPropertyWithNoSuchElement() {
            ObjectLayer objectLayer = new ObjectLayer(Map.of(new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

            assertThrows(NoSuchElementException.class, () -> objectLayerService.updateObjectProperty(
                    objectLayer,
                    2,
                    2,
                    ObjectType.NONE
            ));
        }
    }


    @Nested
    public class UpdateObjectPropertyForLevel {

        @Test
        @DisplayName("updateObjectPropertyForLevel() should update the object property")
        public void testUpdateObjectPropertyForLevel() {
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    objectLayer,
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            PlacedObject updatedObject = objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    1,
                    1,
                    "COIN_GOLD"
            );

            assertNotEquals(objectLayer.getObjectAt(position), updatedObject);
            assertEquals(new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD), updatedObject);
            verify(levelRepository).save(level);

        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw a SecurityException if the user is not the creator")
        public void testUpdateObjectPropertyForLevelWithWrongUser() {
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            Level level = new Level(
                    "test-level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(position, originalObject)),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(SecurityException.class, () -> objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "not-creator-1",
                    1,
                    1,
                    "COIN_GOLD"
            ));
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an IllegalStateException if the level is published")
        public void testUpdateObjectPropertyForLevelWithPublishedLevel() {
            Position position = new Position(1, 1);
            PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(position, originalObject)),
                    new ClearCondition()
            );
            level.setPublished(true);

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(IllegalStateException.class, () -> objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    1,
                    1,
                    "COIN_GOLD"
            ));
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an NoSuchElementException if the level does not exist")
        public void testUpdateObjectPropertyForLevelWithMissingLevel() {
            when(levelService.getLevelById("missing-level")).thenThrow(NoSuchElementException.class);

            assertThrows(
                    NoSuchElementException.class,
                () -> objectLayerService.updateObjectPropertyForLevel(
                        "missing-level",
                        "creator-1",
                        1,
                        1,
                        "COIN_GOLD"
                )
            );
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an NoSuchElementException if no object exists at the given position")
        public void testUpdateObjectPropertyForLevelWithMissingObject() {
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                    NoSuchElementException.class,
                () -> objectLayerService.updateObjectPropertyForLevel(
                        "level-1",
                        "creator-1",
                        1,
                        1,
                        "COIN_GOLD"
                )
            );
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for invalid content")
        public void testUpdateObjectPropertyForLevelWithInvalidContent() {
            Position position = new Position(1, 1);
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                IllegalArgumentException.class,
                () -> objectLayerService.updateObjectPropertyForLevel(
                        "level-1",
                        "creator-1",
                        1,
                        1,
                        "KEY"
                )
            );
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for invalid coordinates")
        public void testUpdateObjectPropertyForLevelWithInvalidCoordinates() {
            Position validPosition = new Position(1, 1);
            Level level = new Level(
                    "Test level",
                    "creator-1",
                    "description",
                    new WorldLayer(),
                    new ObjectLayer(Map.of(
                            validPosition, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)
                    )),
                    new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                IllegalArgumentException.class,
                () -> objectLayerService.updateObjectPropertyForLevel(
                        "level-1",
                        "creator-1",
                        256,
                        0,
                        "COIN_GOLD"
                )
            );
        }

        @Test
        @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for an unknown content string")
        public void testUpdateObjectPropertyForLevelWithUnknownContentString(){
            Position position = new Position(1, 1);
            Level level = new Level(
                "Test level",
                "creator-1",
                "description",
                new WorldLayer(),
                new ObjectLayer(Map.of(
                    position, new PlacedObject(ObjectType.BOX, ObjectType.NONE)
                )),
                new ClearCondition()
            );

            when(levelService.getLevelById("level-1")).thenReturn(level);

            assertThrows(
                IllegalArgumentException.class,
                () -> objectLayerService.updateObjectPropertyForLevel(
                    "level-1",
                    "creator-1",
                    1,
                    1,
                    "NOT_A_VALID_TYPE"
                )
            );
        }
    }
}