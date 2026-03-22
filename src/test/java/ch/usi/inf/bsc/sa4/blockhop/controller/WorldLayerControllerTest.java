package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.exception.GlobalExceptionHandler;
import ch.usi.inf.bsc.sa4.blockhop.model.Position;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.WorldLayerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.NoSuchElementException;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorldLayerController.class)
@DisplayName("The world layer controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class, GlobalExceptionHandler.class})
class WorldLayerControllerTest {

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
