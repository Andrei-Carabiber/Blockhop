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
import ch.usi.inf.bsc.sa4.blockhop.service.LevelSearchService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.Optional;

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
    private static final String LEVEL2 = "Level2";

    /// Name assigned to duplicated levels.
    private static final String COPIED_TEST_LEVEL = "LevelTest (Copy)";

    /// The main test user ID we'll treat as the creator of the content.
    private static final String USER1 = "User1";

    /// A secondary test user ID used to simulate a different person or attacker.
    private static final String USER2 = "User2";

    /// A specific ID used to trigger and test 403 Forbidden scenarios.
    private static final String FORBIDDEN_LEVEL = "ForbiddenLevel";

    /// A placeholder ID used to simulate 404 Not Found errors.
    private static final String NO_LEVEL = "NoLevel";

    /// The key for the 'sub' attribute in the OAuth2 token (identifies the user).
    private static final String SUB = "sub";

    /// The JSON path we use to grab and verify the level's title in the response.
    private static final String TITLE = "$.title";

    /// JSON path for the first list item's title.
    private static final String FIRST_TITLE = "$[0].title";

    /// JSON path for the second list item's title.
    private static final String SECOND_TITLE = "$[1].title";

    /// JSON path for the first list item's creator name.
    private static final String FIRST_CREATOR_NAME = "$[0].creatorName";

    /// JSON path for the second list item's creator name.
    private static final String SECOND_CREATOR_NAME = "$[1].creatorName";

    /// JSON path for the clear-condition type.
    private static final String CLEAR_CONDITION_TYPE = "$.clearCondition.type";

    /// A generic ID used for simple lookup tests by identifier.
    private static final String TEST_ID = "testId";

    /// A specific string identifier for a level used throughout the test suites.
    private static final String TESTLEVEL = "testLevel";

    /// The string representation of the default clear condition type.
    private static final String NONE = "NONE";

    /// Base levels path.
    private static final String LEVELS_PATH = "/levels";

    /// Current user's levels path.
    private static final String MY_LEVELS_PATH = "/levels/my";

    /// Level lookup path for testId.
    private static final String TEST_ID_PATH = "/levels/testId";

    /// Level lookup path for testLevel.
    private static final String TEST_LEVEL_PATH = "/levels/testLevel";

    /// Level lookup path for NoLevel.
    private static final String NO_LEVEL_PATH = "/levels/NoLevel";

    /// Level lookup path for ForbiddenLevel.
    private static final String FORBIDDEN_LEVEL_PATH = "/levels/ForbiddenLevel";

    /// Thumbnail upload URL template.
    private static final String THUMBNAIL_PATH = "/levels/{id}/thumbnail";

    /// Search endpoint path.
    private static final String SEARCH_PATH = "/levels/search";

    /// Random search endpoint path.
    private static final String LEVELS_SEARCH_RANDOM = "/levels/search/random";

    /// Query parameter for minimum clear rate.
    private static final String MIN_CLEAR_RATE = "minClearRate";

    /// Query parameter for maximum clear rate.
    private static final String MAX_CLEAR_RATE = "maxClearRate";

    /// Query parameter for minimum attempts.
    private static final String MIN_ATTEMPTS = "minAttempts";

    /// Query parameter for maximum attempts.
    private static final String MAX_ATTEMPTS = "maxAttempts";

    /// Query parameter for themes.
    private static final String THEMES = "themes";

    /// Query parameter for free-text search.
    private static final String Q = "q";

    /// Query parameter for result limit.
    private static final String MAX_RESULTS = "maxResults";

    /// Combined themes query value used in search tests.
    private static final String GROUND_SNOW_THEMES = "GROUND,SNOW";

    /// Free-text query value used in search tests.
    private static final String TEST_QUERY = "test";

    /// Free-text query value used in snow search tests.
    private static final String SNOW_QUERY = "snow";



    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// Used only for multipart requests.
    @Autowired
    private MockMvc mockMvc;

    /// The mocked LevelService used to stub level-related operations.
    @MockitoBean
    private LevelService levelService;

    /// The mocked LevelSearchService used to stub level-related operations.
    @MockitoBean
    private LevelSearchService levelSearchService;

    /// The mocked UserRepository used to stub user lookups.
    @MockitoBean
    private UserRepository userRepository;
    
    /// The mocked levelReactionService used to stub level reactions.
    @MockitoBean
    private LevelReactionService levelReactionService;
    
    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5, 20));

        when(levelReactionService.getLikeOrDislikeByUserForLevel(any(), any()))
            .thenReturn(Optional.empty());
        when(levelReactionService.countReactionsByLevelAndType(any(), any()))
                .thenReturn(0);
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
                .post().uri(LEVELS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath(TITLE).isEqualTo(LEVEL1)
                .jsonPath("$.description").isEqualTo("")
                .jsonPath(CLEAR_CONDITION_TYPE).isEqualTo(NONE)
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
                .post().uri(LEVELS_PATH)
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
                        createTestLevel(LEVEL2)
                ));

        authenticatedClients.authenticatedClient(USER1)
                .get().uri(LEVELS_PATH)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(FIRST_TITLE).isEqualTo(LEVEL1)
                .jsonPath(FIRST_CREATOR_NAME).isEqualTo(USER1)
                .jsonPath(SECOND_TITLE).isEqualTo(LEVEL2)
                .jsonPath(SECOND_CREATOR_NAME).isEqualTo(USER1);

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
                    .get().uri(MY_LEVELS_PATH)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(FIRST_TITLE).isEqualTo(LEVEL1)
                    .jsonPath(FIRST_CREATOR_NAME).isEqualTo(USER1)
                    .jsonPath(SECOND_TITLE).isEqualTo(LEVEL2)
                    .jsonPath(SECOND_CREATOR_NAME).isEqualTo(USER1);

            verify(levelService).getLevelsCreatedByUser(USER1);
        }

        @Test
        @DisplayName("GET /levels/my should return an empty list if the user has no levels")
        void testGetMyLevelsEmpty() throws Exception {
            when(levelService.getLevelsCreatedByUser(USER1))
                    .thenReturn(List.of());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(MY_LEVELS_PATH)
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
                    .get().uri(TEST_ID_PATH)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(TITLE).isEqualTo(LEVEL1)
                    .jsonPath("$.creatorId").isEqualTo(USER1)
                    .jsonPath("$.playersPlayed").isEqualTo(10)
                    .jsonPath("$.playersCompleted").isEqualTo(5)
                    .jsonPath(CLEAR_CONDITION_TYPE).isEqualTo(NONE);

            verify(levelService).getLevelById(TEST_ID);
        }

        @Test
        @DisplayName("GET /levels/{id} should return 404 not found if id does not exist")
        void testGetLevel404() throws Exception {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());

            authenticatedClients.authenticatedClient(USER2)
                    .get().uri(TEST_ID_PATH)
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
                    .patch().uri(TEST_LEVEL_PATH)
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
                    .patch().uri(NO_LEVEL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() throws Exception {
            when(levelService.updateLevelProperties(
                    eq(FORBIDDEN_LEVEL),
                    eq(USER1),
                    any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new SecurityException());

            authenticatedClients.authenticatedClient(USER1)
                    .patch().uri(FORBIDDEN_LEVEL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectStatus().isForbidden();
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if level is published")
        void testPatchUpdateLevelForbiddenIllegalState() throws Exception {
            when(levelService.updateLevelProperties(
                    eq("PublishedLevel"),
                    eq(USER1),
                    any(UpdateLevelPropertiesDto.class)))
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
            final Level duplicate = createTestLevel(COPIED_TEST_LEVEL);

            when(levelService.getLevelById(TESTLEVEL)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER1)).thenReturn(duplicate);

            authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/duplicate")
                    .exchange()
                    .expectStatus().isCreated()
                    .expectBody()
                    .jsonPath(TITLE).isEqualTo(COPIED_TEST_LEVEL);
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
                    .jsonPath(CLEAR_CONDITION_TYPE).isEqualTo(NONE);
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
    /// Uses MockMvc only for multipart requests.
    @Nested
    @DisplayName("When uploading a thumbnail")
            /* default */ class WhenUploadingAThumbnail {

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 404 NOT FOUND if level does not exist")
        void testPostUploadThumbnail404() throws Exception {
            when(levelService.uploadThumbnail(eq(NO_LEVEL), eq(USER1), any()))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(multipart(THUMBNAIL_PATH, NO_LEVEL)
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

            mockMvc.perform(multipart(THUMBNAIL_PATH, TESTLEVEL)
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

            mockMvc.perform(multipart(THUMBNAIL_PATH, TESTLEVEL)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk());

            verify(levelService).uploadThumbnail(eq(TESTLEVEL), eq(USER1), any());
        }
    }

    /// Tests for searching levels.
    @Nested
    @DisplayName("When searching levels")
            /* default */ class WhenSearchingLevels {

        @Test
        @DisplayName("GET /levels/search should return 200 OK with default parameters")
            /* default */ void testGetSearchedLevels200WithDefaults() {
            when(levelSearchService.searchLevels(any()))
                    .thenReturn(List.of(createTestLevel(LEVEL1), createTestLevel(LEVEL2)));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(SEARCH_PATH)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(FIRST_TITLE).isEqualTo(LEVEL1)
                    .jsonPath(SECOND_TITLE).isEqualTo(LEVEL2);
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with all parameters specified")
            /* default */ void testGetSearchedLevels200WithAllParams() {
            when(levelSearchService.searchLevels(any()))
                    .thenReturn(List.of(createTestLevel(LEVEL1)));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(SEARCH_PATH)
                            .queryParam(MIN_CLEAR_RATE, "0.2")
                            .queryParam(MAX_CLEAR_RATE, "0.8")
                            .queryParam(MIN_ATTEMPTS, "5")
                            .queryParam(MAX_ATTEMPTS, "100")
                            .queryParam(THEMES, GROUND_SNOW_THEMES)
                            .queryParam(Q, "jungle")
                            .queryParam(MAX_RESULTS, "10")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(FIRST_TITLE).isEqualTo(LEVEL1);
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with empty list when no levels match")
            /* default */ void testGetSearchedLevels200Empty() {
            when(levelSearchService.searchLevels(any()))
                    .thenReturn(List.of());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(SEARCH_PATH)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("[]");
        }

        @Test
        @DisplayName("GET /levels/search should return 400 BAD REQUEST when criteria are invalid")
            /* default */ void testGetSearchedLevels400() {
            when(levelSearchService.searchLevels(any()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(SEARCH_PATH)
                            .queryParam(MIN_CLEAR_RATE, "0.9")
                            .queryParam(MAX_CLEAR_RATE, "0.1")
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("GET /levels/search should pass correct criteria to service")
            /* default */ void testGetSearchedLevelsCriteriaPassedCorrectly() {
            when(levelSearchService.searchLevels(any()))
                    .thenReturn(List.of());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(SEARCH_PATH)
                            .queryParam(MIN_CLEAR_RATE, "0.5")
                            .queryParam(MAX_CLEAR_RATE, "1.0")
                            .queryParam(MIN_ATTEMPTS, "10")
                            .queryParam(MAX_ATTEMPTS, "50")
                            .queryParam(THEMES, "GROUND")
                            .queryParam(Q, TEST_QUERY)
                            .queryParam(MAX_RESULTS, "5")
                            .build())
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("[]");

            verify(levelSearchService).searchLevels(argThat(dto -> {
                        final double epsilon = 1e-9;
                        return  Math.abs(dto.minClearRate() - 0.5) < epsilon &&
                                Math.abs(dto.maxClearRate() - 1.0) < epsilon &&
                                dto.minAttempts() == 10L &&
                                dto.maxAttempts() == 50L &&
                                TEST_QUERY.equals(dto.q()) &&
                                dto.maxResult() == 5;
                    }
            ));
        }
    }

    /// Tests for getting a random level.
    @Nested
    @DisplayName("When getting a random searched level")
            /* default */ class WhenGettingRandomSearchedLevel {

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK when a level is found")
            /* default */ void testGetRandomSearchedLevel200() {
            when(levelSearchService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(Optional.of(createTestLevel(LEVEL1)));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(LEVELS_SEARCH_RANDOM)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(CLEAR_CONDITION_TYPE).isEqualTo(NONE);
        }

        @Test
        @DisplayName("GET /levels/search/random should return 404 NOT FOUND when no level matches")
            /* default */ void testGetRandomSearchedLevel404() {
            when(levelSearchService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(Optional.empty());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(LEVELS_SEARCH_RANDOM)
                    .exchange()
                    .expectStatus().isNotFound();
        }

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK with all parameters specified")
            /* default */ void testGetRandomSearchedLevel200WithAllParams() {
            when(levelSearchService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(Optional.of(createTestLevel(LEVEL1)));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(LEVELS_SEARCH_RANDOM)
                            .queryParam(MIN_CLEAR_RATE, "0.2")
                            .queryParam(MAX_CLEAR_RATE, "0.8")
                            .queryParam(MIN_ATTEMPTS, "5")
                            .queryParam(MAX_ATTEMPTS, "100")
                            .queryParam(THEMES, GROUND_SNOW_THEMES)
                            .queryParam(Q, "jungle")
                            .queryParam(MAX_RESULTS, "10")
                            .build())
                    .exchange()
                    .expectStatus().isOk();
        }

        @Test
        @DisplayName("GET /levels/search/random should return 400 BAD REQUEST when criteria are invalid")
            /* default */ void testGetRandomSearchedLevel400() {
            when(levelSearchService.pickRandomMatch(any(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(LEVELS_SEARCH_RANDOM)
                            .queryParam(MIN_CLEAR_RATE, "0.9")
                            .queryParam(MAX_CLEAR_RATE, "0.1")
                            .build())
                    .exchange()
                    .expectStatus().isBadRequest();
        }

        @Test
        @DisplayName("GET /levels/search/random should pass correct criteria to service")
            /* default */ void testGetRandomSearchedLevelCriteriaPassedCorrectly() {
            when(levelSearchService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(Optional.empty());

            authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(LEVELS_SEARCH_RANDOM)
                            .queryParam(MIN_CLEAR_RATE, "0.3")
                            .queryParam(MAX_CLEAR_RATE, "0.7")
                            .queryParam(MIN_ATTEMPTS, "2")
                            .queryParam(MAX_ATTEMPTS, "20")
                            .queryParam(THEMES, "SNOW")
                            .queryParam(Q, SNOW_QUERY)
                            .queryParam(MAX_RESULTS, "3")
                            .build())
                    .exchange()
                    .expectStatus().isNotFound();

            verify(levelSearchService).pickRandomMatch(argThat(dto ->{
                    final double epsilon = 1e-9;
                    return Math.abs(dto.minClearRate() - 0.3) < epsilon &&
                            Math.abs(dto.maxClearRate() - 0.7) < epsilon &&
                            dto.minAttempts() == 2L &&
                            dto.maxAttempts() == 20L &&
                            SNOW_QUERY.equals(dto.q()) &&
                            dto.maxResult() == 3;
            }
            ), anyLong());
        }
    }





}
