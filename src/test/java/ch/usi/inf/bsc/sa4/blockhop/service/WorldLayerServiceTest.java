package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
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


import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("The WorldLayer Service")
class WorldLayerServiceTest {


    @Autowired
    private WorldLayerService service;


    private final LevelRepository levelRepository = Mockito.mock(LevelRepository.class);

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
    @DisplayName("setTileAt")
    class setTileAtTests {

        @Test
        @DisplayName("returns a distinct world layer with the new gid")
        void returnUpdatedNewWorldLayer() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(4, 4);
            int gid = 9;

            WorldLayer updated = service.setTileAt(world, pos, 9);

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
                    () -> service.setTileAt(world, pos, gid));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

    @Nested
    @DisplayName("clearTileAt")
    class clearTileAtTests {

        @Test
        @DisplayName("sets the tile to empty and returns a new world layer")
        void clearsTileAndReturnNewWorldLayer() {
            WorldLayer world = new WorldLayer();
            Position pos = new Position(3, 3);

            world.setTile(3, 3, 5);

            WorldLayer cleared = service.clearTileAt(world, pos);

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
                    () -> service.clearTileAt(world, pos));

            assertEquals("Position " + pos + " is outside the map boundaries.", exception.getMessage());

        }
    }

}
