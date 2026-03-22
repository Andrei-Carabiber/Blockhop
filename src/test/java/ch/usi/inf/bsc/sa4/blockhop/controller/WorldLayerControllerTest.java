package ch.usi.inf.bsc.sa4.blockhop.controller;


import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.WorldLayerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@WebMvcTest(WorldLayerController.class)
@DisplayName("The worldLayer controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class WorldLayerControllerTest {

    @MockitoBean
    private WorldLayerService service;

    @Autowired
    private RestTestClient restTestClient;


    @Nested
    @DisplayName("When updating a tile in world layer")
    @WithMockUser("User1")
    class WhenUpdatingWorldLayerTile {

        WorldLayer worldLayer;

        @BeforeEach
        void setUp() {
            worldLayer = new WorldLayer();
            worldLayer.setTile(1, 1, 5);

            // success
            doReturn(worldLayer).when(service).updateWorldLayerTileForLevel(
                    eq("level1"),
                    eq("User1"),
                    any(),
                    eq(5)
            );

            // not found
            doThrow(new NoSuchElementException()).when(service)
                    .updateWorldLayerTileForLevel(eq("notFound"), any(), any(), anyInt());

            // published
            doThrow(new IllegalStateException()).when(service)
                    .updateWorldLayerTileForLevel(eq("published"), any(), any(), anyInt());

            // forbidden
            doThrow(new SecurityException()).when(service)
                    .updateWorldLayerTileForLevel(eq("forbidden"), any(), any(), anyInt());

            // invalid input
            doThrow(new IllegalArgumentException()).when(service)
                    .updateWorldLayerTileForLevel(eq("invalid"), any(), any(), anyInt());
        }

        @Test
        @DisplayName("PATCH should return 200 OK and correctly map DTO")
        void testPatchTile200() {

            WorldTileUpdateDTO dto = new WorldTileUpdateDTO( WorldLayerService.GROUND_GIDS.iterator().next(),new Position(1, 1));

            restTestClient.patch()
                    .uri("/levels/level1/world-layer/tile")
                    .body(dto)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(WorldLayerDTO.class)
                    .value(res -> assertEquals(5, res.tiles()[1][1]));

            verify(service).updateWorldLayerTileForLevel(
                    eq("level1"),
                    eq("User1"),
                    argThat(p -> p.getX() == 1 && p.getY() == 1),
                    eq(5)
            );
        }

        @Test
        @DisplayName("PATCH should return 404 NOT FOUND")
        void testPatchTile404() {

            WorldTileUpdateDTO dto = new WorldTileUpdateDTO( 5, new Position(1, 1));

            restTestClient.patch()
                    .uri("/levels/notFound/world-layer/tile")
                    .body(dto)
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("PATCH should return 403 FORBIDDEN (not owner)")
        void testPatchTile403Forbidden() {

            WorldTileUpdateDTO dto = new WorldTileUpdateDTO(5, new Position(1, 1));

            restTestClient.patch()
                    .uri("/levels/forbidden/world-layer/tile")
                    .body(dto)
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("PATCH should return 409 CONFLICT (published)")
        void testPatchTile409() {

            WorldTileUpdateDTO dto = new WorldTileUpdateDTO( 5, new Position(1, 1));

            restTestClient.patch()
                    .uri("/levels/published/world-layer/tile")
                    .body(dto)
                    .exchange()
                    .expectStatus().is4xxClientError();
        }

        @Test
        @DisplayName("PATCH should return 400 BAD REQUEST")
        void testPatchTile400() {

            WorldTileUpdateDTO dto = new WorldTileUpdateDTO(-1, new Position(999, 999));

            restTestClient.patch()
                    .uri("/levels/invalid/world-layer/tile")
                    .body(dto)
                    .exchange()
                    .expectStatus().isBadRequest();
        }
    }


}

