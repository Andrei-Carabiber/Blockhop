package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.WorldLayerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorldLayerServiceTest {

    private final WorldLayerRepository worldLayerRepository = mock(WorldLayerRepository.class);
    private final WorldLayerService worldLayerService = new WorldLayerService(worldLayerRepository);

    @Nested
    @DisplayName("getTileAtById")
    class getTileAtByIdTests {

        @Test
        @DisplayName("returns the tile gid when the world layer exists and the coordinates are valid")
        void returnsTileGid() {
            Position pos = new Position(1, 2);
            String worldId = "world1";

            WorldLayer world = mock(WorldLayer.class);

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.of(world));
            when(world.getTile(1, 2)).thenReturn(42);

            int result = worldLayerService.getTileAtById(pos, worldId);

            assertEquals(42, result);
            verify(world).getTile(1, 2);
        }

        @Test
        @DisplayName("throws RuntimeException if world layer id does not exist")
        void throwsIfWorldLayerNotFound() {
            Position pos = new Position(1, 1);
            String worldId = "missing";

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> worldLayerService.getTileAtById(pos, worldId));
            assertEquals("WorldLayer not found with Id: " + worldId, exception.getMessage());
            verify(worldLayerRepository).findById(worldId);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for out of bound coordinates")
        void throwsIfCoordinatesInvalid() {
            Position pos = new Position(WorldLayer.WIDTH, WorldLayer.HEIGHT);

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> worldLayerService.getTileAtById(pos, "world"));

            assertEquals("Position outside of bounds of world layer", exception.getMessage());

        }

    }

    @Nested
    @DisplayName("validateCoordinates")
    class validateCoordinatesTests {

        @Test
        @DisplayName("doesn't throw for valid coordinates")
        void validCoordinates() {
            assertDoesNotThrow(() -> worldLayerService.validateCoordinates(0, 0));
        }

        @Test
        @DisplayName("throws IllegalArgumentException for negative coordinates")
        void negativeCoordinates() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> worldLayerService.validateCoordinates(-1, -1));
            assertEquals("Position outside of bounds of world layer", exception.getMessage());
        }

        @Test
        @DisplayName("throws IllegalArgumentException when coordinates exceed bounds")
        void coordinatesOutOfBounds() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> worldLayerService.validateCoordinates(WorldLayer.WIDTH, WorldLayer.HEIGHT));
            assertEquals("Position outside of bounds of world layer", exception.getMessage());
        }

    }

    @Nested
    @DisplayName("setTileAt")
    class setTileAtTests {

        @Test
        @DisplayName("updates the tile and saves the world layer")
        void updatesTileAndSavesWorldLayer() {
            Position pos = new Position(2, 2);
            String worldId = "world1";

            WorldLayer world = new WorldLayer();

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.of(world));

            worldLayerService.setTileAt(pos, worldId, 7);

            assertEquals(7, world.getTile(2, 2));
            verify(worldLayerRepository).save(world);
        }

        @Test
        @DisplayName("throws RuntimeException if world layer does not exist")
        void throwsIfWorldLayerMissing() {
            Position pos = new Position(1, 1);
            String worldId = "missing";

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> worldLayerService.setTileAt(pos, worldId, 5));

            assertEquals("WorldLayer not found with Id: " + worldId, exception.getMessage());
        }
    }

    @Nested
    @DisplayName("clearTileAt")
    class clearTileAtTests {

        @Test
        @DisplayName("sets the tile to empty and saves the world layer")
        void clearsTileAndSavesWorldLayer() {
            Position pos = new Position(3, 3);
            String worldId = "world1";

            WorldLayer world = new WorldLayer();
            world.setTile(3, 3, 9);

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.of(world));

            worldLayerService.clearTileAt(pos, worldId);

            assertEquals(0, world.getTile(3, 3));
            verify(worldLayerRepository).save(world);
        }

        @Test
        @DisplayName("throws RuntimeException if world layer does not exist")
        void throwsIfWorldLayerMissing() {
            Position pos = new Position(1, 1);
            String worldId = "missing";

            when(worldLayerRepository.findById(worldId)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class,
                    () -> worldLayerService.clearTileAt(pos, worldId));

            assertEquals("WorldLayer not found with Id: " + worldId, exception.getMessage());
        }
    }

}
