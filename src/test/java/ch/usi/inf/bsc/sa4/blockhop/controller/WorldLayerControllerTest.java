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
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

///
/// Unit tests for the WorldLayerController.
/// Verifies HTTP endpoints for updating,
/// retrieving, and clearing world layer tiles.
///
@WebMvcTest(WorldLayerController.class)
@DisplayName("The worldLayer controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
class WorldLayerControllerTest {

    /// Constant for the level ID used across tests.
    private static final String LEVEL_ID = "level-123";

    /// Constant for the simulated user ID.
    private static final String USER_ID = "User1";

    /// The OAuth2 subject attribute key.
    private static final String SUB = "sub";

    /// The URL template for the world layer tile endpoint.
    private static final String TILE_URL = "/levels/{id}/world-layer/tile";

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

    /// Entry point for Spring MVC testing.
    @Autowired
    private MockMvc mockMvc;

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

            mockMvc.perform(patch(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_UPDATE_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[5][4]").value(42));

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testPatchWorldLayerTile403() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new SecurityException());

            mockMvc.perform(patch(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_UPDATE_BODY))
                    .andExpect(status().isForbidden());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 400 BAD REQUEST for invalid input")
        void testPatchWorldLayerTile400() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new IllegalArgumentException());

            mockMvc.perform(patch(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_UPDATE_BODY))
                    .andExpect(status().isBadRequest());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 404 NOT FOUND when level does not exist")
        void testPatchWorldLayerTile404() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42)
            )).thenThrow(new NoSuchElementException());

            mockMvc.perform(patch(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_UPDATE_BODY))
                    .andExpect(status().isNotFound());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID), eq(USER_ID), any(Position.class), eq(42));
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

            mockMvc.perform(get("/levels/{id}/world-layer", LEVEL_ID)
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[3][2]").value(17));

            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }

        @Test
        @DisplayName("GET /levels/{id}/world-layer should return 404 NOT FOUND when the level does not exist")
        void testGetWorldLayer404() throws Exception {
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/{id}/world-layer", LEVEL_ID)
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID))))
                    .andExpect(status().isNotFound());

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

            mockMvc.perform(delete(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_DELETE_BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[5][4]").value(0));

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testDeleteWorldLayerTile403() throws Exception {
            doThrow(new SecurityException()).when(worldLayerService)
                    .clearWorldLayerTileForLevel(eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));

            mockMvc.perform(delete(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_DELETE_BODY))
                    .andExpect(status().isForbidden());

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should return 400 BAD REQUEST for invalid input")
        void testDeleteWorldLayerTile400() throws Exception {
            doThrow(new IllegalArgumentException()).when(worldLayerService)
                    .clearWorldLayerTileForLevel(eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));

            mockMvc.perform(delete(TILE_URL, LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put(SUB, USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TILE_DELETE_BODY))
                    .andExpect(status().isBadRequest());

            verify(worldLayerService).clearWorldLayerTileForLevel(
                    eq(LEVEL_ID), any(WorldTileDeleteDTO.class), eq(USER_ID));
        }
    }
}