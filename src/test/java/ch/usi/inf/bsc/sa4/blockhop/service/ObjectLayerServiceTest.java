package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerBatchOperationDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.PlacedObject;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

///
/// Tests for the ObjectLayerService class.
///
@SpringBootTest
@DisplayName("In the ObjectLayerService class")
class ObjectLayerServiceTest {

        /// The object layer service.
        @Autowired
        private ObjectLayerService objectLayerService;

        /// The level service.
        @MockitoBean
        private LevelService levelService;

        /// The mocked level repository.
        @MockitoBean
        private LevelRepository levelRepository;

        /// The mocked attempt repository.
        @MockitoBean
        private AttemptRepository attemptRepository;

        /// Sample level ID.
        private static final String LEVEL_ID = "level-1";

        /// Sample level ID that does not exist.
        private static final String MISSING_LEVEL_ID = "missing-level-id";

        /// Sample level ID that is empty.
        private static final String EMPTY_LEVEL = "empty-level";

        /// Default title used in test levels.
        private static final String TEST_LEVEL_TITLE = "Test level";

        /// Default creator ID used in test levels.
        private static final String CREATOR = "creator";

        /// Alternative creator ID used in test levels.
        private static final String CREATOR_1 = "creator-1";

        /// Default description used in test levels.
        private static final String DESCRIPTION = "description";

        /// String name of the COIN_GOLD object type used in tests.
        private static final String COIN_GOLD = "COIN_GOLD";

        ///
        /// Test class for the validateCoordinates method.
        ///
        @Nested
        class ValidateCoordinates {

                /// Provider for the validateCoordinates test.
                private static Stream<Arguments> objectLayerValidateCoordinatesTestProvider() {
                        return Stream.of(
                                        Arguments.of(new Position(0, 0), Boolean.TRUE),
                                        Arguments.of(new Position(255, 13), Boolean.TRUE),
                                        Arguments.of(new Position(256, 0), Boolean.FALSE),
                                        Arguments.of(new Position(0, 14), Boolean.FALSE),
                                        Arguments.of(new Position(256, 14), Boolean.FALSE));
                }

                @ParameterizedTest(name = "validateCoordinates(Position {0}) should return {1}")
                @MethodSource("objectLayerValidateCoordinatesTestProvider")
                void testValidateCoordinates(final Position position, final boolean expected) {

                        Assertions.assertEquals(expected, objectLayerService.validateCoordinates(position));
                }
        }

        ///
        /// Test class for the existsObjectAt method.
        ///
        @Nested
        class ExistsObjectAt {

                /// Provider for the existsObjectAt test.
                private static Stream<Arguments> objectLayerExistsObjectAtTestProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER),
                                                                        new Position(2, 2),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_GOLD))),
                                                        1,
                                                        1,
                                                        Boolean.TRUE),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER),
                                                                        new Position(2, 2),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_GOLD))),
                                                        3,
                                                        3,
                                                        Boolean.FALSE),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of()),
                                                        0,
                                                        0,
                                                        Boolean.FALSE));
                }

                @ParameterizedTest(name = "existsObjectAt(ObjectLayer, x: {1}, y: {2}) should return {3}")
                @MethodSource("objectLayerExistsObjectAtTestProvider")
                void testExistsObjectAt(final ObjectLayer objectLayer, final int x, final int y,
                                final boolean expected) {

                        Assertions.assertEquals(expected, objectLayerService.existsObjectAt(objectLayer, x, y));
                }

                @Test
                void testExistsObjectAtWithInvalidPosition() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of());
                        Assertions.assertThrows(IllegalArgumentException.class, () -> {
                                objectLayerService.existsObjectAt(objectLayer, 1, 14);
                        });
                }

        }

        ///
        /// Test class for the getObjectLayerFromLevel method.
        ///
        @Nested
        class GetObjectLayerFromLevel {

                @Test
                @DisplayName("getObjectLayerFromLevel() should return the correct object layer")
                void testGetObjectLayerFromLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        new Position(1, 1),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                                        new Position(2, 2),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD))),
                                        new ClearCondition(),
                                        new ArrayList<>());
                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final ObjectLayer result = objectLayerService.getObjectLayerFromLevel(LEVEL_ID, CREATOR);
                        Assertions.assertEquals(level.getObjectLayer(), result);
                }

                @Test
                @DisplayName("getObjectLayerFromLevel() should throw a NoSuchElementException if the level does not exist")
                void testGetObjectLayerFromLevelWhenLevelDoesNotExist() {
                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenThrow(NoSuchElementException.class);

                        Assertions.assertThrows(NoSuchElementException.class, () -> {
                                objectLayerService.getObjectLayerFromLevel(LEVEL_ID, CREATOR);
                        });
                }

                @Test
                @DisplayName("getObjectLayerFromLevel should throw an IllegalStateException if the level is published")
                void testGetObjectLayerFromLevelWhenLevelIsPublished() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        new Position(1, 1),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                                        new Position(2, 2),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD))),
                                        new ClearCondition(),
                                        new ArrayList<>());
                        level.setPublished(true);
                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalStateException.class, () -> {
                                objectLayerService.getObjectLayerFromLevel(LEVEL_ID, CREATOR);
                        });
                }

                @Test
                @DisplayName("getObjectLayerFromLevel should throw a SecurityException if the user is not the creator of the level")
                void testGetObjectLayerFromLevelWhenUserIsNotTheCreatorOfTheLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        new Position(1, 1),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER),
                                                        new Position(2, 2),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD))),
                                        new ClearCondition(),
                                        new ArrayList<>());
                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(SecurityException.class, () -> {
                                objectLayerService.getObjectLayerFromLevel(LEVEL_ID, "other-creator");
                        });
                }
        }

        ///
        /// Test class for the getObjectAt method.
        ///
        @Nested
        class GetObjectAt {

                /// Provider for the testGetObjectAt test.
                private static Stream<Arguments> objectLayerGetObjectAtTestProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER),
                                                                        new Position(2, 2),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_GOLD))),
                                                        1,
                                                        1,
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));
                }

                @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should return {3}")
                @MethodSource("objectLayerGetObjectAtTestProvider")
                void testGetObjectAt(final ObjectLayer objectLayer, final int x, final int y,
                                final PlacedObject expectedResult) {

                        final PlacedObject result = objectLayerService.getObjectAt(objectLayer, x, y);
                        Assertions.assertEquals(expectedResult, result);
                }

                @Test
                @DisplayName("getObjectAt() in the service returns an equal but distinct placed object")
                void testServiceGetObjectAtReturnsCopy() {
                        final Position position = new Position(1, 1);
                        final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));

                        final PlacedObject result = objectLayerService.getObjectAt(objectLayer, 1, 1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(originalObject, result),
                                        () -> Assertions.assertNotSame(originalObject, result));
                }

                /// Provider for the testGetObjectAtNoSuchElement test.
                private static Stream<Arguments> objectLayerGetObjectAtNoSuchElementProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of()),
                                                        1,
                                                        1),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER))),
                                                        4,
                                                        4));
                }

                @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should throw a NoSuchElementException")
                @MethodSource("objectLayerGetObjectAtNoSuchElementProvider")
                void testGetObjectAtNoSuchElement(final ObjectLayer objectLayer, final int x, final int y) {

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.getObjectAt(objectLayer, x, y));
                }

                /// Provider for the testGetObjectAtInvalidPosition test.
                private static Stream<Arguments> objectLayerGetObjectAtInvalidPositionProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of()),
                                                        0,
                                                        14),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER))),
                                                        256,
                                                        0));
                }

                @ParameterizedTest(name = "getObjectAt(ObjectLayer, x: {1}, y: {2}) should throw an IllegalArgumentException")
                @MethodSource("objectLayerGetObjectAtInvalidPositionProvider")
                void testGetObjectAtInvalidPosition(final ObjectLayer objectLayer, final int x, final int y) {

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.getObjectAt(objectLayer, x, y));
                }
        }

        ///
        /// Test class for the getObjectAtForLevel method.
        ///
        @Nested
        class GetObjectAtForLevel {

                @Test
                @DisplayName("getObjectAtForLevel() should return the object at the given position in the level")
                void testGetObjectAtForLevel() {
                        final Position position = new Position(1, 1);
                        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(position, placedObject));
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        objectLayer,
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final PlacedObject result = objectLayerService.getObjectAtForLevel(LEVEL_ID, 1, 1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(placedObject, result),
                                        () -> Assertions.assertNotSame(placedObject, result));
                }

                @Test
                @DisplayName("getObjectAtForLevel() should throw an NoSuchElementException if the level does not exist")
                void testGetObjectAtForLevelWithMissingLevel() {
                        Mockito.when(levelService.getLevelById(MISSING_LEVEL_ID))
                                        .thenThrow(NoSuchElementException.class);

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.getObjectAtForLevel(MISSING_LEVEL_ID, 1, 1));
                }

                @Test
                @DisplayName("getObjectAtForLevel() should throw an NoSuchElementException if no object exists at the given position")
                void testGetObjectAtForLevelWithMissingObject() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.getObjectAtForLevel(LEVEL_ID, 1, 1));
                }

                @Test
                @DisplayName("getObjectAtForLevel() should throw an IllegalArgumentException for invalid coordinates")
                void testGetObjectAtForLevelWithInvalidCoordinates() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        new Position(1, 1),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.getObjectAtForLevel(LEVEL_ID, 256, 0));
                }
        }

        ///
        /// Test class for the addObject method.
        ///
        @Nested
        class AddObject {

                @Test
                @DisplayName("addObject() should return a layer containing the new object")
                void testAddObject() {
                        final ObjectLayer objectLayer = new ObjectLayer();
                        final Position position = new Position(1, 1);
                        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);

                        final ObjectLayer updatedLayer = objectLayerService.addObject(objectLayer, 1, 1, placedObject);

                        Assertions.assertAll(
                                        () -> Assertions.assertTrue(
                                                        objectLayerService.existsObjectAt(updatedLayer, 1, 1)),
                                        () -> Assertions.assertEquals(placedObject,
                                                        updatedLayer.getObjectAt(position)));
                }

                @Test
                @DisplayName("addObject() should throw an IllegalArgumentException if the given position is outside the boundaries")
                void testAddObjectWithInvalidPosition() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of());
                        final PlacedObject placedObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> objectLayerService.addObject(objectLayer, 1, 14, placedObject));
                }

                @Test
                @DisplayName("addObject() should throw an IllegalStateException for an occupied position")
                void testAddObjectDuplicatePosition() {
                        final Position position = new Position(1, 1);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                                        position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));
                        final PlacedObject newObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

                        Assertions.assertThrows(
                                        IllegalStateException.class,
                                        () -> objectLayerService.addObject(objectLayer, 1, 1, newObject));
                }

                @Test
                @DisplayName("addObject() should not modify the original layer when the position is occupied")
                void testAddObjectDuplicatePositionDoesNotChangeOriginalLayer() {
                        final Position position = new Position(1, 1);
                        final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));
                        final PlacedObject newObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD);

                        Assertions.assertAll(
                                        () -> Assertions.assertThrows(
                                                        IllegalStateException.class,
                                                        () -> objectLayerService.addObject(objectLayer, 1, 1,
                                                                        newObject)),
                                        () -> Assertions.assertEquals(originalObject,
                                                        objectLayer.getObjectAt(position)));
                }
        }

        ///
        /// Test class for the addObjectToLevel method.
        ///
        @Nested
        class AddObjectToLevelMethod {

                @Test
                @DisplayName("addObjectToLevel() should return the updated object layer of the level with the new placed object")
                void testAddObjectToLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        final ObjectLayer oldObjectLayer = level.getObjectLayer();

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final Position position = new Position(1, 1);

                        final ObjectType expectedContent = ObjectType.BOX;
                        final ObjectLayer updatedObjectLayer = objectLayerService.addObjectToLevel(LEVEL_ID, CREATOR, 1,
                                        1, expectedContent);

                        Assertions.assertAll(
                                        () -> Assertions.assertNotEquals(updatedObjectLayer, oldObjectLayer),
                                        () -> Assertions.assertEquals(expectedContent,
                                                        updatedObjectLayer.getObjectAt(position).getType()),
                                        () -> Assertions.assertEquals(updatedObjectLayer, level.getObjectLayer()));
                }

                @Test
                @DisplayName("addObjectToLevel() should throw an IllegalStateException if the level is published")
                void testAddObjectToLevelWhenLevelIsPublished() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        level.setPublished(true);

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalStateException.class, () -> objectLayerService.addObjectToLevel(
                                        LEVEL_ID,
                                        CREATOR,
                                        1,
                                        1,
                                        ObjectType.BOX));
                }

                @Test
                @DisplayName("addObjectToLevel() should throw a SecurityException if the user is not the creator of the level")
                void testAddObjectToLevelWhenUserIsNotTheCreatorOfTheLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(SecurityException.class, () -> objectLayerService.addObjectToLevel(
                                        LEVEL_ID,
                                        "not-creator",
                                        1,
                                        1,
                                        ObjectType.BOX));
                }

                /// Provider for the testAddObjectToLevelWhenPositionIsNotValid method.
                private static Stream<Arguments> addObjectToLevelTestProvider() {
                        return Stream.of(
                                        Arguments.of(300, 0),
                                        Arguments.of(0, 16));
                }

                @ParameterizedTest(name = "addObjectToLevel() should throw an IllegalArgumentException with the invalid position: {0}")
                @MethodSource("addObjectToLevelTestProvider")
                void testAddObjectToLevelWhenPositionIsNotValid(final int x, final int y) {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> objectLayerService.addObjectToLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        x,
                                                        y,
                                                        ObjectType.BOX));
                }

                @Test
                @DisplayName("addObjectToLevel() should throw a NoSuchElementException if the level doesn't exist")
                void testAddObjectToLevelWhenLevelDoesNotExist() {
                        Mockito.when(levelService.getLevelById(EMPTY_LEVEL)).thenThrow(NoSuchElementException.class);

                        Assertions.assertThrows(NoSuchElementException.class, () -> objectLayerService.addObjectToLevel(
                                        EMPTY_LEVEL,
                                        CREATOR,
                                        0,
                                        0,
                                        ObjectType.BOX));
                }
        }

        ///
        /// Test class for the removeObject method.
        ///
        @Nested
        class RemoveObject {

                @Test
                @DisplayName("removeObject() should return a layer without the removed object")
                void testRemoveObject() {
                        final Position position = new Position(1, 1);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                                        position, new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

                        final ObjectLayer updatedLayer = objectLayerService.removeObject(objectLayer, 1, 1);

                        Assertions.assertFalse(objectLayerService.existsObjectAt(updatedLayer, 1, 1));
                }

                @Test
                @DisplayName("removeObject() should throw an IllegalArgumentException if the given position is outside the boundaries")
                void testRemoveObjectWhenPositionIsOutsideBoundaries() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                                        new Position(1, 1), new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> objectLayerService.removeObject(objectLayer, 1, 14));
                }

                @Test
                @DisplayName("removeObject() should throw a NoSuchElementException for missing mapping")
                void testRemoveObjectInvalid() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of());

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.removeObject(objectLayer, 1, 1));
                }
        }

        ///
        /// Test class for the removeObjectFromLevel method.
        ///
        @Nested
        class RemoveObjectFromLevelMethod {

                @Test
                @DisplayName("removeObjectFromLevel() should return the updated object layer of the level that should not contain"
                                +
                                "the placed object at the given position")
                void testRemoveObjectFromLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(
                                                        Map.of(new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.NONE))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        final ObjectLayer oldObjectLayer = level.getObjectLayer();

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final ObjectLayer updatedObjectLayer = objectLayerService.removeObjectFromLevel(LEVEL_ID,
                                        CREATOR, 1, 1);

                        Assertions.assertAll(
                                        () -> Assertions.assertNotEquals(updatedObjectLayer, oldObjectLayer),
                                        () -> Assertions.assertEquals(updatedObjectLayer, level.getObjectLayer()),
                                        () -> Assertions.assertTrue(updatedObjectLayer.getObjects().isEmpty()));
                }

                @Test
                @DisplayName("removeObjectFromLevel() should throw an IllegalStateException if the level is published")
                void testRemoveObjectFromLevelWhenLevelIsPublished() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(
                                                        Map.of(new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.NONE))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        level.setPublished(true);

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> objectLayerService.removeObjectFromLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        1,
                                                        1));
                }

                @Test
                @DisplayName("removeObjectFromLevel() should throw a SecurityException if the user is not the creator of the level")
                void testRemoveObjectFromLevelWhenUserIsNotTheCreatorOfTheLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(
                                                        Map.of(new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.NONE))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(SecurityException.class, () -> objectLayerService.removeObjectFromLevel(
                                        LEVEL_ID,
                                        "not-creator",
                                        1,
                                        1));
                }

                /// Provider for the removeObjectFromLevel (Position) test.
                private static Stream<Arguments> removeObjectFromLevelPositionTestProvider() {
                        return Stream.of(
                                        Arguments.of(300, 0),
                                        Arguments.of(0, 16));
                }

                @ParameterizedTest(name = "removeObjectFromLevel() should throw an IllegalArgumentException with the invalid x: {0} and y: {1}")
                @MethodSource("removeObjectFromLevelPositionTestProvider")
                void testRemoveObjectFromLevelWhenPositionIsNotValid(final int x, final int y) {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(
                                                        Map.of(new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.NONE))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> objectLayerService.removeObjectFromLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        x,
                                                        y));
                }

                /// Provider for the removeObjectFromLevel (ObjectLayer) test.
                private static Stream<Arguments> removeObjectFromLevelObjectLayerTestProvider() {
                        return Stream.of(
                                        Arguments.of(new ObjectLayer(Map.of(new Position(2, 2),
                                                        new PlacedObject(ObjectType.BOX, ObjectType.NONE)))),
                                        Arguments.of(new ObjectLayer(Map.of())));
                }

                @ParameterizedTest(name = "removeObjectFromLevel() should throw an NoSuchElementException with {0} as ObjectLayer of the level"
                                +
                                "and position = new Position(1,1)")
                @MethodSource("removeObjectFromLevelObjectLayerTestProvider")
                void testRemoveObjectFromLevelWhenObjectLayerMapContainsNoMapping(final ObjectLayer objectLayer) {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        objectLayer,
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);
                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> objectLayerService.removeObjectFromLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        1,
                                                        1));
                }

                @Test
                @DisplayName("removeObjectFromLevel() should throw an NoSuchElementException if the level doesn't exist")
                void testRemoveObjectFromLevelWhenLevelDoesNotExist() {
                        Mockito.when(levelService.getLevelById(EMPTY_LEVEL)).thenThrow(NoSuchElementException.class);

                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> objectLayerService.removeObjectFromLevel(
                                                        EMPTY_LEVEL,
                                                        CREATOR,
                                                        0,
                                                        0));
                }
        }

        ///
        /// Test class for applying object layer operations in one batch.
        ///
        @Nested
        class ApplyObjectLayerBatchForLevel {

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should apply ordered operations and save once")
                void testApplyObjectLayerBatchForLevel() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final ObjectLayer updatedLayer = objectLayerService.applyObjectLayerBatchForLevel(
                                        LEVEL_ID,
                                        CREATOR,
                                        List.of(
                                                        new ObjectLayerBatchOperationDto("add", 1, 1,
                                                                        ObjectType.BOX, null),
                                                        new ObjectLayerBatchOperationDto("updateProperty", 1, 1,
                                                                        null, COIN_GOLD),
                                                        new ObjectLayerBatchOperationDto("add", 2, 1,
                                                                        ObjectType.DECORATION, null),
                                                        new ObjectLayerBatchOperationDto("remove", 2, 1,
                                                                        null, null)));

                        Assertions.assertAll(
                                        () -> Assertions.assertTrue(objectLayerService.existsObjectAt(updatedLayer, 1,
                                                        1)),
                                        () -> Assertions.assertEquals(ObjectType.COIN_GOLD,
                                                        updatedLayer.getObjectAt(new Position(1, 1)).getContent()),
                                        () -> Assertions.assertFalse(objectLayerService.existsObjectAt(updatedLayer, 2,
                                                        1)));
                        Mockito.verify(attemptRepository).deleteByUserIdAndLevelId(CREATOR, LEVEL_ID);
                        Mockito.verify(levelService).needsRecompletionBeforePublish(level, CREATOR);
                        Mockito.verify(levelRepository, Mockito.times(1)).save(level);
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should skip saving when there are no operations")
                void testApplyObjectLayerBatchForLevelWithNoOperations() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final ObjectLayer result = objectLayerService.applyObjectLayerBatchForLevel(
                                        LEVEL_ID,
                                        CREATOR,
                                        List.of());

                        Assertions.assertEquals(level.getObjectLayer(), result);
                        Mockito.verify(attemptRepository, Mockito.never()).deleteByUserIdAndLevelId(CREATOR,
                                        LEVEL_ID);
                        Mockito.verify(levelService, Mockito.never()).needsRecompletionBeforePublish(level, CREATOR);
                        Mockito.verify(levelRepository, Mockito.never()).save(Mockito.any(Level.class));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should skip saving when operations are null")
                void testApplyObjectLayerBatchForLevelWithNullOperations() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final ObjectLayer result = objectLayerService.applyObjectLayerBatchForLevel(
                                        LEVEL_ID,
                                        CREATOR,
                                        null);

                        Assertions.assertEquals(level.getObjectLayer(), result);
                        Mockito.verify(attemptRepository, Mockito.never()).deleteByUserIdAndLevelId(CREATOR,
                                        LEVEL_ID);
                        Mockito.verify(levelService, Mockito.never()).needsRecompletionBeforePublish(level, CREATOR);
                        Mockito.verify(levelRepository, Mockito.never()).save(Mockito.any(Level.class));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should reject operations without a type")
                void testApplyObjectLayerBatchForLevelWithMissingType() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.applyObjectLayerBatchForLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        List.of(new ObjectLayerBatchOperationDto(
                                                                        null,
                                                                        1,
                                                                        1,
                                                                        ObjectType.BOX,
                                                                        null))));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should reject unsupported operation types")
                void testApplyObjectLayerBatchForLevelWithUnsupportedType() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.applyObjectLayerBatchForLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        List.of(new ObjectLayerBatchOperationDto(
                                                                        "move",
                                                                        1,
                                                                        1,
                                                                        ObjectType.BOX,
                                                                        null))));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should reject add operations without an object type")
                void testApplyObjectLayerBatchForLevelWithMissingObjectType() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.applyObjectLayerBatchForLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        List.of(new ObjectLayerBatchOperationDto(
                                                                        "add",
                                                                        1,
                                                                        1,
                                                                        null,
                                                                        null))));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should reject updates without content")
                void testApplyObjectLayerBatchForLevelWithMissingContent() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                                        new Position(1, 1),
                                        new PlacedObject(ObjectType.BOX, ObjectType.NONE)));
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        objectLayer,
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.applyObjectLayerBatchForLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        List.of(new ObjectLayerBatchOperationDto(
                                                                        "updateProperty",
                                                                        1,
                                                                        1,
                                                                        null,
                                                                        null))));
                }

                @Test
                @DisplayName("applyObjectLayerBatchForLevel should reject invalid update content")
                void testApplyObjectLayerBatchForLevelWithInvalidContent() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(
                                        new Position(1, 1),
                                        new PlacedObject(ObjectType.BOX, ObjectType.NONE)));
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        objectLayer,
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.applyObjectLayerBatchForLevel(
                                                        LEVEL_ID,
                                                        CREATOR,
                                                        List.of(new ObjectLayerBatchOperationDto(
                                                                        "updateProperty",
                                                                        1,
                                                                        1,
                                                                        null,
                                                                        "NOT_AN_OBJECT"))));
                }
        }

        ///
        /// Test class for the updateObjectProperty method.
        ///
        @Nested
        class UpdateObjectProperty {

                /// Provider for the updateObjectProperty test.
                private static Stream<Arguments> objectLayerUpdateObjectPropertyValidProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER))),
                                                        1,
                                                        1,
                                                        ObjectType.COIN_GOLD,
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD)),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(2, 2),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_BRONZE))),
                                                        2,
                                                        2,
                                                        ObjectType.NONE,
                                                        new PlacedObject(ObjectType.BOX, ObjectType.NONE)));
                }

                @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should update the object to {3}")
                @MethodSource("objectLayerUpdateObjectPropertyValidProvider")
                void testUpdateObjectPropertyValid(final ObjectLayer objectLayer, final int x, final int y,
                                final ObjectType newContent, final PlacedObject expectedResult) {

                        final Position position = new Position(x, y);
                        final ObjectLayer updatedLayer = objectLayerService.updateObjectProperty(objectLayer, x, y,
                                        newContent);
                        Assertions.assertEquals(expectedResult, updatedLayer.getObjectAt(position));
                }

                /// Provider for the updateObjectProperty invalid content test.
                private static Stream<Arguments> objectLayerUpdateObjectPropertyInvalidContentProvider() {
                        return Stream.of(
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(1, 1),
                                                                        new PlacedObject(ObjectType.BOX,
                                                                                        ObjectType.COIN_SILVER))),
                                                        1,
                                                        1,
                                                        ObjectType.KEY),
                                        Arguments.of(
                                                        new ObjectLayer(Map.of(
                                                                        new Position(3, 3),
                                                                        new PlacedObject(ObjectType.KEY,
                                                                                        ObjectType.NONE))),
                                                        3,
                                                        3,
                                                        ObjectType.COIN_BRONZE));
                }

                @ParameterizedTest(name = "updateObjectProperty(ObjectLayer, Position {1}, ObjectType {2}) should throw an IllegalArgumentException")
                @MethodSource("objectLayerUpdateObjectPropertyInvalidContentProvider")
                void testUpdateObjectPropertyWithInvalidContent(final ObjectLayer objectLayer, final int x, final int y,
                                final ObjectType newContent) {

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.updateObjectProperty(objectLayer, x, y, newContent));
                }

                @Test
                @DisplayName("updateObjectProperty() should throw a NoSuchElementException if there are no mappings with the given position.")
                void testUpdateObjectPropertyWithNoSuchElement() {
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(new Position(1, 1),
                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER)));

                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> objectLayerService.updateObjectProperty(
                                                        objectLayer,
                                                        2,
                                                        2,
                                                        ObjectType.NONE));
                }
        }

        ///
        /// Test class for the updateObjectPropertyForLevel method.
        ///
        @Nested
        class UpdateObjectPropertyForLevel {

                @Test
                @DisplayName("updateObjectPropertyForLevel() should update the object property")
                void testUpdateObjectPropertyForLevel() {
                        final Position position = new Position(1, 1);
                        final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        final ObjectLayer objectLayer = new ObjectLayer(Map.of(position, originalObject));
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        objectLayer,
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        final PlacedObject updatedObject = objectLayerService.updateObjectPropertyForLevel(
                                        LEVEL_ID,
                                        CREATOR_1,
                                        1,
                                        1,
                                        COIN_GOLD);

                        Assertions.assertAll(
                                        () -> Assertions.assertNotEquals(objectLayer.getObjectAt(position),
                                                        updatedObject),
                                        () -> Assertions.assertEquals(
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_GOLD),
                                                        updatedObject));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw a SecurityException if the user is not the creator")
                void testUpdateObjectPropertyForLevelWithWrongUser() {
                        final Position position = new Position(1, 1);
                        final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        final Level level = new Level(
                                        "test-level",
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(position, originalObject)),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(SecurityException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        "not-creator-1",
                                                        1,
                                                        1,
                                                        COIN_GOLD));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an IllegalStateException if the level is published")
                void testUpdateObjectPropertyForLevelWithPublishedLevel() {
                        final Position position = new Position(1, 1);
                        final PlacedObject originalObject = new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER);
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(position, originalObject)),
                                        new ClearCondition(),
                                        new ArrayList<>());
                        level.setPublished(true);

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        CREATOR_1,
                                                        1,
                                                        1,
                                                        COIN_GOLD));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an NoSuchElementException if the level does not exist")
                void testUpdateObjectPropertyForLevelWithMissingLevel() {
                        Mockito.when(levelService.getLevelById(MISSING_LEVEL_ID))
                                        .thenThrow(NoSuchElementException.class);

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        MISSING_LEVEL_ID,
                                                        CREATOR_1,
                                                        1,
                                                        1,
                                                        COIN_GOLD));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an NoSuchElementException if no object exists at the given position")
                void testUpdateObjectPropertyForLevelWithMissingObject() {
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        NoSuchElementException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        CREATOR_1,
                                                        1,
                                                        1,
                                                        COIN_GOLD));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for invalid content")
                void testUpdateObjectPropertyForLevelWithInvalidContent() {
                        final Position position = new Position(1, 1);
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        position,
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        CREATOR_1,
                                                        1,
                                                        1,
                                                        "KEY"));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for invalid coordinates")
                void testUpdateObjectPropertyForLevelWithInvalidCoordinates() {
                        final Position validPosition = new Position(1, 1);
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        validPosition,
                                                        new PlacedObject(ObjectType.BOX, ObjectType.COIN_SILVER))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        CREATOR_1,
                                                        256,
                                                        0,
                                                        COIN_GOLD));
                }

                @Test
                @DisplayName("updateObjectPropertyForLevel() should throw an IllegalArgumentException for an unknown content string")
                void testUpdateObjectPropertyForLevelWithUnknownContentString() {
                        final Position position = new Position(1, 1);
                        final Level level = new Level(
                                        TEST_LEVEL_TITLE,
                                        CREATOR_1,
                                        DESCRIPTION,
                                        new WorldLayer(),
                                        new ObjectLayer(Map.of(
                                                        position, new PlacedObject(ObjectType.BOX, ObjectType.NONE))),
                                        new ClearCondition(),
                                        new ArrayList<>());

                        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(level);

                        Assertions.assertThrows(
                                        IllegalArgumentException.class,
                                        () -> objectLayerService.updateObjectPropertyForLevel(
                                                        LEVEL_ID,
                                                        CREATOR_1,
                                                        1,
                                                        1,
                                                        "NOT_A_VALID_TYPE"));
                }
        }
}
