package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


///
/// Unit tests for the LevelController.
/// Verifies HTTP endpoints for creating, retrieving,
/// updating, publishing, and duplicating levels.
///
@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@Import({SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class, LevelMapper.class})
class LevelControllerTest {


    /// The default name we use when we just need a generic level to test with.
    private static final String TEST_LEVEL = "LevelTest";

    /// First sample level name, useful for checking lists and basic creation.
    private static final String LEVEL1 = "Level1";

    /// Second sample level name, mostly used to test sorting or multiple entries.
    private static final String LEVEL2 ="Level2";

    /// The main test user ID we'll treat as the creator of the content.
    private static final String USER1 = "User1";

    /// A secondary test user ID used to simulate a different person or attacker.
    private static final String USER2 = "User2";

    /// A specific ID used to trigger and test 403 Forbidden scenarios.
    private static final String FORBIDDEN_LEVEL= "ForbiddenLevel";

    /// A placeholder ID used to simulate 404 Not Found errors.
    private static final String NO_LEVEL ="NoLevel";

    /// The key for the 'sub' attribute in the OAuth2 token (identifies the user).
    private static final String SUB = "sub";

    /// The JSON path we use to grab and verify the level's title in the response.
    private static final String TITLE ="$.title";

    /// A generic ID used for simple lookup tests by identifier.
    private static final String TEST_ID = "testId";

    /// A specific string identifier for a level used throughout the test suites.
    private static final String TESTLEVEL = "testLevel";

    /// The string representation of the default clear condition type.
    private static final String NONE = "NONE";


    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// The MockMvc instance used for multipart requests (RestTestClient does not support multipart with MockMvc yet).
    @Autowired
    private MockMvc mockMvc;

    /// The mocked LevelService used to stub level-related operations.
    @MockitoBean
    private LevelService levelService;

    /// The mocked UserRepository used to stub user lookups.
    @MockitoBean
    private UserRepository userRepository;


    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    private Level createTestLevel(final String name) {
        return new Level(name, USER1, "", new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
    }

    private UpdateLevelPropertiesDto createTestUpdateLevelPropertiesDto() {
        return new UpdateLevelPropertiesDto(
                "New Title",
                "New Description",
                new ClearConditionDto(NONE, 0),
                null,
                null
        );
    }

    @Test
    @DisplayName("POST /levels should create a level with 201 CREATED")
    void testPostCreateLevel() throws Exception {
        final CreateLevelDto dto = new CreateLevelDto(
                null,
                LEVEL1,
                "",
                new ClearConditionDto(NONE, 0),
                null,
                null
        );

        when(levelService.createLevel(anyString(), any(CreateLevelDto.class)))
                .thenReturn(createTestLevel(LEVEL1));

        authenticatedClients.authenticatedClient(USER1)
                .post().uri("/levels")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath(TITLE).isEqualTo(LEVEL1)
                .jsonPath("$.description").isEqualTo("")
                .jsonPath("$.clearCondition.type").isEqualTo(NONE)
                .jsonPath("$.clearCondition.targetValue").isEqualTo(0);

        verify(levelService).createLevel(
                eq(USER1),
                any(CreateLevelDto.class));
    }

    @Test
    @DisplayName("POST /levels should return 400 bad request if clearCondition is invalid")
    void testPostCreateLevel400() throws Exception {
        final CreateLevelDto dto = new CreateLevelDto(
                null,
                LEVEL1,
                "",
                new ClearConditionDto("BAD EXAMPLE", -99_999),
                null,
                null
        );

        when(levelService
                .createLevel(anyString(), any(CreateLevelDto.class)))
                .thenThrow(new IllegalArgumentException());

        authenticatedClients.authenticatedClient(USER1)
                .post().uri("/levels")
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("GET /levels should return all published levels with 200 OK")
    void testGetPublishedLevels() throws Exception {
        when(levelService.getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC))
                .thenReturn(List.of(
                        createTestLevel(LEVEL1),
                        createTestLevel("Level2")
                ));

        authenticatedClients.authenticatedClient(USER1)
                .get().uri("/levels")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].title").isEqualTo(LEVEL1)
                .jsonPath("$[0].creatorName").isEqualTo(USER1)
                .jsonPath("$[1].title").isEqualTo(LEVEL2)
                .jsonPath("$[1].creatorName").isEqualTo(USER1);

        verify(levelService).getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC);
    }

    @Nested
    @DisplayName("When getting my levels")
    class WhenGettingMyLevels {

        @Test
        @DisplayName("GET /levels/my should return all levels created by the authenticated user with 200 OK")
        void testGetMyLevels200() throws Exception {
            when(levelService.getLevelsCreatedByUser(USER1))
                    .thenReturn(List.of(
                            createTestLevel(LEVEL1),
                            createTestLevel(LEVEL2)
                    ));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/my")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$[0].title").isEqualTo(LEVEL1)
                    .jsonPath("$[0].creatorName").isEqualTo(USER1)
                    .jsonPath("$[1].title").isEqualTo(LEVEL2)
                    .jsonPath("$[1].creatorName").isEqualTo(USER1);

            verify(levelService).getLevelsCreatedByUser(USER1);
        }

        @Test
        @DisplayName("GET /levels/my should return an empty list if the user has no levels")
        void testGetMyLevelsEmpty() throws Exception {
            when(levelService.getLevelsCreatedByUser(USER1))
                    .thenReturn(List.of());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/my")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("[]");

            verify(levelService).getLevelsCreatedByUser(USER1);
        }
    }

    @Nested
    @DisplayName("When getting a level")
    class WhenGettingALevel {

        @Test
        @DisplayName("GET /levels/{id} should return the level with 200 OK")
        void testGetLevel200() throws Exception {
            final Level level = createTestLevel(LEVEL1);

            when(levelService.getLevelById(any())).thenReturn(level);

            authenticatedClients.authenticatedClient(USER2)
                    .get().uri("/levels/testId")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(TITLE).isEqualTo(LEVEL1)
                    .jsonPath("$.creatorId").isEqualTo(USER1)
                    .jsonPath("$.playersPlayed").isEqualTo(10)
                    .jsonPath("$.playersCompleted").isEqualTo(5)
                    .jsonPath("$.clearCondition.type").isEqualTo(NONE);

            verify(levelService).getLevelById(TEST_ID);
        }

        @Test
        @DisplayName("GET /levels/{id} should return 404 not found if id does not exist")
        void testGetLevel404() throws Exception {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER2)
                    .get().uri("/levels/testId")
                    .exchange()
                    .expectStatus().isNotFound();

            verify(levelService).getLevelById(TEST_ID);
        }
    }

    @Nested
    @DisplayName("When updating a level")
    class WhenUpdatingALevel {

        @Test
        @DisplayName("PATCH /levels/{id} should return 200 OK")
        void testPatchUpdateLevel200() throws Exception {
            final Level testLevel = createTestLevel(TEST_LEVEL);

            when(levelService.updateLevelProperties(eq(TESTLEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenReturn(testLevel);

            authenticatedClients.authenticatedClient(USER1)
                    .patch().uri("/levels/testLevel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(TITLE).isEqualTo(TEST_LEVEL)
                    .jsonPath("$.creatorId").isEqualTo(USER1);
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 404 NOT FOUND if level does not exist")
        void testPatchUpdateLevel404() throws Exception {
            when(levelService.updateLevelProperties(eq(NO_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER1)
                    .patch().uri("/levels/NoLevel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() throws Exception {
            when(levelService.updateLevelProperties(eq(FORBIDDEN_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER1)
                    .patch().uri("/levels/ForbiddenLevel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if level is published")
        void testPatchUpdateLevelForbiddenIllegalState() throws Exception {
            when(levelService.updateLevelProperties(eq("PublishedLevel"), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new IllegalStateException());

            authenticatedClients.authenticatedClient(USER1)
                    .patch().uri("/levels/PublishedLevel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When duplicating a level")
    class WhenDuplicatingALevel {

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 201 Created")
        void testPostDuplicateLevel201() throws Exception {
            final Level testLevel = createTestLevel(TEST_LEVEL);
            final Level duplicate = createTestLevel("LevelTest (Copy)");

            when(levelService.getLevelById(TESTLEVEL)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER1)).thenReturn(duplicate);

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/duplicate")
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody()
                    .jsonPath(TITLE).isEqualTo("LevelTest (Copy)");
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() throws Exception {
            final Level testLevel = createTestLevel(TEST_LEVEL);

            when(levelService.getLevelById(TESTLEVEL)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER2)).thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/duplicate")
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() throws Exception {
            when(levelService.getLevelById(NO_LEVEL)).thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/duplicate")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    @Nested
    @DisplayName("When publishing a level")
    class WhenPublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/publish should return 200 OK")
        void testPostPublishLevel200() throws Exception {
            when(levelService.publishLevel(TESTLEVEL, USER1))
                    .thenReturn(createTestLevel(TESTLEVEL));

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/publish")
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
        void testPostPublishLevel404() throws Exception {
            when(levelService.publishLevel(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/publish")
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
        void testPostPublishLevel403Security() throws Exception {
            when(levelService.publishLevel(TESTLEVEL, USER2))
                    .thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/publish")
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if level is not publishable")
        void testPostPublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.publishLevel("NotPublishable", USER1))
                    .thenThrow(new IllegalStateException());

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NotPublishable/publish")
                    .exchange()
                    .expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When unpublishing a level")
    class WhenUnpublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 200 OK")
        void testPostUnpublishLevel200() throws Exception {
            when(levelService.unpublishLevel(TESTLEVEL, USER1))
                    .thenReturn(createTestLevel(TESTLEVEL));

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/unpublish")
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
        void testPostUnpublishLevel404() throws Exception {
            when(levelService.unpublishLevel(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/unpublish")
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
        void testPostUnpublishLevel403Security() throws Exception {
            when(levelService.unpublishLevel(TESTLEVEL, USER2))
                    .thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/unpublish")
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if level is not published")
        void testPostUnpublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.unpublishLevel("NotPublished", USER1))
                    .thenThrow(new IllegalStateException());

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NotPublished/unpublish")
                    .exchange()
                    .expectStatus().isEqualTo(409);
        }
    }

    @Nested
    @DisplayName("When getting a level for play")
    class WhenGettingALevelForPlay {

        @Test
        @DisplayName("GET /levels/{id}/play should return 200 OK")
        void testGetLevelForPlay200() throws Exception {
            final Level testLevel = createTestLevel(TESTLEVEL);

            when(levelService.getLevelForPlay(TESTLEVEL, USER1))
                    .thenReturn(testLevel);

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/testLevel/play")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath("$.clearCondition.type").isEqualTo(NONE);
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 403 FORBIDDEN if access denied")
        void testGetLevelForPlay403() throws Exception {
            when(levelService.getLevelForPlay(FORBIDDEN_LEVEL, USER2))
                    .thenThrow(new SecurityException());
            when(levelService.getLevelById(FORBIDDEN_LEVEL))
                    .thenReturn(createTestLevel(FORBIDDEN_LEVEL));

            authenticatedClients.authenticatedClient(USER2)
                    .get().uri("/levels/ForbiddenLevel/play")
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 404 NOT FOUND if level does not exist")
        void testGetLevelForPlay404() throws Exception {
            when(levelService.getLevelForPlay(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());
            when(levelService.getLevelById(NO_LEVEL))
                    .thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/NoLevel/play")
                    .exchange()
                    .expectStatus().isNotFound();
        }
    }

    /// Tests for uploading a thumbnail to a level.
    /// Uses MockMvc directly since RestTestClient does not support multipart with MockMvc in Spring Framework 7.0.x.
    @Nested
    @DisplayName("When uploading a thumbnail")
            /* default */ class WhenUploadingAThumbnail {

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 404 NOT FOUND if level does not exist")
        void testPostUploadThumbnail404() throws Exception {
            when(levelService.uploadThumbnail(eq(NO_LEVEL), eq(USER1), any()))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(multipart("/levels/{id}/thumbnail", NO_LEVEL)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());

            verify(levelService).uploadThumbnail(eq(NO_LEVEL), eq(USER1), any());
        }

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 403 FORBIDDEN if user is not owner")
        void testPostUploadThumbnail403() throws Exception {
            when(levelService.uploadThumbnail(eq(TESTLEVEL), eq(USER2), any()))
                    .thenThrow(new SecurityException());

            mockMvc.perform(multipart("/levels/{id}/thumbnail", TESTLEVEL)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());

            verify(levelService).uploadThumbnail(eq(TESTLEVEL), eq(USER2), any());
        }

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 200 OK")
        void testPostUploadThumbnail200() throws Exception {
            when(levelService.uploadThumbnail(eq(TESTLEVEL), eq(USER1), any()))
                    .thenReturn(createTestLevel(TESTLEVEL));

            mockMvc.perform(multipart("/levels/{id}/thumbnail", TESTLEVEL)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk());

            verify(levelService).uploadThumbnail(eq(TESTLEVEL), eq(USER1), any());
        }
    }

}
