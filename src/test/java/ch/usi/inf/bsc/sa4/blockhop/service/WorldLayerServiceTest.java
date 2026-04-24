package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileDeleteDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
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
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = WorldLayerService.class)
@DisplayName("The WorldLayer Service")
class WorldLayerServiceTest {

    @Autowired
    private WorldLayerService service;

    @MockitoBean
    private LevelRepository levelRepository = Mockito.mock(LevelRepository.class);

    /// Default user id used in tests
    private static final String USER = "user";

    /// Default level id used in tests
    private static final String LEVEL_ID = "id";

    /// Owner id used in access control tests
    private static final String OWNER = "owner";

    /// Tests for getTileAt behavior.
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

            assertEquals(7, result);

        }

        @Test
        @DisplayName("should throw IllegalArgumentException for out of bound coordinates")
        void throwsIfCoordinatesInvalid() {

            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            final IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.getTileAt(world, pos));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }

    }

    /// Tests for validateCoordinates behavior.
    @Nested
    @DisplayName("validateCoordinates")
    class ValidateCoordinatesTests {
        static Random random = new Random();

        static Stream<Arguments> coordinateProvider() {
            return Stream.of(
                    Arguments.of(new Position(0, 0), true),
                    Arguments.of(new Position(WorldLayer.WIDTH - 1, WorldLayer.HEIGHT - 1), true),
                    Arguments.of(new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT), false),
                    Arguments.of(new Position(random.nextInt(256), random.nextInt(14)), true),
                    Arguments.of(new Position(WorldLayer.WIDTH, 0), false),
                    Arguments.of(new Position(0, WorldLayer.HEIGHT), false));
        }

        @ParameterizedTest(name = "validateCoordinates({0}) should return {1}")
        @MethodSource("coordinateProvider")
        void testValidateCoordinates(Position pos, boolean expected) {
            assertEquals(expected, service.validateCoordinates(pos));
        }

    }


    /// Tests for withTileAt behavior.
    @Nested
    @DisplayName("withTileAt")
    class WithTileAtTests {

        @Test
        @DisplayName("returns a distinct world layer with the new gid")
        void returnUpdatedNewWorldLayer() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(4, 4);

            final WorldLayer updated = service.withTileAt(world, pos, 9);

            assertNotSame(world, updated);
            assertEquals(9, updated.getTile(4, 4));
            assertEquals(0, world.getTile(4, 4));

        }

        @Test
        @DisplayName("throws IllegalArgumentException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);
            final int gid = 14;

            final IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.withTileAt(world, pos, gid));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    /// Tests for withoutTileAt behavior.
    @Nested
    @DisplayName("withoutTileAt")
    class WithoutTileAtTests {

        @Test
        @DisplayName("sets the tile to empty and returns a new world layer")
        void clearsTileAndReturnNewWorldLayer() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(3, 3);

            world.setTile(3, 3, 5);

            final WorldLayer cleared = service.withoutTileAt(world, pos);

            assertNotSame(world, cleared);
            assertEquals(0, cleared.getTile(3, 3));
            assertEquals(5, world.getTile(3, 3));

        }

        @Test
        @DisplayName("throws RuntimeException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            final WorldLayer world = new WorldLayer();
            final Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            final IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.withoutTileAt(world, pos));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    @Nested
    @DisplayName("Level access operations")
    class LevelOperationsTests {

        private Level createLevel(String creatorId) {
            return new Level(
                    "title",
                    creatorId,
                    "desc",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition());
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel updates tile and marks level for recompletion")
        void updateTileSuccess() {

            final String levelId = "level1";
            final String userId = "user1";
            final Position pos = new Position(1, 1);
            final int gid = WorldLayerService.GROUND_GIDS.iterator().next();

            final Level level = createLevel(userId);
            level.setPublished(false);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.updateWorldLayerTileForLevel(levelId, userId, pos, gid);

            assertEquals(gid, result.getTile(1, 1));

            assertTrue(level.needsRecompletionBeforePublish());

            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws NoSuchElementException if level not found")
        void updateTileLevelNotFound() {

            Mockito.when(levelRepository.findById("missing"))
                    .thenReturn(java.util.Optional.empty());

            final Position pos = new Position(0, 0);

            assertThrows(NoSuchElementException.class,
                    () -> service.updateWorldLayerTileForLevel("missing", USER, pos, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalStateException if level is published")
        void updateTilePublishedLevel() {

            final Level level = createLevel(USER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));
            final Position pos = new Position(0, 0);
            assertThrows(IllegalStateException.class,
                    () -> service.updateWorldLayerTileForLevel(LEVEL_ID, USER, pos, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws SecurityException if user is not owner")
        void updateTileNotOwner() {

            final Level level = createLevel(OWNER);
            level.setPublished(false);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));
            final Position pos = new Position(0, 0);
            assertThrows(SecurityException.class,
                    () -> service.updateWorldLayerTileForLevel(LEVEL_ID, "otherUser", pos, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if coordinates invalid")
        void updateTileInvalidCoordinates() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            final Position invalid = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            assertThrows(IllegalArgumentException.class,
                    () -> service.updateWorldLayerTileForLevel(LEVEL_ID, USER, invalid, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if gid is invalid")
        void updateTileInvalidGid() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            final Position pos = new Position(0, 0);
            assertThrows(IllegalArgumentException.class,
                    () -> service.updateWorldLayerTileForLevel(LEVEL_ID, USER, pos, 60));
        }

        @Test
        @DisplayName("getWorldLayerForLevel returns layer if user is owner")
        void getWorldLayerAsOwner() {

            final Level level = createLevel(USER);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            final WorldLayer result = service.getWorldLayerForLevel(LEVEL_ID, USER);

            assertNotNull(result);
        }

        @Test
        @DisplayName("getWorldLayerForLevel does not return layer if published")
        void getWorldLayerPublished() {

            final Level level = createLevel(OWNER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            assertThrows(IllegalStateException.class, () -> service.getWorldLayerForLevel(LEVEL_ID, "otherUser"));
        }

        @Test
        @DisplayName("getWorldLayerForLevel throws if access denied")
        void getWorldLayerAccessDenied() {

            final Level level = createLevel(OWNER);
            level.setPublished(false);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            assertThrows(SecurityException.class, () -> service.getWorldLayerForLevel(LEVEL_ID, "otherUser"));
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel clears tile and saves")
        void clearTileSuccess() {

            final Level level = createLevel(USER);
            level.setPublished(false);

            final WorldLayer initial = level.getWorldLayer();
            initial.setTile(2, 2, 5);
            level.setWorldLayer(initial);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            service.clearWorldLayerTileForLevel(LEVEL_ID, new WorldTileDeleteDTO(2, 2), USER);

            final WorldLayer updated = level.getWorldLayer();

            assertEquals(0, updated.getTile(2, 2));
            assertTrue(level.needsRecompletionBeforePublish());
            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStateException if not owner")
        void clearTileNotOwner() {

            final Level level = createLevel(OWNER);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, 0);
            assertThrows(SecurityException.class, () -> service.clearWorldLayerTileForLevel(LEVEL_ID, dto, USER));
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStateexception if published")
        void clearTilePublished() {

            final Level level = createLevel(USER);
            level.setPublished(true);

            Mockito.when(levelRepository.findById(LEVEL_ID))
                    .thenReturn(java.util.Optional.of(level));

            final WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, 0);
            assertThrows(IllegalStateException.class, () -> service.clearWorldLayerTileForLevel(LEVEL_ID, dto, USER));
        }
    }

}
