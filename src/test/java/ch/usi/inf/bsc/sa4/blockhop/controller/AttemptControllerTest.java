package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the AttemptController. Verifies HTTP endpoints for starting,
 * completing, and retrieving attempts.
 */
@WebMvcTest(AttemptController.class)
@DisplayName("The attempt controller")
@AutoConfigureRestTestClient
@Import({ SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class })
class AttemptControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AttemptService attemptService;

    @MockitoBean
    private LevelService levelService;

    @MockitoBean
    private UserService userService;

    private Attempt inProgressAttempt;
    private Attempt completedAttempt;
    private Level mockLevel;

    private static final String USER_ID = "user-123";
    private static final String LEVEL_ID = "level-456";
    private static final String ATTEMPT_ID = "attempt-789";
    private static final LocalDateTime START_TIME = LocalDateTime.of(2026, 3, 21, 14, 0);

    /**
     * Initializes mock objects and mock behavior before each test runs.
     */
    @BeforeEach
    void setUp() {
        mockLevel = mock(Level.class);
        when(mockLevel.getId()).thenReturn(LEVEL_ID);

        inProgressAttempt = new Attempt(USER_ID, LEVEL_ID, START_TIME);
        completedAttempt = new Attempt(USER_ID, LEVEL_ID, true, START_TIME, Optional.of(START_TIME.plusMinutes(5)));
    }

    @Test
    @DisplayName("Start Attempt - POST /levels/{id}/attempts - Success (201 Created)")
    void testStartAttemptSuccess() throws Exception {
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(USER_ID, mockLevel)).thenReturn(inProgressAttempt);

        mockMvc.perform(post("/levels/{id}/attempts", LEVEL_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(USER_ID)) // Corretto: userId minuscolo per il JSON
                .andExpect(jsonPath("$.levelId").value(LEVEL_ID)) // Corretto: levelId minuscolo
                .andExpect(jsonPath("$.completed").value(false)); // Corretto: rimosso Boolean.FALSE
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Found (404 Not Found)")
    @WithMockUser("user-123")
    void testStartAttemptLevelNotFound() throws Exception {
        when(levelService.getLevelById("invalid-id")).thenThrow(new NoSuchElementException("Level not found"));

        mockMvc.perform(post("/levels/{id}/attempts", "invalid-id")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Published (400 Bad Request)")
    @WithMockUser("user-123")
    void testStartAttemptLevelNotPublished() throws Exception {
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(USER_ID, mockLevel)).thenThrow(new IllegalArgumentException("Not published"));

        mockMvc.perform(post("/levels/{id}/attempts", LEVEL_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Complete Attempt - POST /attempts/{id}/complete - Success (200 OK)")
    @WithMockUser("user-123")
    void testCompleteAttemptSuccess() throws Exception {

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(ATTEMPT_ID), any(Level.class), any(LocalDateTime.class),
                anyBoolean(), anyInt(), anyInt(), anyInt(), anyInt()))
                .thenReturn(completedAttempt);

        mockMvc.perform(post("/attempts/{id}/complete", ATTEMPT_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID)))
                        .contentType("application/json")
                        .content("""
                        {
                          "levelId": "%s",
                          "endedAt": "%s",
                          "reachedEndGate": true,
                          "coinsCollected": 0,
                          "snailsKilled": 0,
                          "slimesKilled": 0,
                          "boxesBroken": 0
                        }
                        """.formatted(LEVEL_ID, START_TIME.plusMinutes(5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true)); // Corretto: rimosso Boolean.TRUE
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails when Level Not Found (404 Not Found)")
    @WithMockUser("user-123")
    void testCompleteAttemptLevelNotFound() throws Exception {

        when(levelService.getLevelById("wrong-level")).thenThrow(new NoSuchElementException("Level not found"));

        mockMvc.perform(post("/attempts/{id}/complete", ATTEMPT_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID)))
                        .contentType("application/json")
                        .content("""
                        {
                          "levelId": "wrong-level",
                          "endedAt": "%s",
                          "reachedEndGate": false,
                          "coinsCollected": 0,
                          "snailsKilled": 0,
                          "slimesKilled": 0,
                          "boxesBroken": 0
                        }
                        """.formatted(START_TIME.plusMinutes(5))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails with Invalid Attempt Data (400 Bad Request)")
    @WithMockUser("user-123")
    void testCompleteAttemptFailsValidation() throws Exception {

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(anyString(), any(Level.class), any(LocalDateTime.class), anyBoolean(),
                anyInt(), anyInt(), anyInt(), anyInt()))
                .thenThrow(new IllegalArgumentException("Attempt does not belong to this level"));

        mockMvc.perform(post("/attempts/{id}/complete", ATTEMPT_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID)))
                        .contentType("application/json")
                        .content("""
                        {
                          "levelId": "%s",
                          "endedAt": "%s",
                          "reachedEndGate": false,
                          "coinsCollected": 0,
                          "snailsKilled": 0,
                          "slimesKilled": 0,
                          "boxesBroken": 0
                        }
                        """.formatted(LEVEL_ID, START_TIME.plusMinutes(5))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Get User Attempts - GET /levels/{id}/attempts/me - Success with Data (200 OK)")
    @WithMockUser("user-123")
    void testGetAttemptsForUserAndLevel() throws Exception {
        when(attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID))
                .thenReturn(List.of(inProgressAttempt, completedAttempt));

        mockMvc.perform(get("/levels/{id}/attempts/me", LEVEL_ID)
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Get User Stats - GET /stats/me - Success with Data (200 OK)")
    @WithMockUser("user-123")
    void testGetStatsForUser() throws Exception {

        int levelsPlayed = 3;
        int levelsCompleted = 1;
        when(userService.getUserStats(USER_ID))
                .thenReturn(new UserStatsDto(USER_ID, levelsPlayed, levelsCompleted));

        mockMvc.perform(get("/stats/me")
                        .with(oauth2Login().attributes(attrs -> attrs.put("sub", USER_ID))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(USER_ID)) // Corretto: userId minuscolo
                .andExpect(jsonPath("$.levelsPlayed").value(levelsPlayed))
                .andExpect(jsonPath("$.levelsCompleted").value(levelsCompleted));
    }
}