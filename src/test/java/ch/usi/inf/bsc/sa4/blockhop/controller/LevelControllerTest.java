package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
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
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LevelController.class)
@DisplayName("The level controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class LevelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LevelService levelService;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        when(levelService.getLevelStats(any(Level.class)))
                .thenReturn(new LevelService.LevelStats(10, 5, 0.5));
    }

    private Level createTestLevel(String name, String creatorId) {
        return new Level(name, creatorId, "", new WorldLayer(), new ObjectLayer(), new ClearCondition());
    }

    private UpdateLevelPropertiesDto createTestUpdateLevelPropertiesDto() {
        return new UpdateLevelPropertiesDto(
                "New Title",
                "New Description",
                new ClearConditionDto("NONE", 0)
        );
    }

    @Test
    @DisplayName("POST /levels should create a level with 201 CREATED")
    void testPostCreateLevel() throws Exception {
        CreateLevelDto dto = new CreateLevelDto(
                null,
                "Level1",
                "",
                new ClearConditionDto("NONE", 0)
        );

        when(levelService.createLevel(any(), any(), any(), any(), any(), anyString(), anyInt()))
                .thenReturn(createTestLevel("Level1", "User1"));

        mockMvc.perform(post("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Level1"))
                .andExpect(jsonPath("$.description").value(""))
                .andExpect(jsonPath("$.clearCondition.type").value("NONE"))
                .andExpect(jsonPath("$.clearCondition.targetValue").value(0));

        verify(levelService).createLevel(
                eq("Level1"),
                eq("User1"),
                eq(""),
                any(WorldLayer.class),
                any(ObjectLayer.class),
                eq("NONE"),
                eq(0));
    }

    @Test
    @DisplayName("POST /levels should return 400 bad request if clearCondition is invalid")
    void testPostCreateLevel400() throws Exception {
        CreateLevelDto dto = new CreateLevelDto(
                null,
                "Level1",
                "",
                new ClearConditionDto("BAD EXAMPLE", -99999)
        );

        when(levelService
                .createLevel(any(), any(), any(), any(), any(), anyString(), anyInt()))
                .thenThrow(new IllegalArgumentException());

        mockMvc.perform(post("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /levels should return all published levels with 200 OK")
    void testGetPublishedLevels() throws Exception {
        when(levelService.getPublishedLevels())
                .thenReturn(List.of(
                        createTestLevel("Level1", "User1"),
                        createTestLevel("Level2", "User1")
                ));

        mockMvc.perform(get("/levels")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Level1"))
                .andExpect(jsonPath("$[0].creatorName").value("User1"))
                .andExpect(jsonPath("$[1].title").value("Level2"))
                .andExpect(jsonPath("$[1].creatorName").value("User1"));

        verify(levelService).getPublishedLevels();
    }

    @Nested
    @DisplayName("When getting my levels")
    class WhenGettingMyLevels {

        @Test
        @DisplayName("GET /levels/my should return all levels created by the authenticated user with 200 OK")
        void testGetMyLevels200() throws Exception {
            when(levelService.getLevelsCreatedByUser("User1"))
                    .thenReturn(List.of(
                            createTestLevel("Level1", "User1"),
                            createTestLevel("Level2", "User1")
                    ));

            mockMvc.perform(get("/levels/my")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].title").value("Level1"))
                    .andExpect(jsonPath("$[0].creatorName").value("User1"))
                    .andExpect(jsonPath("$[1].title").value("Level2"))
                    .andExpect(jsonPath("$[1].creatorName").value("User1"));

            verify(levelService).getLevelsCreatedByUser("User1");
        }

        @Test
        @DisplayName("GET /levels/my should return an empty list if the user has no levels")
        void testGetMyLevelsEmpty() throws Exception {
            when(levelService.getLevelsCreatedByUser("User1"))
                    .thenReturn(List.of());

            mockMvc.perform(get("/levels/my")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$").isEmpty());

            verify(levelService).getLevelsCreatedByUser("User1");
        }
    }

    @Nested
    @DisplayName("When getting a level")
    class WhenGettingALevel {

        @Test
        @DisplayName("GET /levels/{id} should return the level with 200 OK")
        void testGetLevel200() throws Exception {
            Level level = createTestLevel("Level1", "User1");

            when(levelService.getLevelById(any())).thenReturn(level);

            mockMvc.perform(get("/levels/testId")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Level1"))
                    .andExpect(jsonPath("$.creatorId").value("User1"))
                    .andExpect(jsonPath("$.playersPlayed").value(10))
                    .andExpect(jsonPath("$.playersCompleted").value(5))
                    .andExpect(jsonPath("$.clearCondition.type").value("NONE"));

            verify(levelService).getLevelById("testId");
        }

        @Test
        @DisplayName("GET /levels/{id} should return 404 not found if id does not exist")
        void testGetLevel404() throws Exception {
            when(levelService.getLevelById(any())).thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/testId")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isNotFound());

            verify(levelService).getLevelById("testId");
        }
    }

    @Nested
    @DisplayName("When updating a level")
    class WhenUpdatingALevel {

        @Test
        @DisplayName("PATCH /levels/{id} should return 200 OK")
        void testPatchUpdateLevel200() throws Exception {
            Level testLevel = createTestLevel("LevelTest", "User1");

            when(levelService.updateLevelProperties(eq("testLevel"), eq("User1"), any(), any(), anyString(), anyInt()))
                    .thenReturn(testLevel);

            mockMvc.perform(patch("/levels/testLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("LevelTest"))
                    .andExpect(jsonPath("$.creatorId").value("User1"));
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 404 NOT FOUND if level does not exist")
        void testPatchUpdateLevel404() throws Exception {
            when(levelService.updateLevelProperties(eq("NoLevel"), eq("User1"), any(), any(), anyString(), anyInt()))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(patch("/levels/NoLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if user is not creator")
        void testPatchUpdateLevel403Security() throws Exception {
            when(levelService.updateLevelProperties(eq("ForbiddenLevel"), eq("User1"), any(), any(), anyString(), anyInt()))
                    .thenThrow(new SecurityException());

            mockMvc.perform(patch("/levels/ForbiddenLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("PATCH /levels/{id} should return 403 FORBIDDEN if level is published")
        void testPatchUpdateLevelForbiddenIllegalState() throws Exception {
            when(levelService.updateLevelProperties(eq("PublishedLevel"), eq("User1"), any(), any(), anyString(), anyInt()))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(patch("/levels/PublishedLevel")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1")))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createTestUpdateLevelPropertiesDto())))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("When duplicating a level")
    class WhenDuplicatingALevel {

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 201 Created")
        void testPostDuplicateLevel201() throws Exception {
            Level testLevel = createTestLevel("LevelTest", "User1");
            Level duplicate = createTestLevel("LevelTest (Copy)", "User1");

            when(levelService.getLevelById("testLevel")).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, "User1")).thenReturn(duplicate);

            mockMvc.perform(post("/levels/testLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.title").value("LevelTest (Copy)"));
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 403 FORBIDDEN if user is not creator")
        void testPostDuplicateLevel403() throws Exception {
            Level testLevel = createTestLevel("LevelTest", "User1");

            when(levelService.getLevelById("testLevel")).thenReturn(testLevel);
            when(levelService.duplicateOwnLevel(testLevel, "User2")).thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/duplicate should return 404 NOT FOUND if level does not exist")
        void testPostDuplicateLevel404() throws Exception {
            when(levelService.getLevelById("NoLevel")).thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/duplicate")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("When publishing a level")
    class WhenPublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/publish should return 200 OK")
        void testPostPublishLevel200() throws Exception {
            when(levelService.publishLevel(eq("testLevel"), eq("User1")))
                    .thenReturn(createTestLevel("testLevel", "User1"));

            mockMvc.perform(post("/levels/testLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 404 NOT FOUND if level does not exist")
        void testPostPublishLevel404() throws Exception {
            when(levelService.publishLevel(eq("NoLevel"), eq("User1")))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if user is not owner")
        void testPostPublishLevel403Security() throws Exception {
            when(levelService.publishLevel(eq("testLevel"), eq("User2")))
                    .thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/publish should return 403 FORBIDDEN if level is not publishable")
        void testPostPublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.publishLevel(eq("NotPublishable"), eq("User1")))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(post("/levels/NotPublishable/publish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("When unpublishing a level")
    class WhenUnpublishingALevel {

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 200 OK")
        void testPostUnpublishLevel200() throws Exception {
            when(levelService.unpublishLevel(eq("testLevel"), eq("User1")))
                    .thenReturn(createTestLevel("testLevel", "User1"));

            mockMvc.perform(post("/levels/testLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 404 NOT FOUND if level does not exist")
        void testPostUnpublishLevel404() throws Exception {
            when(levelService.unpublishLevel(eq("NoLevel"), eq("User1")))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(post("/levels/NoLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if user is not owner")
        void testPostUnpublishLevel403Security() throws Exception {
            when(levelService.unpublishLevel(eq("testLevel"), eq("User2")))
                    .thenThrow(new SecurityException());

            mockMvc.perform(post("/levels/testLevel/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("POST /levels/{id}/unpublish should return 403 FORBIDDEN if level is not published")
        void testPostUnpublishLevelForbiddenIllegalState() throws Exception {
            when(levelService.unpublishLevel(eq("NotPublished"), eq("User1")))
                    .thenThrow(new IllegalStateException());

            mockMvc.perform(post("/levels/NotPublished/unpublish")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("When getting a level for play")
    class WhenGettingALevelForPlay {

        @Test
        @DisplayName("GET /levels/{id}/play should return 200 OK")
        void testGetLevelForPlay200() throws Exception {
            Level testLevel = createTestLevel("testLevel", "User1");

            when(levelService.getLevelForPlay(eq("testLevel"), eq("User1")))
                    .thenReturn(Optional.of(testLevel));

            mockMvc.perform(get("/levels/testLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.clearCondition.type").value("NONE"));
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 403 FORBIDDEN if access denied")
        void testGetLevelForPlay403() throws Exception {
            when(levelService.getLevelForPlay(eq("ForbiddenLevel"), eq("User2")))
                    .thenReturn(Optional.empty());
            when(levelService.getLevelById("ForbiddenLevel"))
                    .thenReturn(createTestLevel("ForbiddenLevel", "User1"));

            mockMvc.perform(get("/levels/ForbiddenLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User2"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("GET /levels/{id}/play should return 404 NOT FOUND if level does not exist")
        void testGetLevelForPlay404() throws Exception {
            when(levelService.getLevelForPlay(eq("NoLevel"), eq("User1")))
                    .thenReturn(Optional.empty());
            when(levelService.getLevelById("NoLevel"))
                    .thenThrow(new NoSuchElementException());

            mockMvc.perform(get("/levels/NoLevel/play")
                            .with(oauth2Login().attributes(attrs -> attrs.put("sub", "User1"))))
                    .andExpect(status().isNotFound());
        }
    }
}