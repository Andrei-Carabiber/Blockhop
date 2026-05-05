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
import tools.jackson.databind.ObjectMapper;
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

import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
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
@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class, LevelMapper.class})
class LevelControllerTest {

        /// The default name we use when we just need a generic level to test with.
        private static final String TEST_LEVEL = "LevelTest";

        /// First sample level name, useful for checking lists and basic creation.
        private static final String LEVEL1 = "Level1";

        /// Second sample level name, mostly used to test sorting or multiple entries.
        private static final String LEVEL2 = "Level2";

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

        /// A generic ID used for simple lookup tests by identifier.
        private static final String TEST_ID = "testId";

        /// A specific string identifier for a level used throughout the test suites.
        private static final String TESTLEVEL = "testLevel";

        /// The string representation of the default clear condition type.
        private static final String NONE = "NONE";

        @Autowired
        private MockMvc mockMvc;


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

        private Level createTestLevel(final String name) {
                return new Level(name, USER1, "", new WorldLayer(), new ObjectLayer(), new ClearCondition());
        }

    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    private Level createTestLevel(final String name) {
        return new Level(name, USER1, "", new WorldLayer(), new ObjectLayer(), new ClearCondition());
    }

    private UpdateLevelPropertiesDto createTestUpdateLevelPropertiesDto() {
        return new UpdateLevelPropertiesDto(
                "New Title",
                "New Description",
                new ClearConditionDto(NONE, 0),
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
        @DisplayName("POST /levels should create a level with 201 CREATED")
        void testPostCreateLevel() throws Exception {
                CreateLevelDto dto = new CreateLevelDto(
                                null,
                                LEVEL1,
                                "",
                                new ClearConditionDto(NONE, 0),
                                null);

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
                CreateLevelDto dto = new CreateLevelDto(
                                null,
                                LEVEL1,
                                "",
                                new ClearConditionDto("BAD EXAMPLE", -99_999),
                                null);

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
                                                createTestLevel("Level2")));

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
                                                        createTestLevel(LEVEL2)));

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

                        when(levelService.updateLevelProperties(eq(TESTLEVEL), eq(USER1),
                                        any(UpdateLevelPropertiesDto.class)))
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
                        when(levelService.updateLevelProperties(eq(NO_LEVEL), eq(USER1),
                                        any(UpdateLevelPropertiesDto.class)))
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
                        when(levelService.updateLevelProperties(eq(FORBIDDEN_LEVEL), eq(USER1),
                                        any(UpdateLevelPropertiesDto.class)))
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
                        when(levelService.updateLevelProperties(eq("PublishedLevel"), eq(USER1),
                                        any(UpdateLevelPropertiesDto.class)))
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

        /**
         * Test class for deleteOwnLevel(final String levelId, final String userId).
         */
        @Nested
        @DisplayName("When deleting a level")
        class WhenDeletingALevel {

                @Test
                @DisplayName("DELETE /levels/{id} should return 200 OK")
                void testDeleteLevel200() throws Exception {
                        mockMvc.perform(delete("/levels/testLevel")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isOk());

                        verify(levelService).deleteOwnLevel(TESTLEVEL, USER1);
                }

                @Test
                @DisplayName("DELETE /levels/{id} should return 404 NOT FOUND if level does not exist")
                void testDeleteLevel404() throws Exception {
                        doThrow(new NoSuchElementException())
                                        .when(levelService).deleteOwnLevel(NO_LEVEL, USER1);

                        mockMvc.perform(delete("/levels/NoLevel")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isNotFound());

                        verify(levelService).deleteOwnLevel(NO_LEVEL, USER1);
                }

                @Test
                @DisplayName("DELETE /levels/{id} should return 403 FORBIDDEN if user is not owner")
                void testDeleteLevel403() throws Exception {
                        doThrow(new SecurityException())
                                        .when(levelService).deleteOwnLevel(TESTLEVEL, USER2);

                        mockMvc.perform(delete("/levels/testLevel")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                                        .andExpect(status().isForbidden());

                        verify(levelService).deleteOwnLevel(TESTLEVEL, USER2);
                }
        }

        @Nested
        @DisplayName("When publishing a level")
        class WhenPublishingALevel {

                @Test
                @DisplayName("POST /levels/{id}/publish should return 200 OK")
                void testPostPublishLevel200() throws Exception {
                        when(levelService.publishLevel(eq(TESTLEVEL), eq(USER1)))
                                        .thenReturn(createTestLevel(TESTLEVEL));

                        mockMvc.perform(post("/levels/testLevel/publish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isOk());
                }

                @Test
                @DisplayName("POST /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
                void testPostPublishLevel404() throws Exception {
                        when(levelService.publishLevel(eq(NO_LEVEL), eq(USER1)))
                                        .thenThrow(new NoSuchElementException());

                        mockMvc.perform(post("/levels/NoLevel/publish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isNotFound());
                }

                @Test
                @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
                void testPostPublishLevel403Security() throws Exception {
                        when(levelService.publishLevel(eq(TESTLEVEL), eq(USER2)))
                                        .thenThrow(new SecurityException());

                        mockMvc.perform(post("/levels/testLevel/publish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                                        .andExpect(status().isForbidden());
                }

                @Test
                @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if level is not publishable")
                void testPostPublishLevelForbiddenIllegalState() throws Exception {
                        when(levelService.publishLevel(eq("NotPublishable"), eq(USER1)))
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
                        when(levelService.unpublishLevel(eq(TESTLEVEL), eq(USER1)))
                                        .thenReturn(createTestLevel(TESTLEVEL));

                        mockMvc.perform(post("/levels/testLevel/unpublish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isOk());
                }

                @Test
                @DisplayName("POST /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
                void testPostUnpublishLevel404() throws Exception {
                        when(levelService.unpublishLevel(eq(NO_LEVEL), eq(USER1)))
                                        .thenThrow(new NoSuchElementException());

                        mockMvc.perform(post("/levels/NoLevel/unpublish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isNotFound());
                }

                @Test
                @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
                void testPostUnpublishLevel403Security() throws Exception {
                        when(levelService.unpublishLevel(eq(TESTLEVEL), eq(USER2)))
                                        .thenThrow(new SecurityException());

                        mockMvc.perform(post("/levels/testLevel/unpublish")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER2))))
                                        .andExpect(status().isForbidden());
                }

                @Test
                @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if level is not published")
                void testPostUnpublishLevelForbiddenIllegalState() throws Exception {
                        when(levelService.unpublishLevel(eq("NotPublished"), eq(USER1)))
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

                        when(levelService.getLevelForPlay(eq(TESTLEVEL), eq(USER1)))
                                        .thenReturn(testLevel);

                        mockMvc.perform(get("/levels/testLevel/play")
                                        .with(oauth2Login().attributes(attrs -> attrs.put(SUB, USER1))))
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.clearCondition.type").value(NONE));
                }

                @Test
                @DisplayName("GET /levels/{id}/play should return 403 FORBIDDEN if access denied")
                void testGetLevelForPlay403() throws Exception {
                        when(levelService.getLevelForPlay(eq(FORBIDDEN_LEVEL), eq(USER2)))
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
                        when(levelService.getLevelForPlay(eq(NO_LEVEL), eq(USER1)))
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

}