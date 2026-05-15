package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.WorldTileDeleteDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.WorldLayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

///
/// Unit tests for the WorldLayerController.
/// Verifies HTTP endpoints for updating,
/// retrieving, and clearing world layer tiles.
///
@WebMvcTest(WorldLayerController.class)
@DisplayName("The worldLayer controller")

@Import({SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class})
class WorldLayerControllerTest {

    /// Constant for the level ID used across tests.
    private static final String LEVEL_ID = "level-123";

    /// Constant for the simulated user ID.
    private static final String USER_ID = "User1";

    /// The URL template for the world layer tile endpoint.
    private static final String TILE_URL = "/levels/{id}/world-layer/tile";

    /// The URL template for the world layer batch endpoint.
    private static final String BATCH_URL = "/levels/{id}/world-layer/batch";

    /// The JSON body used for tile update requests.
    private static final String TILE_UPDATE_BODY = """
            {
              "pos": { "x": 4, "y": 5 },
              "gid": 42
            }
            """;

    /// The JSON body used for tile delete requests.
    private static final String TILE_DELETE_BODY = """
            {
              "x": 4,
              "y": 5
            }
            """;

    /// The JSON body used for batch world layer requests.
    private static final String BATCH_BODY = """
            {
              "operations": [
                { "type": "update", "x": 4, "y": 5, "gid": 42 },
                { "type": "remove", "x": 6, "y": 5 }
              ]
            }
            """;

    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// Mocked service to avoid real business logic execution.
    @MockitoBean
    private WorldLayerService worldLayerService;

    ///
    /// Helper method to create a world layer with a specific tile.
    ///
    /// @param x   the x coordinate
    /// @param y   the y coordinate
    /// @param gid the tile GID to set
    /// @return a WorldLayer with the given tile set
    ///
    private WorldLayer createWorldLayerWithTile(final int x, final int y, final int gid) {
        final WorldLayer worldLayer = new WorldLayer();
        worldLayer.setTile(x, y, gid);
        return worldLayer;
    }

    ///
    /// Tests for the tile update operation.
    ///
    @Nested
    @DisplayName("When updating a tile")
            /* default */ class WhenUpdatingATile {

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should update a tile and return 200 OK")
        void testPatchWorldLayerTile200() throws Exception {
            final WorldLayer updatedWorldLayer = createWorldLayerWithTile(4, 5, 42);

            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenReturn(updatedWorldLayer);

            authenticatedClients.authenticatedClient(USER_ID)
                    .patch().uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_UPDATE_BODY)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.tiles[5][4]").isEqualTo(42);

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testPatchWorldLayerTile403() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER_ID)
                    .patch().uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_UPDATE_BODY)
                    .exchange()
                    .expectStatus().isForbidden();

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 400 BAD REQUEST for invalid input")
        void testPatchWorldLayerTile400() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new IllegalArgumentException());

            authenticatedClients.authenticatedClient(USER_ID)
                    .patch().uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_UPDATE_BODY)
                    .exchange()
                    .expectStatus().isBadRequest();

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 404 NOT FOUND when level does not exist")
        void testPatchWorldLayerTile404() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER_ID)
                    .patch().uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_UPDATE_BODY)
                    .exchange()
                    .expectStatus().isNotFound();

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }
    }

    ///
    /// Tests for saving several tile edits at once.
    ///
    @Nested
    @DisplayName("When saving a world layer batch")
            /* default */ class WhenSavingAWorldLayerBatch {

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/batch should save operations and return 204 No Content")
        void testPatchWorldLayerBatch204() throws Exception {
            when(worldLayerService.applyWorldLayerBatchForLevel(eq(LEVEL_ID), eq(USER_ID), any()))
                    .thenReturn(new WorldLayer());

            authenticatedClients.authenticatedClient(USER_ID)
                    .patch().uri(BATCH_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(BATCH_BODY)
                    .exchange()
                    .expectStatus().isNoContent();

            verify(worldLayerService).applyWorldLayerBatchForLevel(eq(LEVEL_ID), eq(USER_ID), any());
        }
    }

    ///
    /// Tests for retrieving the world layer.
    ///
    @Nested
    @DisplayName("When getting a world layer")
            /* default */ class WhenGettingWorldLayer {

        @Test
        @DisplayName("GET /levels/{id}/world-layer should return the world layer with 200 OK")
        void testGetWorldLayer200() throws Exception {
            final WorldLayer worldLayer = createWorldLayerWithTile(2, 3, 17);
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenReturn(worldLayer);

            authenticatedClients.authenticatedClient(USER_ID)
                    .get().uri("/levels/{id}/world-layer", LEVEL_ID)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.tiles[3][2]").isEqualTo(17);

            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }

        @Test
        @DisplayName("GET /levels/{id}/world-layer should return 404 NOT FOUND when the level does not exist")
        void testGetWorldLayer404() throws Exception {
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER_ID)
                    .get().uri("/levels/{id}/world-layer", LEVEL_ID)
                    .exchange()
                    .expectStatus().isNotFound();

            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }
    }

    ///
    /// Tests for clearing tile data.
    ///
    @Nested
    @DisplayName("When clearing a tile")
            /* default */ class WhenClearingATile {

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should clear a tile and return 200 OK")
        void testDeleteWorldLayerTile200() throws Exception {
            final WorldLayer updatedWorldLayer = new WorldLayer();

            when(worldLayerService.clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID)))
                    .thenReturn(updatedWorldLayer);

            authenticatedClients.authenticatedClient(USER_ID)
                    .method(HttpMethod.DELETE).uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_DELETE_BODY)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.tiles[5][4]").isEqualTo(0);

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testDeleteWorldLayerTile403() throws Exception {
            doThrow(new SecurityException()).when(worldLayerService)
                    .clearWorldLayerTileForLevel(eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));

            authenticatedClients.authenticatedClient(USER_ID)
                    .method(HttpMethod.DELETE).uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_DELETE_BODY)
                    .exchange()
                    .expectStatus().isForbidden();

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should return 400 BAD REQUEST for invalid input")
        void testDeleteWorldLayerTile400() throws Exception {
            doThrow(new IllegalArgumentException()).when(worldLayerService)
                    .clearWorldLayerTileForLevel(eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));

            authenticatedClients.authenticatedClient(USER_ID)
                    .method(HttpMethod.DELETE).uri(TILE_URL, LEVEL_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(TILE_DELETE_BODY)
                    .exchange()
                    .expectStatus().isBadRequest();

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }
    }
}
