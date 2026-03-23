package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.*;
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
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.NoSuchElementException;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;


@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcAuthentificatedTestConfiguration.class})
public class LevelControllerTest {

    @MockitoBean
    private LevelService levelService;

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private WebApplicationContext wac; // inject this instead

    private RestTestClient otherUserClient; // User2

    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class))).thenReturn(new LevelService.LevelStats(10, 5, 0.5));

        MockMvc otherUserMockMvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(springSecurity())
                .defaultRequest(get("/")
                        .with(csrf())
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                .build();

        otherUserClient = RestTestClient.bindTo(otherUserMockMvc).build();
    }

    @BeforeEach
    void setUp2() {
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

    @AutoConfigureRestTestClient
    @Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
    class Owner {

    }
    @Test
    @DisplayName("POST /levels should create a level with 201 CREATED")
    @WithMockUser("User1")
    void testPostCreateLevel() {
        CreateLevelDto dto = new CreateLevelDto("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearConditionDto("NONE", 0));

        when(levelService.createLevel(any(), any(), any(), any(), any(), any())).thenReturn(createTestLevel(dto.title(), dto.creatorId()));

        restTestClient.post().uri("/levels").body(dto).exchange().expectStatus().isCreated().expectBody(CreateLevelDto.class).isEqualTo(dto);

        verify(levelService, times(1)).createLevel(any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("POST /levels should return 400 bad request if clearCondition is invalid")
    @WithMockUser("User1")
    void testPostCreateLevel400() {
        CreateLevelDto dto = new CreateLevelDto("Level1", "User1", "", new WorldLayer(), new ObjectLayer(), new ClearConditionDto("BAD EXAMPLE", -99999));
        restTestClient.post().uri("/levels").body(dto).exchange().expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("GET /levels should return all created levels with 200 OK")
    @WithMockUser("User1")
    @SuppressWarnings("NullAway")
    void testGetPublishedLevels() {
        when(levelService.getPublishedLevels()).thenReturn(List.of(createTestLevel("Level1", "User1"), createTestLevel("Level2", "User1")));
        List<LevelSummaryDto> expected = List.of(new LevelSummaryDto(null, "Level1", "User1", 10, 5, 0.5, ""), new LevelSummaryDto(null, "Level2", "User1", 10, 5, 0.5, ""));
        restTestClient.get().uri("/levels").exchange().expectStatus().isOk().expectBody(new ParameterizedTypeReference<List<LevelSummaryDto>>() {}).isEqualTo(expected);
        verify(levelService, times(1)).getPublishedLevels();
    }

    @Nested
    @DisplayName("When getting a level")
    @WithMockUser("User1")
    class WhenGettingALevel {
        @Test
        @DisplayName("Get /levels/{id} should return the created level with that id with 200 OK")
        void testGetLevel200() {
            Level level = createTestLevel("Level1", "User1");
            LevelDetailsDto dto = createTestLevelDetailsDto(level);
            when(levelService.getLevelById(any())).thenReturn(level);
            restTestClient.get().uri("/levels/testId").exchange().expectStatus().isOk().expectBody(LevelDetailsDto.class).isEqualTo(dto);
            verify(levelService, times(1)).getLevelById(any());
        }

        @Test
        @DisplayName("Get /levels/{id} should return should return 404 not found if id does not exist")
        void testGetLevel404() {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());
            restTestClient.get().uri("/levels/testId").exchange().expectStatus().isNotFound();
            verify(levelService, times(1)).getLevelById(any());
        }
    }

    @Nested
    @DisplayName("When updating a level")
    @WithMockUser("User1")
    class WhenUpdatingALevel {

        Level testLevel;

        @BeforeEach
        void setUp() {
            testLevel = createTestLevel("LevelTest", "User1");

            doThrow(new SecurityException()).when(levelService).updateLevelProperties(any(), any(), any(), any(), any());

            doThrow(new NoSuchElementException()).when(levelService).updateLevelProperties(eq("NoLevel"), any(), any(), any(), any());

            doThrow(new IllegalStateException()).when(levelService).updateLevelProperties(eq("PublishedLevel"), eq("User1"), any(), any(), any());

            doReturn(testLevel).when(levelService).updateLevelProperties(eq("testLevel"), eq("User1"), any(), any(), any());
        }


        @Test
        @DisplayName("Patch /levels/{id} should return 200 OK as expected ")
        void testPatchUpdateLevel200() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("User1");
            restTestClient.patch().uri("/levels/testLevel").body(dto).exchange().expectStatus().isOk().expectBody(LevelDetailsDto.class)
                    .isEqualTo(new LevelDetailsDto(testLevel.getId(), testLevel.getTitle(), testLevel.getDescription(),
                            testLevel.getCreatorSwitchId(), new WorldLayer(), new ObjectLayer(), 10, 5, 0.5, new ClearConditionDto("NONE", 0), testLevel.getThumbnailUrl()));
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
        @DisplayName("Patch /levels/{id} should return 409 CONFLICT if level is published")
        void testPatchUpdateLevel403IllegalState() {
            UpdateLevelPropertiesDto dto = createTestUpdateLevelPropertiesDto("User1");
            restTestClient.patch().uri("/levels/PublishedLevel").body(dto).exchange().expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When duplicating a level")
    @WithMockUser("User1")
    class WhenDuplicatingALevel {

        Level testLevel;
        Level duplicate;

        @BeforeEach
        void setUp() {
            testLevel = createTestLevel("LevelTest", "User1");
            duplicate = createTestLevel("LevelTest (Copy)", "User1");

            when(levelService.getLevelById(any())).thenReturn(testLevel);
            when(levelService.getLevelById("NoLevel")).thenThrow(new NoSuchElementException());
            when(levelService.duplicateOwnLevel(testLevel, "User1")).thenReturn(duplicate);
            when(levelService.duplicateOwnLevel(testLevel, "User2")).thenThrow(new SecurityException());
        }


        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 201 Created ")
        void testPostDuplicateLevel201() {
            restTestClient.post().uri("/levels/testLevel/duplicate").exchange().expectStatus().isCreated().expectBody(LevelDetailsDto.class)
                    .isEqualTo(createTestLevelDetailsDto(duplicate));
        }

        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() {
            otherUserClient.post().uri("/levels/testLevel/duplicate").exchange().expectStatus().isForbidden();
        }


        @Test
        @DisplayName("Post /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() {
            restTestClient.post().uri("/levels/NoLevel/duplicate").exchange().expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("When publishing a level")
    @WithMockUser("User1")
    class WhenPublishingALevel {
        @BeforeEach
        void setUp() {
            when(levelService.publishLevel(eq("testLevel"), eq("User1"))).thenReturn(createTestLevel("testLevel", "User1"));
            when(levelService.publishLevel(eq("NoLevel"), any())).thenThrow(new NoSuchElementException());
            when(levelService.publishLevel(any(), eq("User2"))).thenThrow(new SecurityException());
            when(levelService.publishLevel(eq("NotPublishable"), eq("User1"))).thenThrow(new IllegalStateException());
        }

        @Test
        @DisplayName("Post /levels/{id}/publish should return 200 OK")
        void testPostPublishLevel200() {
            restTestClient.post().uri("/levels/testLevel/publish").exchange().expectStatus().isOk();
        }

        @Test
        @DisplayName("Post /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
        void testPostPublishLevel404() {
            restTestClient.post().uri("/levels/NoLevel/publish").exchange().expectStatus().isNotFound();
        }

        @Test
        @DisplayName("Post /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
        void testPostPublishLevel403Security() {
            otherUserClient.post().uri("/levels/testLevel/publish").exchange().expectStatus().isForbidden();
        }

        @Test
        @DisplayName("Post /levels/{id}/publish should return 409 CONFLICT if level is not publishable")
        void testPostPublishLevel403IllegalState() {
            restTestClient.post().uri("/levels/NotPublishable/publish").exchange().expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When unpublishing a level")
    @WithMockUser("User1")
    class WhenUnpublishingALevel {
        @BeforeEach
        void setUp() {
            when(levelService.unpublishLevel(eq("testLevel"), eq("User1"))).thenReturn(createTestLevel("testLevel", "User1"));
            when(levelService.unpublishLevel(eq("NoLevel"), any())).thenThrow(new NoSuchElementException());
            when(levelService.unpublishLevel(any(), eq("User2"))).thenThrow(new SecurityException());
            when(levelService.unpublishLevel(eq("NotPublished"), eq("User1"))).thenThrow(new IllegalStateException());
        }

        @Test
        @DisplayName("Post /levels/{id}/unpublish should return 200 OK")
        void testPostUnpublishLevel200() {
            restTestClient.post().uri("/levels/testLevel/unpublish").exchange().expectStatus().isOk();
        }

        @Test
        @DisplayName("Post /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
        void testPostUnpublishLevel404() {
            restTestClient.post().uri("/levels/NoLevel/unpublish").exchange().expectStatus().isNotFound();
        }

        @Test
        @DisplayName("Post /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
        void testPostUnpublishLevel403Security() {
            otherUserClient.post().uri("/levels/testLevel/unpublish").exchange().expectStatus().isForbidden();
        }

        @Test
        @DisplayName("Post /levels/{id}/unpublish should return 409 CONFLICT if level is not published")
        void testPostUnpublishLevel403IllegalState() {
            restTestClient.post().uri("/levels/NotPublished/unpublish").exchange().expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When getting a level for play")
    @WithMockUser("User1")
    class WhenGettingALevelForPlay {
        @BeforeEach
        void setUp() {
            Level testLevel = createTestLevel("testLevel", "User1");
            when(levelService.getLevelForPlay(eq("testLevel"), eq("User1"))).thenReturn(java.util.Optional.of(testLevel));
            when(levelService.getLevelForPlay(eq("ForbiddenLevel"), eq("User2"))).thenReturn(java.util.Optional.empty());
            when(levelService.getLevelById("ForbiddenLevel")).thenReturn(createTestLevel("ForbiddenLevel", "User1"));
            when(levelService.getLevelForPlay(eq("NoLevel"), any())).thenReturn(java.util.Optional.empty());
            when(levelService.getLevelById("NoLevel")).thenThrow(new NoSuchElementException());
        }

        @Test
        @DisplayName("Get /levels/{id}/play should return 200 OK")
        void testGetLevelForPlay200() {
            restTestClient.get().uri("/levels/testLevel/play").exchange().expectStatus().isOk()
                    .expectBody(LevelPlayDto.class).isEqualTo(new LevelPlayDto(new WorldLayer(), new ObjectLayer(), new ClearConditionDto("NONE", 0)));
        }

        @Test
        @DisplayName("Get /levels/{id}/play should return 403 FORBIDDEN if access denied")
        void testGetLevelForPlay403() {
            restTestClient.get().uri("/levels/ForbiddenLevel/play").exchange().expectStatus().isForbidden();
        }

        @Test
        @DisplayName("Get /levels/{id}/play should return 404 NOT FOUND if level does not exist")
        void testGetLevelForPlay404() {
            restTestClient.get().uri("/levels/NoLevel/play").exchange().expectStatus().isNotFound();
        }
    }
}
