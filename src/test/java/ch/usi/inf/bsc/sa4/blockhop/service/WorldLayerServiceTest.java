package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldLayerBatchOperationDTO;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileDeleteDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.NoSuchElementException;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import java.util.ArrayList;

import org.junit.jupiter.api.Assertions;

///
///Tests for the WorldLayerService class.
///
@SpringBootTest
@DisplayName("In the WorldLayer Service class")
class WorldLayerServiceTest {

    ///
    /// The layer to get the width and height.
    ///
    private static final WorldLayer WORLD_LAYER = new WorldLayer();

    ///
    /// Owner of the level.
    ///
    private static final String OWNER = "owner";

    ///
    /// Generic user ID used in tests.
    ///
    private static final String USER = "user";

    /// Generic level ID used in batch operation tests.
    private static final String LEVEL_ID = "level1";

    /// Generic missing level ID used in negative tests.
    private static final String MISSING_LEVEL_ID = "missing";

    /// Operation type used to update a tile in batch requests.
    private static final String UPDATE_OPERATION = "update";

    /// Operation type used to remove a tile in batch requests.
    private static final String REMOVE_OPERATION = "remove";

    /// The service used to manage world layer operations.
    @Autowired
    private WorldLayerService service;
    
    ///
    /// Mock for LevelRepository.
    ///
    @MockitoBean
    private LevelRepository levelRepository;

    ///
    /// Mock for AttemptRepository.
    ///
    @MockitoBean
    private AttemptRepository attemptRepository;

    ///
    /// Mock for LevelService.
    ///
    @MockitoBean
    private LevelService levelService;

    private Level createLevel(final String creatorId) {
        return new Level(
                "title",
                creatorId,
                "desc",
                new WorldLayer(),
                new ObjectLayer(),
                new ClearCondition(),
                new ArrayList<>());
    }

    ///
    /// Test class for getTileAtById.
    ///
    @Nested
    @DisplayName("getTileAtById")
    class GetTileAtByIdTests {

        @Test
        @DisplayName("returns the tile gid when the coordinates are valid")
        void returnsTileGid() {

            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(2, 3);

            world.setTile(2, 3, 7);

            final int result = service.getTileAt(world, pos);

            Assertions.assertEquals(7, result);

        }

        @Test
        @DisplayName("should throw IllegalArgumentException for out of bound coordinates")
        void throwsIfCoordinatesInvalid() {

            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(world.getWidth(), world.getHeight());

            final IllegalArgumentException exception = Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.getTileAt(world, pos));

            Assertions.assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }

    }

    ///
    /// Test class for validateCoordinates.
    ///
    @Nested
    @DisplayName("validateCoordinates")
    class ValidateCoordinatesTests {
        ///
        /// Random number generator for testing.
        ///
        private static final Random RANDOM = new Random();

        private static Stream<Arguments> coordinateProvider() {
            return Stream.of(
                    Arguments.of(new Position(0, 0), Boolean.TRUE),
                    Arguments.of(new Position(WORLD_LAYER.getWidth() - 1, WORLD_LAYER.getHeight() - 1), Boolean.TRUE),
                    Arguments.of(new Position(WORLD_LAYER.getWidth(), WORLD_LAYER.getHeight()), Boolean.FALSE),
                    Arguments.of(new Position(RANDOM.nextInt(256), RANDOM.nextInt(14)), Boolean.TRUE),
                    Arguments.of(new Position(WORLD_LAYER.getWidth(), 0), Boolean.FALSE),
                    Arguments.of(new Position(0, WORLD_LAYER.getHeight()), Boolean.FALSE));
        }

        @ParameterizedTest(name = "validateCoordinates({0}) should return {1}")
        @MethodSource("coordinateProvider")
        void testValidateCoordinates(final Position pos, final boolean expected) {
            Assertions.assertEquals(expected, service.validateCoordinates(pos));
        }
    }

    ///
    /// Test class for setTileAt.
    ///
    @Nested
    @DisplayName("setTileAt")
    class SetTileAtTests {

        @Test
        @DisplayName("returns a distinct world layer with the new gid")
        void returnUpdatedNewWorldLayer() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(4, 4);

            final WorldLayer updated = service.withTileAt(world, pos, 9);

            Assertions.assertAll(
                    () -> Assertions.assertNotSame(world, updated),
                    () -> Assertions.assertEquals(9, updated.getTile(4, 4)),
                    () -> Assertions.assertEquals(0, world.getTile(4, 4)));

        }

        @Test
        @DisplayName("throws IllegalArgumentException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(world.getWidth(), world.getHeight());
            final int gid = 14;

            final IllegalArgumentException exception = Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.withTileAt(world, pos, gid));

            Assertions.assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    ///
    /// Test class for clearTileAt.
    ///
    @Nested
    @DisplayName("clearTileAt")
    class ClearTileAtTests {

        @Test
        @DisplayName("sets the tile to empty and returns a new world layer")
        void clearsTileAndReturnNewWorldLayer() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(3, 3);

            world.setTile(3, 3, 5);

            final WorldLayer cleared = service.withoutTileAt(world, pos);

            Assertions.assertAll(
                    () -> Assertions.assertNotSame(world, cleared),
                    () -> Assertions.assertEquals(0, cleared.getTile(3, 3)),
                    () -> Assertions.assertEquals(5, world.getTile(3, 3)));

        }

        @Test
        @DisplayName("throws RuntimeException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(world.getWidth(), world.getHeight());

            final IllegalArgumentException exception = Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.withoutTileAt(world, pos));

            Assertions.assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    ///
    /// Test class for level operations.
    ///
    @Nested
    @DisplayName("Level access operations")
    class LevelOperationsTests {

        @Test
        @DisplayName("updateWorldLayerTileForLevel updates tile and marks level for recompletion")
        void updateTileSuccess() {

            final String levelId = LEVEL_ID;
            final String userId = "user1";
            final Position pos = new Position(1, 1);
            final int gid = WorldLayerService.GROUND_GIDS.iterator().next();

            final Level level = createLevel(userId);
            level.setPublished(false);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.updateWorldLayerTileForLevel(levelId, userId, pos, gid);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(gid, result.getTile(1, 1)),
                    () -> Assertions.assertTrue(level.needsRecompletionBeforePublish()));

            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws NoSuchElementException if level not found")
        void updateTileLevelNotFound() {

            Mockito.when(levelRepository.findById(MISSING_LEVEL_ID))
                    .thenReturn(java.util.Optional.empty());

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> service.updateWorldLayerTileForLevel(MISSING_LEVEL_ID, USER, new Position(0, 0), 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalStateException if level is published")
        void updateTilePublishedLevel() {

            final Level level = createLevel(USER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(IllegalStateException.class,
                    () -> service.updateWorldLayerTileForLevel("id", USER, new Position(0, 0), 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws SecurityException if user is not owner")
        void updateTileNotOwner() {

            final Level level = createLevel(OWNER);
            level.setPublished(false);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(SecurityException.class,
                    () -> service.updateWorldLayerTileForLevel("id", "otherUser", new Position(0, 0), 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if coordinates invalid")
        void updateTileInvalidCoordinates() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            final Position invalid = new Position(WORLD_LAYER.getWidth(), WORLD_LAYER.getHeight());

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> service.updateWorldLayerTileForLevel("id", USER, invalid, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if gid is invalid")
        void updateTileInvalidGid() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> service.updateWorldLayerTileForLevel("id", USER, new Position(0, 0), 60));
        }

        @Test
        @DisplayName("getWorldLayerForLevel returns layer if user is owner")
        void getWorldLayerAsOwner() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.getWorldLayerForLevel("id", USER);

            Assertions.assertNotNull(result);
        }

        @Test
        @DisplayName("getWorldLayerForLevel does not return layer if published")
        void getWorldLayerPublished() {

            final Level level = createLevel(OWNER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(IllegalStateException.class,
                    () -> service.getWorldLayerForLevel("id", "otherUser"));
        }

        @Test
        @DisplayName("getWorldLayerForLevel throws if access denied")
        void getWorldLayerAccessDenied() {

            final Level level = createLevel(OWNER);
            level.setPublished(false);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(SecurityException.class, () -> service.getWorldLayerForLevel("id", "otherUser"));
        }

        @Test
        @DisplayName("getWorldLayerForLevel throws NoSuchElementException if level not found")
        void getWorldLayerLevelNotFound() {

            Mockito.when(levelRepository.findById(MISSING_LEVEL_ID))
                    .thenReturn(java.util.Optional.empty());

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> service.getWorldLayerForLevel(MISSING_LEVEL_ID, USER));
        }

        @Test
        @DisplayName("getWorldLayerForLevel returns layer if unpublished and user is creator")
        void getWorldLayerUnpublishedAsCreator() {

            final Level level = createLevel(USER);
            level.setPublished(false);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.getWorldLayerForLevel("id", USER);

            Assertions.assertNotNull(result);
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel clears tile and saves")
        void clearTileSuccess() {

            final Level level = createLevel(USER);
            level.setPublished(false);

            // defensive copy
            final WorldLayer initial = level.getWorldLayer();
            initial.setTile(2, 2, 5);
            level.setWorldLayer(initial);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            service.clearWorldLayerTileForLevel("id", new WorldTileDeleteDTO(2, 2), USER);

            final WorldLayer updated = level.getWorldLayer();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(0, updated.getTile(2, 2)),
                    () -> Assertions.assertTrue(level.needsRecompletionBeforePublish()));

            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStateException if not owner")
        void clearTileNotOwner() {

            final Level level = createLevel(OWNER);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(SecurityException.class,
                    () -> service.clearWorldLayerTileForLevel("id", new WorldTileDeleteDTO(0, 0), USER));
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStatException if published")
        void clearTilePublished() {

            final Level level = createLevel(USER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(IllegalStateException.class,
                    () -> service.clearWorldLayerTileForLevel("id", new WorldTileDeleteDTO(0, 0), USER));
        }
    }

    ///
    /// Test class for applying multiple world layer operations at once.
    ///
    @Nested
    @DisplayName("World layer batch operations")
    class BatchOperationsTests {

        @Test
        @DisplayName("applyWorldLayerBatchForLevel applies ordered operations and saves once")
        void applyBatchUpdatesAndSavesOnce() {
            final String levelId = LEVEL_ID;
            final String userId = "user1";
            final Level level = createLevel(userId);
            final WorldLayer initialWorldLayer = level.getWorldLayer();
            initialWorldLayer.setTile(2, 2, 33);
            level.setWorldLayer(initialWorldLayer);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.applyWorldLayerBatchForLevel(
                    levelId,
                    userId,
                    List.of(
                            new WorldLayerBatchOperationDTO(UPDATE_OPERATION, 1, 1, 33),
                            new WorldLayerBatchOperationDTO(REMOVE_OPERATION, 2, 2, null)));

            Assertions.assertAll(
                    () -> Assertions.assertEquals(33, result.getTile(1, 1)),
                    () -> Assertions.assertEquals(0, result.getTile(2, 2)));
            Mockito.verify(attemptRepository).deleteByUserIdAndLevelId(userId, levelId);
            Mockito.verify(levelService).needsRecompletionBeforePublish(level, userId);
            Mockito.verify(levelRepository, Mockito.times(1)).save(level);
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel skips saving when there are no operations")
        void applyBatchWithoutOperationsDoesNotSave() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.applyWorldLayerBatchForLevel(levelId, USER, List.of());

            Assertions.assertNotNull(result);
            Mockito.verify(attemptRepository, Mockito.never()).deleteByUserIdAndLevelId(USER, levelId);
            Mockito.verify(levelService, Mockito.never()).needsRecompletionBeforePublish(level, USER);
            Mockito.verify(levelRepository, Mockito.never()).save(Mockito.any(Level.class));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel skips saving when operations are null")
        void applyBatchWithNullOperationsDoesNotSave() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.applyWorldLayerBatchForLevel(levelId, USER, null);

            Assertions.assertEquals(level.getWorldLayer(), result);
            Mockito.verify(attemptRepository, Mockito.never()).deleteByUserIdAndLevelId(USER, levelId);
            Mockito.verify(levelService, Mockito.never()).needsRecompletionBeforePublish(level, USER);
            Mockito.verify(levelRepository, Mockito.never()).save(Mockito.any(Level.class));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel throws when the level is published")
        void applyBatchRejectsPublishedLevel() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalStateException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(UPDATE_OPERATION, 1, 1, 33))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel throws when the user is not the creator")
        void applyBatchRejectsNonCreator() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(OWNER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    SecurityException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(UPDATE_OPERATION, 1, 1, 33))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel rejects operations without a type")
        void applyBatchRejectsMissingOperationType() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(null, 1, 1, 33))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel rejects invalid tile coordinates")
        void applyBatchRejectsInvalidCoordinates() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(
                                    UPDATE_OPERATION,
                                    WORLD_LAYER.getWidth(),
                                    1,
                                    33))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel rejects update operations without a gid")
        void applyBatchRejectsMissingGid() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(UPDATE_OPERATION, 1, 1, null))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel rejects unsupported tile grids")
        void applyBatchRejectsUnsupportedGid() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO(UPDATE_OPERATION, 1, 1, 999))));
        }

        @Test
        @DisplayName("applyWorldLayerBatchForLevel rejects unsupported operation types")
        void applyBatchRejectsUnsupportedOperationType() {
            final String levelId = LEVEL_ID;
            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> service.applyWorldLayerBatchForLevel(
                            levelId,
                            USER,
                            List.of(new WorldLayerBatchOperationDTO("paint", 1, 1, 33))));
        }
    }

}
