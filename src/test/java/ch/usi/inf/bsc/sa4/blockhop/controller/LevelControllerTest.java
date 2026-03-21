package ch.usi.inf.bsc.sa4.blockhop.controller;


import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.Mockito.*;

@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class LevelControllerTest {

    @MockitoBean
    private LevelService levelService;

    @Autowired
    private RestTestClient restTestClient;

    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class))).thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    /// Helper function
    private Level createTestLevel(String name, String creatorId) {
        return new Level(name, creatorId, "", new WorldLayer(), new ObjectLayer(), new ClearCondition());
    }

    /// Helper function
    private LevelDetailsDto createTestLevelDetailsDto(Level level) {
        return new LevelDetailsDto(level.getId(), level.getTitle(), level.getDescription(), level.getCreatorSwitchId(), level.getWorldLayer(), level.getObjectLayer(), levelService.getLevelStats(level).players(), levelService.getLevelStats(level).playersThatCompleted(), levelService.getLevelStats(level).ratio(), new ClearConditionDto("NONE", 0), level.getThumbnailUrl());
    }

    /// Helper function
    private UpdateLevelPropertiesDto createTestUpdateLevelPropertiesDto(String user) {
        return new UpdateLevelPropertiesDto(user, "New Title", "New Description", new ClearConditionDto("NONE", 0));
    }


    @Test
    @DisplayName("POST /levels should create a level with 201 CREATED")
    @WithMockUser(username = "User1")
    void testPostCreateLevel() {
        CreateLevelDto dto = new CreateLevelDto("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearConditionDto("NONE", 0));

        when(levelService.createLevel(any(), any(), any(), any(), any(), any())).thenReturn(createTestLevel(dto.title(), dto.creatorId()));

        restTestClient.post().uri("/levels").body(dto).exchange().expectStatus().isCreated().expectBody(CreateLevelDto.class).isEqualTo(dto);
    }

    @Test
    @DisplayName("GET /levels should return all created levels with 200 OK")
    @WithMockUser("User1")
    void testGetPublishedLevels() {
        when(levelService.getPublishedLevels()).thenReturn(List.of(createTestLevel("Level1", "User1"), createTestLevel("Level2", "User1")));
        restTestClient.get().uri("/levels").exchange().expectStatus().isOk().expectBody(List.class);
    }

    @Test
    @DisplayName("Get /levels/{id} should return the created level with that id with 200 OK")
    @WithMockUser("User1")
    void testGetLevel200() {
        Level level = createTestLevel("Level1", "User1");
        LevelDetailsDto dto = createTestLevelDetailsDto(level);
        when(levelService.getLevelById(any())).thenReturn(level);
        restTestClient.get().uri("/levels/testId").exchange().expectStatus().isOk().expectBody(LevelDetailsDto.class).isEqualTo(dto);
    }

    @Test
    @DisplayName("Get /levels/{id} should return should return 404 not found if id does not exist")
    @WithMockUser("User1")
    void testGetLevel404() {
        when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());
        restTestClient.get().uri("/levels/testId").exchange().expectStatus().isNotFound();
    }

    @Nested
    @DisplayName("When updating a level")
    @WithMockUser("User1")
    class WhenUpdatingALevel {

        @BeforeEach
        void setUp() {
            Level testLevel = createTestLevel("LevelTest", "User1");

            doThrow(new SecurityException())
                    .when(levelService).updateLevelProperties(any(), any(), any(), any(), any());

            doThrow(new NoSuchElementException())
                    .when(levelService).updateLevelProperties(eq("NoLevel"), any(), any(), any(), any());

            doThrow(new IllegalStateException())
                    .when(levelService).updateLevelProperties(eq("PublishedLevel"), eq("User1"), any(), any(), any());

            doReturn(testLevel)
                    .when(levelService).updateLevelProperties(eq("testLevel"), eq("User1"), any(), any(), any());
        }


        @Test
        @DisplayName("Patch /levels/{id} should return 200 OK as expected ")
        void testPatchUpdateLevel200() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("User1");
            restTestClient.patch().uri("/levels/testLevel").body(dto).exchange().expectStatus().isOk();
        }

        @Test
        @DisplayName("Patch /levels/{id} should return 404 NOT FOUND if level does not exist")
        void testPatchUpdateLevel404() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("User1");
            restTestClient.patch().uri("/levels/NoLevel").body(dto).exchange().expectStatus().isNotFound();
        }

        @Test
        @DisplayName("Patch /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("NotCreator");
            restTestClient.patch().uri("/levels/ForbiddenLevel").body(dto).exchange().expectStatus().isForbidden();
        }

        @Test
        @DisplayName("Patch /levels/{id} should return 403 FORBIDDEN if level is published")
        void testPatchUpdateLevel403IllegalState() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("User1");
            restTestClient.patch().uri("/levels/PublishedLevel").body(dto).exchange().expectStatus().isForbidden();
        }
    }

    @Nested
    @DisplayName("When duplicating a level")
    @WithMockUser("User1")
    class WhenDuplicatingALevel {

        @BeforeEach
        void setUp() {
            Level testLevel = createTestLevel("LevelTest", "User1");
            Level duplicate = createTestLevel("LevelTest (Copy)", "User1");

            when(levelService.getLevelById(any())).thenReturn(testLevel);
            when(levelService.getLevelById("NoLevel")).thenThrow(new NoSuchElementException());
            when(levelService.duplicateOwnLevel(testLevel, "User1")).thenReturn(duplicate);
            when(levelService.duplicateOwnLevel(testLevel, "User2")).thenThrow(new SecurityException());
        }


        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 201 Created ")
        void testPostDuplicateLevel201() {
            restTestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/levels/testLevel/duplicate")
                            .queryParam("userId", "User1")
                            .build())
                    .exchange()
                    .expectStatus().isCreated().expectBody(LevelDetailsDto.class);
        }

        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() {
            restTestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/levels/testLevel/duplicate")
                            .queryParam("userId", "User2")
                            .build())
                    .exchange()
                    .expectStatus().isForbidden();
        }


        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() {
            restTestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/levels/NoLevel/duplicate")
                            .queryParam("userId", "User1")
                            .build())
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }


}
