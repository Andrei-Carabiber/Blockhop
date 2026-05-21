package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelMapperCoordinator;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelSearchService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.EntityExchangeResult;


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
    private static final String TEST_LEVEL_ID = "testLevel";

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

    /// Tolerance used when comparing double parameters captured by Mockito verifications.
    private static final double EPSILON = 1e-9;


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

    /// The mocked coordinator used to stub DTO aggregations.
    @MockitoBean
    private LevelMapperCoordinator levelMapperCoordinator;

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

    private String getBodyString(final EntityExchangeResult<byte[]> result) {
        final byte[] body = result.getResponseBody();
        return body == null
                ? ""
                : new String(body, StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("POST /levels should create a level with 201 CREATED")
    void testPostCreateLevel() {
        final CreateLevelDto dto = new CreateLevelDto(
                null,
                LEVEL1,
                "",
                new ClearConditionDto(NONE, 0),
                null,
                null
        );

        final Level created = createTestLevel(LEVEL1);

        when(levelService.createLevel(anyString(), any(CreateLevelDto.class)))
                .thenReturn(created);

        when(levelMapperCoordinator.buildCreateResponse(created))
                .thenReturn(new CreateLevelDto(
                        null,
                        LEVEL1,
                        "",
                        new ClearConditionDto(NONE, 0),
                        null,
                        null
                ));

        final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                .post().uri(LEVELS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectBody()
                .returnResult();

        verify(levelService).createLevel(eq(USER1), any(CreateLevelDto.class));

        final String json = getBodyString(result);

        Assertions.assertAll(
                () -> Assertions.assertEquals(HttpStatus.CREATED, result.getStatus()),
                () -> Assertions.assertNotNull(result.getResponseBody()),
                () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, TITLE)),
                () -> Assertions.assertEquals("", JsonPath.read(json, "$.description")),
                () -> Assertions.assertEquals(NONE, JsonPath.read(json, CLEAR_CONDITION_TYPE)),
                () -> Assertions.assertEquals(Integer.valueOf(0), JsonPath.read(json, "$.clearCondition.targetValue"))
        );
    }

    @Test
    @DisplayName("POST /levels should return 400 bad request if clearCondition is invalid")
    void testPostCreateLevel400() {
        final CreateLevelDto dto = new CreateLevelDto(
                null,
                LEVEL1,
                "",
                new ClearConditionDto("BAD EXAMPLE", -99_999),
                null,
                null
        );

        when(levelService.createLevel(anyString(), any(CreateLevelDto.class)))
                .thenThrow(new IllegalArgumentException());

        final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                .post().uri(LEVELS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .exchange()
                .expectBody()
                .returnResult();

        Assertions.assertAll(
                () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
        );
    }

    @Test
    @DisplayName("GET /levels should return all published levels with 200 OK")
    void testGetPublishedLevels() {
        final Level lvl1 = createTestLevel(LEVEL1);
        final Level lvl2 = createTestLevel(LEVEL2);

        final LevelSummaryDto dto1 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL1, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);
        final LevelSummaryDto dto2 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL2, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);

        when(levelService.getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC))
                .thenReturn(List.of(lvl1, lvl2));
        when(levelMapperCoordinator.buildSummary(lvl1, Optional.empty())).thenReturn(dto1);
        when(levelMapperCoordinator.buildSummary(lvl2, Optional.empty())).thenReturn(dto2);

        final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                .get().uri(LEVELS_PATH)
                .exchange()
                .expectBody()
                .returnResult();

        verify(levelService).getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC);

        final String json = getBodyString(result);

        Assertions.assertAll(
                () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                () -> Assertions.assertNotNull(result.getResponseBody()),
                () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, FIRST_TITLE)),
                () -> Assertions.assertEquals(USER1, JsonPath.read(json, FIRST_CREATOR_NAME)),
                () -> Assertions.assertEquals(LEVEL2, JsonPath.read(json, SECOND_TITLE)),
                () -> Assertions.assertEquals(USER1, JsonPath.read(json, SECOND_CREATOR_NAME))
        );
    }

    /// Tests for retrieving the authenticated user's levels.
    @Nested
    @DisplayName("When getting my levels")
    class WhenGettingMyLevels {

        @Test
        @DisplayName("GET /levels/my should return all levels created by the authenticated user with 200 OK")
        void testGetMyLevels200() {
            final Level lvl1 = createTestLevel(LEVEL1);
            final Level lvl2 = createTestLevel(LEVEL2);

            final LevelSummaryDto dto1 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL1, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);
            final LevelSummaryDto dto2 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL2, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);

            when(levelService.getLevelsCreatedByUser(USER1)).thenReturn(List.of(lvl1, lvl2));
            when(levelMapperCoordinator.buildSummary(lvl1, Optional.of(USER1))).thenReturn(dto1);
            when(levelMapperCoordinator.buildSummary(lvl2, Optional.of(USER1))).thenReturn(dto2);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(MY_LEVELS_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            verify(levelService).getLevelsCreatedByUser(USER1);

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, FIRST_TITLE)),
                    () -> Assertions.assertEquals(USER1, JsonPath.read(json, FIRST_CREATOR_NAME)),
                    () -> Assertions.assertEquals(LEVEL2, JsonPath.read(json, SECOND_TITLE)),
                    () -> Assertions.assertEquals(USER1, JsonPath.read(json, SECOND_CREATOR_NAME))
            );
        }

        @Test
        @DisplayName("GET /levels/my should return an empty list if the user has no levels")
        void testGetMyLevelsEmpty() {
            when(levelService.getLevelsCreatedByUser(USER1))
                    .thenReturn(List.of());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(MY_LEVELS_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            verify(levelService).getLevelsCreatedByUser(USER1);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals("[]", getBodyString(result).trim())
            );
        }
    }

    /// Tests for fetching a level by ID.
    @Nested
    @DisplayName("When getting a level")
    class WhenGettingALevel {

        @Test
        @DisplayName("GET /levels/{id} should return the level with 200 OK")
        void testGetLevel200() {
            final Level level = createTestLevel(LEVEL1);
            final LevelDetailsDto detailsDto = new LevelDetailsDto(TEST_LEVEL_ID, LEVEL1, "", USER1, new WorldLayer(), new ObjectLayer(), 10, 5, 0.5, new ClearConditionDto(NONE, 0), "", "", new ArrayList<>(), false, 0, 0, 0, ReactionType.NONE);

            when(levelService.getLevelById(any())).thenReturn(level);
            when(levelMapperCoordinator.buildDetails(level, Optional.of(USER2))).thenReturn(detailsDto);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .get().uri(TEST_ID_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            verify(levelService).getLevelById(TEST_ID);

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, TITLE)),
                    () -> Assertions.assertEquals(USER1, JsonPath.read(json, "$.creatorId")),
                    () -> Assertions.assertEquals(Integer.valueOf(10), JsonPath.read(json, "$.playersPlayed")),
                    () -> Assertions.assertEquals(Integer.valueOf(5), JsonPath.read(json, "$.playersCompleted")),
                    () -> Assertions.assertEquals(NONE, JsonPath.read(json, CLEAR_CONDITION_TYPE))
            );
        }

        @Test
        @DisplayName("GET /levels/{id} should return 404 not found if id does not exist")
        void testGetLevel404() {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .get().uri(TEST_ID_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            verify(levelService).getLevelById(TEST_ID);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }
    }

    /// Tests for updating properties on an existing level.
    @Nested
    @DisplayName("When updating a level")
    class WhenUpdatingALevel {

        @Test
        @DisplayName("PATCH /levels/{id} should return 200 OK")
        void testPatchUpdateLevel200() {
            final Level testLevel = createTestLevel(TEST_LEVEL);
            final LevelDetailsDto detailsDto = new LevelDetailsDto(TEST_LEVEL_ID, TEST_LEVEL, "", USER1, new WorldLayer(), new ObjectLayer(), 0, 0, 0.0, new ClearConditionDto(NONE, 0), "", "", new ArrayList<>(), false, 0, 0, 0, ReactionType.NONE);

            when(levelService.updateLevelProperties(eq(TEST_LEVEL_ID), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenReturn(testLevel);
            when(levelMapperCoordinator.buildDetails(testLevel, Optional.of(USER1))).thenReturn(detailsDto);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .patch().uri(TEST_LEVEL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(TEST_LEVEL, JsonPath.read(json, TITLE)),
                    () -> Assertions.assertEquals(USER1, JsonPath.read(json, "$.creatorId"))
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 404 NOT FOUND if level does not exist")
        void testPatchUpdateLevel404() {
            when(levelService.updateLevelProperties(eq(NO_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .patch().uri(NO_LEVEL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() {
            when(levelService.updateLevelProperties(eq(FORBIDDEN_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new SecurityException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .patch().uri(FORBIDDEN_LEVEL_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 409 Conflict if level is published")
        void testPatchUpdateLevelForbiddenIllegalState() {
            when(levelService.updateLevelProperties(eq("PublishedLevel"), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new IllegalStateException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .patch().uri("/levels/PublishedLevel")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(createTestUpdateLevelPropertiesDto())
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }


    /// Tests for creating level duplicates.
    @Nested
    @DisplayName("When duplicating a level")
    class WhenDuplicatingALevel {

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 201 Created")
        void testPostDuplicateLevel201() {
            final Level testLevel = createTestLevel(TEST_LEVEL);
            final Level duplicate = createTestLevel(COPIED_TEST_LEVEL);
            final LevelDetailsDto detailsDto = new LevelDetailsDto(TEST_LEVEL_ID, COPIED_TEST_LEVEL, "", USER1, new WorldLayer(), new ObjectLayer(), 0, 0, 0.0, new ClearConditionDto(NONE, 0), "", "", new ArrayList<>(), false, 0, 0, 0, ReactionType.NONE);

            when(levelService.getLevelById(TEST_LEVEL_ID)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER1)).thenReturn(duplicate);
            when(levelMapperCoordinator.buildDetails(duplicate, Optional.of(USER1))).thenReturn(detailsDto);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/duplicate")
                    .exchange()
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CREATED, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(COPIED_TEST_LEVEL, JsonPath.read(json, TITLE))
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() {
            final Level testLevel = createTestLevel(TEST_LEVEL);

            when(levelService.getLevelById(TEST_LEVEL_ID)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER2)).thenThrow(new SecurityException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/duplicate")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() {
            when(levelService.getLevelById(NO_LEVEL)).thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/duplicate")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }
    }

    /// Tests for publishing a level.
    @Nested
    @DisplayName("When publishing a level")
    class WhenPublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/publish should return 200 OK")
        void testPostPublishLevel200() {
            when(levelService.publishLevel(TEST_LEVEL_ID, USER1)).thenReturn(createTestLevel(TEST_LEVEL_ID));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/publish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
        void testPostPublishLevel404() {
            when(levelService.publishLevel(NO_LEVEL, USER1)).thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/publish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
        void testPostPublishLevel403Security() {
            when(levelService.publishLevel(TEST_LEVEL_ID, USER2)).thenThrow(new SecurityException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/publish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 409 Conflict if level is not publishable")
        void testPostPublishLevelForbiddenIllegalState() {
            when(levelService.publishLevel("NotPublishable", USER1)).thenThrow(new IllegalStateException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NotPublishable/publish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }

    /// Tests for unpublishing a level.
    @Nested
    @DisplayName("When unpublishing a level")
    class WhenUnpublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 200 OK")
        void testPostUnpublishLevel200() {
            when(levelService.unpublishLevel(TEST_LEVEL_ID, USER1)).thenReturn(createTestLevel(TEST_LEVEL_ID));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/testLevel/unpublish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
        void testPostUnpublishLevel404() {
            when(levelService.unpublishLevel(NO_LEVEL, USER1)).thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NoLevel/unpublish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
        void testPostUnpublishLevel403Security() {
            when(levelService.unpublishLevel(TEST_LEVEL_ID, USER2)).thenThrow(new SecurityException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .post().uri("/levels/testLevel/unpublish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 409 Conflict if level is not published")
        void testPostUnpublishLevelForbiddenIllegalState() {
            when(levelService.unpublishLevel("NotPublished", USER1)).thenThrow(new IllegalStateException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .post().uri("/levels/NotPublished/unpublish")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.CONFLICT, result.getStatus())
            );
        }
    }

    /// Tests for loading level play contexts.
    @Nested
    @DisplayName("When getting a level for play")
    class WhenGettingALevelForPlay {

        @Test
        @DisplayName("GET /levels/{id}/play should return 200 OK")
        void testGetLevelForPlay200() {
            final Level testLevel = createTestLevel(TEST_LEVEL_ID);

            final LevelPlayDto playDto = new LevelPlayDto(
                    TEST_LEVEL_ID,
                    new WorldLayer(),
                    new ObjectLayerDto(new ArrayList<>()),
                    new ClearConditionDto(NONE, 0),
                    "",
                    new ArrayList<>()
            );
            when(levelService.getLevelForPlay(TEST_LEVEL_ID, USER1)).thenReturn(testLevel);
            when(levelMapperCoordinator.buildPlayData(testLevel)).thenReturn(playDto);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/testLevel/play")
                    .exchange()
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(NONE, JsonPath.read(json, CLEAR_CONDITION_TYPE))
            );
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 403 FORBIDDEN if access denied")
        void testGetLevelForPlay403() {
            when(levelService.getLevelForPlay(FORBIDDEN_LEVEL, USER2)).thenThrow(new SecurityException());
            when(levelService.getLevelById(FORBIDDEN_LEVEL)).thenReturn(createTestLevel(FORBIDDEN_LEVEL));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER2)
                    .get().uri("/levels/ForbiddenLevel/play")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.FORBIDDEN, result.getStatus())
            );
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 404 NOT FOUND if level does not exist")
        void testGetLevelForPlay404() {
            when(levelService.getLevelForPlay(NO_LEVEL, USER1)).thenThrow(new NoSuchElementException());
            when(levelService.getLevelById(NO_LEVEL)).thenThrow(new NoSuchElementException());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri("/levels/NoLevel/play")
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }
    }

    /// Tests for uploading a thumbnail to a level.
    /// Uses MockMvc only for multipart requests.
    @Nested
    @DisplayName("When uploading a thumbnail")
            /* default */class WhenUploadingAThumbnail {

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
            when(levelService.uploadThumbnail(eq(TEST_LEVEL_ID), eq(USER2), any()))
                    .thenThrow(new SecurityException());

            mockMvc.perform(multipart(THUMBNAIL_PATH, TEST_LEVEL_ID)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());

            verify(levelService).uploadThumbnail(eq(TEST_LEVEL_ID), eq(USER2), any());
        }

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 200 OK")
        void testPostUploadThumbnail200() throws Exception {
            when(levelService.uploadThumbnail(eq(TEST_LEVEL_ID), eq(USER1), any()))
                    .thenReturn(createTestLevel(TEST_LEVEL_ID));

            mockMvc.perform(multipart(THUMBNAIL_PATH, TEST_LEVEL_ID)
                            .file("thumbnail", new byte[0])
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk());

            verify(levelService).uploadThumbnail(eq(TEST_LEVEL_ID), eq(USER1), any());
        }
    }

    /// Tests for searching levels.
    @Nested
    @DisplayName("When searching levels")
            /* default */class WhenSearchingLevels {

        @Test
        @DisplayName("GET /levels/search should return 200 OK with default parameters")
            /* default */void testGetSearchedLevels200WithDefaults() {
            final Level lvl1 = createTestLevel(LEVEL1);
            final Level lvl2 = createTestLevel(LEVEL2);

            final LevelSummaryDto dto1 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL1, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);
            final LevelSummaryDto dto2 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL2, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);

            when(levelSearchService.searchLevels(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt()))
                    .thenReturn(List.of(lvl1, lvl2));
            when(levelMapperCoordinator.buildSummary(lvl1, Optional.empty())).thenReturn(dto1);
            when(levelMapperCoordinator.buildSummary(lvl2, Optional.empty())).thenReturn(dto2);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(SEARCH_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, FIRST_TITLE)),
                    () -> Assertions.assertEquals(LEVEL2, JsonPath.read(json, SECOND_TITLE))
            );
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with all parameters specified")
            /* default */void testGetSearchedLevels200WithAllParams() {
            final Level lvl1 = createTestLevel(LEVEL1);
            final LevelSummaryDto dto1 = new LevelSummaryDto(TEST_LEVEL_ID, LEVEL1, USER1, true, true, 0, 0, 0.0, 0, "", "", 0, false, 0, 0, 0, ReactionType.NONE);

            when(levelSearchService.searchLevels(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt()))
                    .thenReturn(List.of(lvl1));
            when(levelMapperCoordinator.buildSummary(lvl1, Optional.empty())).thenReturn(dto1);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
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
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(LEVEL1, JsonPath.read(json, FIRST_TITLE))
            );
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with empty list when no levels match")
            /* default */void testGetSearchedLevels200Empty() {
            when(levelSearchService.searchLevels(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt()))
                    .thenReturn(List.of());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(SEARCH_PATH)
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals("[]", getBodyString(result).trim())
            );
        }

        @Test
        @DisplayName("GET /levels/search should return 400 BAD REQUEST when criteria are invalid")
            /* default */void testGetSearchedLevels400() {
            when(levelSearchService.searchLevels(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(SEARCH_PATH)
                            .queryParam(MIN_CLEAR_RATE, "0.9")
                            .queryParam(MAX_CLEAR_RATE, "0.1")
                            .build())
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("GET /levels/search should pass correct criteria to service")
            /* default */void testGetSearchedLevelsCriteriaPassedCorrectly() {
            when(levelSearchService.searchLevels(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt()))
                    .thenReturn(List.of());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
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
                    .expectBody()
                    .returnResult();

            verify(levelSearchService).searchLevels(
                    doubleThat(d -> Math.abs(d - 0.5) < EPSILON),
                    doubleThat(d -> Math.abs(d - 1.0) < EPSILON),
                    eq(10L),
                    eq(50L),
                    eq("GROUND"),
                    eq(TEST_QUERY),
                    eq(5)
            );

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals("[]", getBodyString(result).trim())
            );
        }
    }

    ///  Tests for getting a random level.
    @Nested
    @DisplayName("When getting a random searched level")
            /* default */ class WhenGettingRandomSearchedLevel {

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK when a level is found")
            /* default */ void testGetRandomSearchedLevel200() {
            final Level lvl1 = createTestLevel(LEVEL1);

            final LevelPlayDto playDto = new LevelPlayDto(
                    TEST_LEVEL_ID,
                    new WorldLayer(),
                    new ObjectLayerDto(new ArrayList<>()),
                    new ClearConditionDto(NONE, 0),
                    "",
                    new ArrayList<>()
            );

            when(levelSearchService.pickRandomMatch(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt(), anyLong()))
                    .thenReturn(Optional.of(lvl1));
            when(levelMapperCoordinator.buildPlayData(lvl1)).thenReturn(playDto);

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(LEVELS_SEARCH_RANDOM)
                    .exchange()
                    .expectBody()
                    .returnResult();

            final String json = getBodyString(result);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus()),
                    () -> Assertions.assertNotNull(result.getResponseBody()),
                    () -> Assertions.assertEquals(NONE, JsonPath.read(json, CLEAR_CONDITION_TYPE))
            );
        }

        @Test
        @DisplayName("GET /levels/search/random should return 404 NOT FOUND when no level matches")
            /* default */ void testGetRandomSearchedLevel404() {
            when(levelSearchService.pickRandomMatch(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt(), anyLong()))
                    .thenReturn(Optional.empty());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(LEVELS_SEARCH_RANDOM)
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK with all parameters specified")
            /* default */ void testGetRandomSearchedLevel200WithAllParams() {
            when(levelSearchService.pickRandomMatch(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt(), anyLong()))
                    .thenReturn(Optional.of(createTestLevel(LEVEL1)));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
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
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.OK, result.getStatus())
            );
        }

        @Test
        @DisplayName("GET /levels/search/random should return 400 BAD REQUEST when criteria are invalid")
            /* default */void testGetRandomSearchedLevel400() {
            when(levelSearchService.pickRandomMatch(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
                    .get().uri(uriBuilder -> uriBuilder.path(LEVELS_SEARCH_RANDOM)
                            .queryParam(MIN_CLEAR_RATE, "0.9")
                            .queryParam(MAX_CLEAR_RATE, "0.1")
                            .build())
                    .exchange()
                    .expectBody()
                    .returnResult();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.getStatus())
            );
        }

        @Test
        @DisplayName("GET /levels/search/random should pass correct criteria to service")
            /* default */void testGetRandomSearchedLevelCriteriaPassedCorrectly() {
            when(levelSearchService.pickRandomMatch(anyDouble(), anyDouble(), anyLong(), anyLong(), anyString(), anyString(), anyInt(), anyLong()))
                    .thenReturn(Optional.empty());

            final EntityExchangeResult<byte[]> result = authenticatedClients.authenticatedClient(USER1)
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
                    .expectBody()
                    .returnResult();

            verify(levelSearchService).pickRandomMatch(
                    doubleThat(d -> Math.abs(d - 0.3) < EPSILON),
                    doubleThat(d -> Math.abs(d - 0.7) < EPSILON),
                    eq(2L),
                    eq(20L),
                    eq("SNOW"),
                    eq(SNOW_QUERY),
                    eq(3),
                    anyLong()
            );

            Assertions.assertAll(
                    () -> Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatus())
            );
        }
    }
}