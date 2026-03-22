package ch.usi.inf.bsc.sa4.blockhop.controller;


import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.exception.GlobalExceptionHandler;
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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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

@WebMvcTest(WorldLayerController.class)
@DisplayName("The worldLayer controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class WorldLayerControllerTest {

    private static final String LEVEL_ID = "level-123";
    private static final String USER_ID = "User1";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorldLayerService worldLayerService;

    private WorldLayer createWorldLayerWithTile(int x, int y, int gid) {
        WorldLayer worldLayer = new WorldLayer();
        worldLayer.setTile(x, y, gid);
        return worldLayer;
    }



    @Nested
    @DisplayName("When updating a tile")
    class WhenUpdatingATile {

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should update a tile and return 200 OK")
        void testPatchWorldLayerTile200() throws Exception {
            WorldLayer updatedWorldLayer = createWorldLayerWithTile(4, 5, 42);

            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            )).thenReturn(updatedWorldLayer);

            mockMvc.perform(patch("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "pos": { "x": 4, "y": 5 },
                                  "gid": 42
                                }
                                """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[5][4]").value(42));

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testPatchWorldLayerTile403() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            )).thenThrow(new SecurityException());

            mockMvc.perform(patch("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "pos": { "x": 4, "y": 5 },
                                  "gid": 42
                                }
                                """))
                    .andExpect(status().isForbidden());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 400 BAD REQUEST for invalid input")
        void testPatchWorldLayerTile400() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            )).thenThrow(new IllegalArgumentException());

            mockMvc.perform(patch("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "pos": { "x": 4, "y": 5 },
                                  "gid": 42
                                }
                                """))
                    .andExpect(status().isBadRequest());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id}/world-layer/tile should return 404 NOT FOUND when level does not exist")
        void testPatchWorldLayerTile404() throws Exception {
            when(worldLayerService.updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            )).thenThrow(new NoSuchElementException());

            mockMvc.perform(patch("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                {
                                  "pos": { "x": 4, "y": 5 },
                                  "gid": 42
                                }
                                """))
                    .andExpect(status().isNotFound());

            verify(worldLayerService).updateWorldLayerTileForLevel(
                    eq(LEVEL_ID),
                    eq(USER_ID),
                    any(Position.class),
                    eq(42)
            );
        }
    }

    @Nested
    @DisplayName("When getting a world layer")
    class WhenGettingWorldLayer {

        @Test
        @DisplayName("GET /levels/{id}/world-layer should return the world layer with 200 OK")
        void testGetWorldLayer200() throws Exception {
            WorldLayer worldLayer = createWorldLayerWithTile(2, 3, 17);
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenReturn(worldLayer);

            mockMvc.perform(get("/levels/{id}/world-layer", LEVEL_ID)
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[3][2]").value(17));

            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }

        @Test
        @DisplayName("GET /levels/{id}/world-layer should return 404 NOT FOUND when the level does not exist")
        void testGetWorldLayer404() throws Exception {
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/{id}/world-layer", LEVEL_ID)
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID))))
                    .andExpect(status().isNotFound());

            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }
    }

    @Nested
    @DisplayName("When clearing a tile")
    class WhenClearingATile {

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should clear a tile and return 200 OK")
        void testDeleteWorldLayerTile200() throws Exception {
            WorldLayer updatedWorldLayer = new WorldLayer();

            doNothing().when(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));
            when(worldLayerService.getWorldLayerForLevel(LEVEL_ID, USER_ID)).thenReturn(updatedWorldLayer);

            mockMvc.perform(delete("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "x": 4,
                                      "y": 5
                                    }
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tiles[5][4]").value(0));

            verify(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));
            verify(worldLayerService).getWorldLayerForLevel(LEVEL_ID, USER_ID);
        }

        @Test
        @DisplayName("DELETE /levels/{id}/world-layer/tile should return 403 FORBIDDEN when user is not creator")
        void testDeleteWorldLayerTile403() throws Exception {
            doThrow(new SecurityException()).when(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));

            mockMvc.perform(delete("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "x": 4,
                                      "y": 5
                                    }
                                    """))
                    .andExpect(status().isForbidden());

            verify(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));
        }

        @Test
        void testDeleteWorldLayerTile400() throws Exception {
            doThrow(new IllegalArgumentException()).when(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));

            mockMvc.perform(delete("/levels/{id}/world-layer/tile", LEVEL_ID)
                            .with(csrf())
                            .with(oauth2Login().attributes(attributes -> attributes.put("sub", USER_ID)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "x": 4,
                                      "y": 5
                                    }
                                    """))
                    .andExpect(status().isBadRequest());

            verify(worldLayerService).clearWorldLayerTileForLevel(eq(LEVEL_ID), any(Position.class), eq(USER_ID));
        }
    }


}

