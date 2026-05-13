package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;


import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

///
/// Unit tests for the AttemptController. Verifies HTTP endpoints for starting,
/// completing, and retrieving attempts.
///
@WebMvcTest(AttemptController.class)
@DisplayName("The attempt controller")
@Import({ SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class })
class AttemptControllerTest {


    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// The service used to manage game attempts.
    @MockitoBean
    private AttemptService attemptService;

    /// The service used to handle level logic.
    @MockitoBean
    private LevelService levelService;

    /// The service used for user-related operations.
    @MockitoBean
    private UserService userService;

    /// A mock attempt that is currently in progress.
    private Attempt inProgressAttempt;

    /// A mock attempt that has been successfully completed.
    private Attempt completedAttempt;

    /// A mocked level instance for testing.
    private Level mockLevel;

    /// The mock user ID.
    private static final String USER_ID = "user-123";

    /// The mock level ID.
    private static final String LEVEL_ID = "level-456";

    /// The mock attempt ID.
    private static final String ATTEMPT_ID = "attempt-789";

    /// URL template for the complete attempt endpoint.
    private static final String COMPLETE_URL = "/attempts/{id}/complete";

    /// URL template for starting an attempt.
    private static final String START_ATTEMPT_URL = "/levels/{id}/attempts";

    /// URL template for listing the current user's attempts on a level.
    private static final String USER_ATTEMPTS_URL = "/levels/{id}/attempts/me";

    /// JSON path for the completed field in the response body.
    private static final String COMPLETED_PATH = "$.completed";

    /// The content type used for JSON requests.
    private static final String APPLICATION_JSON = "application/json";

    /// The fixed start time used across tests.
    private static final LocalDateTime START_TIME = LocalDateTime.of(2026, 3, 21, 14, 0);

    /// The index of the checkpoint to start from.
    private static final Integer STARTED_FROM_CHECKPOINT = 0;

    ///
    /// Helper method to create a JSON body for completing an attempt.
    ///
    /// @param levelId the ID of the level
    /// @param endedAt the end time as a string
    /// @param reachedEndGate whether the end gate was reached
    /// @return a JSON string representation of the request body
    ///
    private String createCompletionBody(final String levelId, final String endedAt, final boolean reachedEndGate) {
        return "{"
                + "\"levelId\":\"" + levelId + "\","
                + "\"endedAt\":\"" + endedAt + "\","
                + "\"reachedEndGate\":" + reachedEndGate + ","
                + "\"coinsCollected\":0,"
                + "\"snailsKilled\":0,"
                + "\"slimesKilled\":0,"
                + "\"boxesBroken\":0"
                + "}";
    }

    @BeforeEach
    void setUp() {
        mockLevel = new Level("Test Level", USER_ID, "description",
                new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);

        inProgressAttempt = new Attempt(USER_ID, LEVEL_ID, START_TIME, STARTED_FROM_CHECKPOINT);
        completedAttempt = new Attempt(
                USER_ID,
                LEVEL_ID,
                true,
                START_TIME,
                Optional.of(START_TIME.plusMinutes(5)),
                STARTED_FROM_CHECKPOINT
        );
    }

    @Test
    @DisplayName("Start Attempt - POST /levels/{id}/attempts - Success (201 Created)")
    void testStartAttemptSuccess() throws Exception {
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(eq(USER_ID), eq(mockLevel), any())).thenReturn(inProgressAttempt);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(START_ATTEMPT_URL, LEVEL_ID)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.userId").isEqualTo(USER_ID)
                .jsonPath("$.levelId").isEqualTo(LEVEL_ID)
                .jsonPath(COMPLETED_PATH).isEqualTo(Boolean.FALSE);
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Found (404 Not Found)")
    void testStartAttemptLevelNotFound() throws Exception {
        when(levelService.getLevelById("invalid-id")).thenThrow(new NoSuchElementException("Level not found"));

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(START_ATTEMPT_URL, "invalid-id")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Published (400 Bad Request)")
    void testStartAttemptLevelNotPublished() throws Exception {
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(USER_ID, mockLevel, null))
                .thenThrow(new IllegalArgumentException("Not published"));

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(START_ATTEMPT_URL, LEVEL_ID)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - With Checkpoint Body - Success (201 Created)")
    void testStartAttemptWithCheckpointBody() throws Exception {
        final Attempt cpAttempt = new Attempt(USER_ID, LEVEL_ID, START_TIME, 1);
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(eq(USER_ID), eq(mockLevel), eq(1))).thenReturn(cpAttempt);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(START_ATTEMPT_URL, LEVEL_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"startedFromCheckpoint\":1}")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.userId").isEqualTo(USER_ID)
                .jsonPath("$.levelId").isEqualTo(LEVEL_ID)
                .jsonPath(COMPLETED_PATH).isEqualTo(Boolean.FALSE);

        verify(attemptService).startAttempt(USER_ID, mockLevel, 1);
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - With Null Checkpoint Body - Success (201 Created)")
    void testStartAttemptWithNullCheckpointBody() throws Exception {
        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.startAttempt(eq(USER_ID), eq(mockLevel), isNull())).thenReturn(inProgressAttempt);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(START_ATTEMPT_URL, LEVEL_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"startedFromCheckpoint\":null}")
                .exchange()
                .expectStatus().isCreated();

        verify(attemptService).startAttempt(USER_ID, mockLevel, null);
    }

    @Test
    @DisplayName("Complete Attempt - POST /attempts/{id}/complete - Success (200 OK)")
    void testCompleteAttemptSuccess() throws Exception {

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(ATTEMPT_ID), any(Level.class), any(CompleteAttemptDto.class)))
                .thenReturn(completedAttempt);

        final String body = createCompletionBody(LEVEL_ID, START_TIME.plusMinutes(5).toString(), true);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(COMPLETE_URL, ATTEMPT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(COMPLETED_PATH).isEqualTo(Boolean.TRUE);
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails when Level Not Found (404 Not Found)")
    void testCompleteAttemptLevelNotFound() throws Exception {
        when(levelService.getLevelById("wrong-level")).thenThrow(new NoSuchElementException("Level not found"));

        final String body = createCompletionBody("wrong-level", START_TIME.plusMinutes(5).toString(), false);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(COMPLETE_URL, ATTEMPT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails with Invalid Attempt Data (400 Bad Request)")
    void testCompleteAttemptFailsValidation() throws Exception {

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(anyString(), any(Level.class), any(CompleteAttemptDto.class)))
                .thenThrow(new IllegalArgumentException("Attempt does not belong to this level"));

        final String body = createCompletionBody(LEVEL_ID, START_TIME.plusMinutes(5).toString(), false);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(COMPLETE_URL, ATTEMPT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Get User Attempts - GET /levels/{id}/attempts/me - Success with Data (200 OK)")
    void testGetAttemptsForUserAndLevel() throws Exception {
        when(attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID))
                .thenReturn(List.of(inProgressAttempt, completedAttempt));

        authenticatedClients.authenticatedClient(USER_ID)
                .get().uri(USER_ATTEMPTS_URL, LEVEL_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2);
    }

    @Test
    @DisplayName("Get User Stats - GET /stats/me - Success with Data (200 OK)")
    void testGetStatsForUser() throws Exception {
        final int levelsPlayed = 3;
        final int levelsCompleted = 1;
        when(userService.getUserStats(USER_ID))
                .thenReturn(new UserStatsDto(USER_ID, levelsPlayed, levelsCompleted));

        authenticatedClients.authenticatedClient(USER_ID)
                .get().uri("/stats/me")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.userId").isEqualTo(USER_ID)
                .jsonPath("$.levelsPlayed").isEqualTo(levelsPlayed)
                .jsonPath("$.levelsCompleted").isEqualTo(levelsCompleted);
    }
    @Test
    @DisplayName("POST /attempts/{id}/complete - reachedEndGate=true, isSuccessful=false -> completed=false")
    void testCompleteAttemptReachedGateButNotSuccessful() throws Exception {
        final Attempt failedAttempt = new Attempt(USER_ID, LEVEL_ID, START_TIME, STARTED_FROM_CHECKPOINT);

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(ATTEMPT_ID), any(Level.class), any(CompleteAttemptDto.class)))
                .thenReturn(failedAttempt);
        when(attemptService.isSuccessful(failedAttempt)).thenReturn(Boolean.FALSE);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(COMPLETE_URL, ATTEMPT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(createCompletionBody(LEVEL_ID, START_TIME.plusMinutes(5).toString(), true))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(COMPLETED_PATH).isEqualTo(Boolean.FALSE);

        verify(attemptService).isSuccessful(failedAttempt);
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - reachedEndGate=false -> completed=false")
    void testCompleteAttemptNotReachedGate() throws Exception {
        final Attempt failedAttempt = new Attempt(USER_ID, LEVEL_ID, START_TIME, STARTED_FROM_CHECKPOINT);

        when(levelService.getLevelById(LEVEL_ID)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(ATTEMPT_ID), any(Level.class), any(CompleteAttemptDto.class)))
                .thenReturn(failedAttempt);

        authenticatedClients.authenticatedClient(USER_ID)
                .post().uri(COMPLETE_URL, ATTEMPT_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(createCompletionBody(LEVEL_ID, START_TIME.plusMinutes(5).toString(), false))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath(COMPLETED_PATH).isEqualTo(Boolean.FALSE);

        verify(attemptService, never()).isSuccessful(any());
    }

}
