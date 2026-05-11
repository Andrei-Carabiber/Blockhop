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
import org.junit.jupiter.api.*;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


///
/// Unit tests for the LevelController.
/// Verifies HTTP endpoints for creating, retrieving,
/// updating, publishing, and duplicating levels.
///
@SuppressWarnings("java:S112")
@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class, LevelMapper.class})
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

    /// string for search path
    public static final String SEARCH_PATH = "/levels/search";
    /// string for search/random path
    public static final String LEVELS_SEARCH_RANDOM = "/levels/search/random";
    /// string for min clear rate
    public static final String MIN_CLEAR_RATE = "minClearRate";
    /// string for max clear rate
    public static final String MAX_CLEAR_RATE = "maxClearRate";
    /// string for min attempts
    public static final String MIN_ATTEMPTS = "minAttempts";
    /// string for max attempts
    public static final String MAX_ATTEMPTS = "maxAttempts";
    /// string for themes
    public static final String THEMES = "themes";
    /// string for query
    public static final String Q = "q";
    /// string for max results
    public static final String MAX_RESULTS = "maxResults";



    /// The MockMvc instance used to perform HTTP requests.
    @Autowired
    private MockMvc mockMvc;

    /// The ObjectMapper used to serialize request bodies.
    @Autowired
    private ObjectMapper objectMapper;

    /// The mocked LevelService used to stub level-related operations.
    @MockitoBean
    private LevelService levelService;

    /// The mocked UserRepository used to stub user lookups.
    @MockitoBean
    private UserRepository userRepository;


    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5, 20));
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

        mockMvc.perform(post("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath(TITLE).value(LEVEL1))
                .andExpect(jsonPath("$.description").value(""))
                .andExpect(jsonPath("$.clearCondition.type").value(NONE))
                .andExpect(jsonPath("$.clearCondition.targetValue").value(0));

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

        mockMvc.perform(post("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /levels should return all published levels with 200 OK")
    void testGetPublishedLevels() throws Exception {
        when(levelService.getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC))
                .thenReturn(List.of(
                        createTestLevel(LEVEL1),
                        createTestLevel("Level2")
                ));

        mockMvc.perform(get("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value(LEVEL1))
                .andExpect(jsonPath("$[0].creatorName").value(USER1))
                .andExpect(jsonPath("$[1].title").value(LEVEL2))
                .andExpect(jsonPath("$[1].creatorName").value(USER1));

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

            mockMvc.perform(get("/levels/my")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].title").value(LEVEL1))
                    .andExpect(jsonPath("$[0].creatorName").value(USER1))
                    .andExpect(jsonPath("$[1].title").value(LEVEL2))
                    .andExpect(jsonPath("$[1].creatorName").value(USER1));

            verify(levelService).getLevelsCreatedByUser(USER1);
        }

        @Test
        @DisplayName("GET /levels/my should return an empty list if the user has no levels")
        void testGetMyLevelsEmpty() throws Exception {
            when(levelService.getLevelsCreatedByUser(USER1))
                    .thenReturn(List.of());

            mockMvc.perform(get("/levels/my")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());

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

            mockMvc.perform(get("/levels/testId")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(TITLE).value(LEVEL1))
                    .andExpect(jsonPath("$.creatorId").value(USER1))
                    .andExpect(jsonPath("$.playersPlayed").value(10))
                    .andExpect(jsonPath("$.playersCompleted").value(5))
                    .andExpect(jsonPath("$.clearCondition.type").value(NONE));

            verify(levelService).getLevelById(TEST_ID);
        }

        @Test
        @DisplayName("GET /levels/{id} should return 404 not found if id does not exist")
        void testGetLevel404() throws Exception {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/testId")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isNotFound());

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

            mockMvc.perform(patch("/levels/testLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(TITLE).value(TEST_LEVEL))
                    .andExpect(jsonPath("$.creatorId").value(USER1));
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 404 NOT FOUND if level does not exist")
        void testPatchUpdateLevel404() throws Exception {
            when(levelService.updateLevelProperties(eq(NO_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(patch("/levels/NoLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() throws Exception {
            when(levelService.updateLevelProperties(eq(FORBIDDEN_LEVEL), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new SecurityException());

            mockMvc.perform(patch("/levels/ForbiddenLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if level is published")
        void testPatchUpdateLevelForbiddenIllegalState() throws Exception {
            when(levelService.updateLevelProperties(eq("PublishedLevel"), eq(USER1), any(UpdateLevelPropertiesDto.class)))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(patch("/levels/PublishedLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1)))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isConflict());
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

            mockMvc.perform(post("/levels/testLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath(TITLE).value("LevelTest (Copy)"));
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() throws Exception {
            final Level testLevel = createTestLevel(TEST_LEVEL);

            when(levelService.getLevelById(TESTLEVEL)).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, USER2)).thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() throws Exception {
            when(levelService.getLevelById(NO_LEVEL)).thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());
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

            mockMvc.perform(post("/levels/testLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
        void testPostPublishLevel404() throws Exception {
            when(levelService.publishLevel(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
        void testPostPublishLevel403Security() throws Exception {
            when(levelService.publishLevel(TESTLEVEL, USER2))
                    .thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if level is not publishable")
        void testPostPublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.publishLevel("NotPublishable", USER1))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(post("/levels/NotPublishable/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isConflict());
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

            mockMvc.perform(post("/levels/testLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
        void testPostUnpublishLevel404() throws Exception {
            when(levelService.unpublishLevel(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
        void testPostUnpublishLevel403Security() throws Exception {
            when(levelService.unpublishLevel(TESTLEVEL, USER2))
                    .thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if level is not published")
        void testPostUnpublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.unpublishLevel("NotPublished", USER1))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(post("/levels/NotPublished/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isConflict());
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

            mockMvc.perform(get("/levels/testLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.clearCondition.type").value(NONE));
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 403 FORBIDDEN if access denied")
        void testGetLevelForPlay403() throws Exception {
            when(levelService.getLevelForPlay(FORBIDDEN_LEVEL, USER2))
                    .thenThrow(new SecurityException());
            when(levelService.getLevelById(FORBIDDEN_LEVEL))
                    .thenReturn(createTestLevel(FORBIDDEN_LEVEL));

            mockMvc.perform(get("/levels/ForbiddenLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 404 NOT FOUND if level does not exist")
        void testGetLevelForPlay404() throws Exception {
            when(levelService.getLevelForPlay(NO_LEVEL, USER1))
                    .thenThrow(new NoSuchElementException());
            when(levelService.getLevelById(NO_LEVEL))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/NoLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());
        }
    }

    /// Tests for uploading a thumbnail to a level.
    @Nested
    @DisplayName("When uploading a thumbnail")
            /* default */ class WhenUploadingAThumbnail {

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 404 NOT FOUND if level does not exist")
        void testPostUploadThumbnail404() throws Exception {
            when(levelService.uploadThumbnail(eq(NO_LEVEL), eq(USER1), any()))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(multipart("/levels/NoLevel/thumbnail")
                            .file("thumbnail", new byte[0])
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                    .andExpect(status().isNotFound());
            verify(levelService).uploadThumbnail(eq(NO_LEVEL), eq(USER1), any());
        }

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 403 FORBIDDEN if user is not owner")
        void testPostUploadThumbnail403() throws Exception {
            when(levelService.uploadThumbnail(eq(TESTLEVEL), eq(USER2), any()))
                    .thenThrow(new SecurityException());

            mockMvc.perform(multipart("/levels/testLevel/thumbnail")
                            .file("thumbnail", new byte[0])
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                    .andExpect(status().isForbidden());
            verify(levelService).uploadThumbnail(eq(TESTLEVEL), eq(USER2), any());
        }

        @Test
        @DisplayName("POST /levels/{id}/thumbnail should return 200 OK")
        void testPostUploadThumbnail200() throws Exception {
            when(levelService.uploadThumbnail(eq(TESTLEVEL), eq(USER1), any()))
                    .thenReturn(createTestLevel(TESTLEVEL));

            mockMvc.perform(multipart("/levels/testLevel/thumbnail")
                            .file("thumbnail", new byte[0])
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
            /* default */ void testGetSearchedLevels200WithDefaults()  {
            when(levelService.searchLevels(any()))
                    .thenReturn(List.of(createTestLevel(LEVEL1), createTestLevel(LEVEL2)));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PATH)
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andExpect(MockMvcResultMatchers.jsonPath("$").isArray())
                        .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value(LEVEL1))
                        .andExpect(MockMvcResultMatchers.jsonPath("$[1].title").value(LEVEL2)).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with all parameters specified")
            /* default */ void testGetSearchedLevels200WithAllParams() {
            when(levelService.searchLevels(any()))
                    .thenReturn(List.of(createTestLevel(LEVEL1)));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PATH)
                                .param(MIN_CLEAR_RATE, "0.2")
                                .param(MAX_CLEAR_RATE, "0.8")
                                .param(MIN_ATTEMPTS, "5")
                                .param(MAX_ATTEMPTS, "100")
                                .param(THEMES, "GROUND,SNOW")
                                .param(Q, "jungle")
                                .param(MAX_RESULTS, "10")
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andExpect(MockMvcResultMatchers.jsonPath("$[0].title").value(LEVEL1)).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search should return 200 OK with empty list when no levels match")
            /* default */ void testGetSearchedLevels200Empty() {
            when(levelService.searchLevels(any()))
                    .thenReturn(List.of());

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PATH)
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andExpect(MockMvcResultMatchers.jsonPath("$").isArray())
                        .andExpect(MockMvcResultMatchers.jsonPath("$").isEmpty()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search should return 400 BAD REQUEST when criteria are invalid")
            /* default */ void testGetSearchedLevels400() {
            when(levelService.searchLevels(any()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PATH)
                                .param(MIN_CLEAR_RATE, "0.9")
                                .param(MAX_CLEAR_RATE, "0.1") // min > max — invalid
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isBadRequest()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(400, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search should pass correct criteria to service")
            /* default */ void testGetSearchedLevelsCriteriaPassedCorrectly()  {
            when(levelService.searchLevels(any()))
                    .thenReturn(List.of());

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(SEARCH_PATH)
                                .param(MIN_CLEAR_RATE, "0.5")
                                .param(MAX_CLEAR_RATE, "1.0")
                                .param(MIN_ATTEMPTS, "10")
                                .param(MAX_ATTEMPTS, "50")
                                .param(THEMES, "GROUND")
                                .param(Q, "test")
                                .param(MAX_RESULTS, "5")
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());

            verify(levelService).searchLevels(argThat(dto ->
                    dto.minClearRate() == 0.5 &&
                            dto.maxClearRate() == 1.0 &&
                            dto.minAttempts() == 10L &&
                            dto.maxAttempts() == 50L &&
                            "test".equals(dto.q()) &&
                            dto.maxResult() == 5
            ));
        }
    }

    /// Tests for getting a random level.
    @Nested
    @DisplayName("When getting a random searched level")
            /* default */ class WhenGettingRandomSearchedLevel {

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK when a level is found")
            /* default */ void testGetRandomSearchedLevel200()  {
            final Level testLevel = createTestLevel(LEVEL1);

            when(levelService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(java.util.Optional.of(testLevel));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(LEVELS_SEARCH_RANDOM)
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andExpect(MockMvcResultMatchers.jsonPath("$.clearCondition.type").value(NONE)).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search/random should return 404 NOT FOUND when no level matches")
            /* default */ void testGetRandomSearchedLevel404()  {
            when(levelService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(java.util.Optional.empty());

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(LEVELS_SEARCH_RANDOM)
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isNotFound()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(404, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search/random should return 200 OK with all parameters specified")
            /* default */ void testGetRandomSearchedLevel200WithAllParams()  {
            final Level testLevel = createTestLevel(LEVEL1);

            when(levelService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(java.util.Optional.of(testLevel));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(LEVELS_SEARCH_RANDOM)
                                .param(MIN_CLEAR_RATE, "0.2")
                                .param(MAX_CLEAR_RATE, "0.8")
                                .param(MIN_ATTEMPTS, "5")
                                .param(MAX_ATTEMPTS, "100")
                                .param(THEMES, "GROUND,SNOW")
                                .param(Q, "jungle")
                                .param(MAX_RESULTS, "10")
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isOk()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(200, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search/random should return 400 BAD REQUEST when criteria are invalid")
            /* default */ void testGetRandomSearchedLevel400()  {
            when(levelService.pickRandomMatch(any(), anyLong()))
                    .thenThrow(new IllegalArgumentException("Invalid criteria"));

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(LEVELS_SEARCH_RANDOM)
                                .param(MIN_CLEAR_RATE, "0.9")
                                .param(MAX_CLEAR_RATE, "0.1") // min > max — invalid
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isBadRequest()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(400, result.getResponse().getStatus());
        }

        @Test
        @DisplayName("GET /levels/search/random should pass correct criteria to service")
            /* default */ void testGetRandomSearchedLevelCriteriaPassedCorrectly()  {
            when(levelService.pickRandomMatch(any(), anyLong()))
                    .thenReturn(java.util.Optional.empty());

            final MvcResult result;
            try {
                result = mockMvc.perform(MockMvcRequestBuilders.get(LEVELS_SEARCH_RANDOM)
                                .param(MIN_CLEAR_RATE, "0.3")
                                .param(MAX_CLEAR_RATE, "0.7")
                                .param(MIN_ATTEMPTS, "2")
                                .param(MAX_ATTEMPTS, "20")
                                .param(THEMES, "SNOW")
                                .param(Q, "snow")
                                .param(MAX_RESULTS, "3")
                                .with(SecurityMockMvcRequestPostProcessors.oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                        .andExpect(MockMvcResultMatchers.status().isNotFound()).andReturn();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Assertions.assertEquals(404, result.getResponse().getStatus());

            verify(levelService).pickRandomMatch(argThat(dto ->
                    dto.minClearRate() == 0.3 &&
                            dto.maxClearRate() == 0.7 &&
                            dto.minAttempts() == 2L &&
                            dto.maxAttempts() == 20L &&
                            "snow".equals(dto.q()) &&
                            dto.maxResult() == 3
            ), anyLong());
        }
    }

}