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

    @Nested
    @DisplayName("getTileAtById")
    class getTileAtByIdTests {

        @Test
        @DisplayName("returns the tile gid when the coordinates are valid")
        void returnsTileGid() {

            WorldLayer world = new WorldLayer();
            Position pos = new Position(2, 3);

            world.setTile(2, 3, 7);

            int result = service.getTileAt(world, pos);

            assertEquals(7, result);

        }

        @Test
        @DisplayName("should throw IllegalArgumentException for out of bound coordinates")
        void throwsIfCoordinatesInvalid() {

            WorldLayer world = new WorldLayer();
            Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.getTileAt(world, pos));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }

    }

    @Nested
    @DisplayName("validateCoordinates")
    class validateCoordinatesTests {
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

    @Nested
    @DisplayName("withTileAt")
    class withTileAtTests {

        @Test
        @DisplayName("returns a distinct world layer with the new gid")
        void returnUpdatedNewWorldLayer() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(4, 4);

            WorldLayer updated = service.withTileAt(world, pos, 9);

            assertNotSame(world, updated);
            assertEquals(9, updated.getTile(4, 4));
            assertEquals(0, world.getTile(4, 4));

        }

        @Test
        @DisplayName("throws IllegalArgumentException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);
            int gid = 14;

            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.withTileAt(world, pos, gid));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    @Nested
    @DisplayName("withoutTileAt")
    class withoutTileAtTests {

        @Test
        @DisplayName("sets the tile to empty and returns a new world layer")
        void clearsTileAndReturnNewWorldLayer() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(3, 3);

            world.setTile(3, 3, 5);

            WorldLayer cleared = service.withoutTileAt(world, pos);

            assertNotSame(world, cleared);
            assertEquals(0, cleared.getTile(3, 3));
            assertEquals(5, world.getTile(3, 3));

        }

        @Test
        @DisplayName("throws RuntimeException if coordinates are invalid")
        void throwsIfCoordinatesInvalid() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            IllegalArgumentException exception = assertThrows(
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
                    new ClearCondition()
            );
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel updates tile and marks level for recompletion")
        void updateTileSuccess() {

            String levelId = "level1";
            String userId = "user1";
            Position pos = new Position(1, 1);
            int gid = WorldLayerService.GROUND_GIDS.iterator().next();

            Level level = createLevel(userId);
            level.setPublished(false);

            Mockito.when(levelRepository.findById(levelId))
                    .thenReturn(java.util.Optional.of(level));

            WorldLayer result = service.updateWorldLayerTileForLevel(levelId, userId, pos, gid);

            assertEquals(gid, result.getTile(1, 1));


            assertTrue(level.needsRecompletionBeforePublish());

            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws NoSuchElementException if level not found")
        void updateTileLevelNotFound() {

            Mockito.when(levelRepository.findById("missing"))
                    .thenReturn(java.util.Optional.empty());

            Position pos = new Position(0, 0);

assertThrows(NoSuchElementException.class, () ->
    service.updateWorldLayerTileForLevel("missing", "user", pos, 1));}

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalStateException if level is published")
        void updateTilePublishedLevel() {

            Level level = createLevel("user");
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));
            Position pos = new Position(0, 0);
            assertThrows(IllegalStateException.class, () ->
                    service.updateWorldLayerTileForLevel("id", "user", pos, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws SecurityException if user is not owner")
        void updateTileNotOwner() {

            Level level = createLevel("owner");
            level.setPublished(false);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));
            Position pos = new Position(0, 0);
            assertThrows(SecurityException.class, () ->
                    service.updateWorldLayerTileForLevel("id", "otherUser", pos, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if coordinates invalid")
        void updateTileInvalidCoordinates() {

            Level level = createLevel("user");

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Position invalid = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            assertThrows(IllegalArgumentException.class, () ->
                    service.updateWorldLayerTileForLevel("id", "user", invalid, 1));
        }

        @Test
        @DisplayName("updateWorldLayerTileForLevel throws IllegalArgumentException if gid is invalid")
        void updateTileInvalidGid() {

            Level level = createLevel("user");

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            Position pos = new Position(0, 0);
            assertThrows(IllegalArgumentException.class, () ->
                    service.updateWorldLayerTileForLevel("id", "user", pos, 60));
        }

        @Test
        @DisplayName("getWorldLayerForLevel returns layer if user is owner")
        void getWorldLayerAsOwner() {

            Level level = createLevel("user");

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            WorldLayer result = service.getWorldLayerForLevel("id", "user");

            assertNotNull(result);
        }

        @Test
        @DisplayName("getWorldLayerForLevel does not return layer if published")
        void getWorldLayerPublished() {

            Level level = createLevel("owner");
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            assertThrows(IllegalStateException.class, () -> service.getWorldLayerForLevel("id", "otherUser"));
        }

        @Test
        @DisplayName("getWorldLayerForLevel throws if access denied")
        void getWorldLayerAccessDenied() {

            Level level = createLevel("owner");
            level.setPublished(false);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            assertThrows(SecurityException.class, () ->
                    service.getWorldLayerForLevel("id", "otherUser"));
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel clears tile and saves")
        void clearTileSuccess() {

            Level level = createLevel("user");
            level.setPublished(false);

           // defensive copy
            WorldLayer initial = level.getWorldLayer();
            initial.setTile(2, 2, 5);
            level.setWorldLayer(initial);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            service.clearWorldLayerTileForLevel("id", new WorldTileDeleteDTO(2, 2), "user");

            WorldLayer updated = level.getWorldLayer();

            assertEquals(0, updated.getTile(2, 2));
            assertTrue(level.needsRecompletionBeforePublish());
            Mockito.verify(levelRepository).save(level);
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStateException if not owner")
        void clearTileNotOwner() {

            Level level = createLevel("owner");

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, 0);
            assertThrows(SecurityException.class, () ->
                    service.clearWorldLayerTileForLevel("id", dto, "user"));
        }

        @Test
        @DisplayName("clearWorldLayerTileForLevel throws IllegalStateexception if published")
        void clearTilePublished() {

            Level level = createLevel("user");
            level.setPublished(true);

            Mockito.when(levelRepository.findById("id"))
                    .thenReturn(java.util.Optional.of(level));

            WorldTileDeleteDTO dto = new WorldTileDeleteDTO(0, 0);
            assertThrows(IllegalStateException.class, () ->
                    service.clearWorldLayerTileForLevel("id", dto, "user"));
        }
    }












}
