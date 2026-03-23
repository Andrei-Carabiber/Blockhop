package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AttemptProgressUpdateDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/// Unit tests for the AttemptController.
/// Verifies HTTP endpoints for starting, completing, and retrieving attempts.
@WebMvcTest(AttemptController.class)
@DisplayName("The attempt controller")
@AutoConfigureRestTestClient
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
class AttemptControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private AttemptService attemptService;

    @MockitoBean
    private LevelService levelService;

    private Attempt inProgressAttempt;
    private Attempt completedAttempt;
    private Level mockLevel;

    private final String userId = "user-123";
    private final String levelId = "level-456";
    private final String attemptId = "attempt-789";
    private final LocalDateTime startTime = LocalDateTime.of(2026, 3, 21, 14, 0);

    /// Initializes mock objects and mock behavior before each test runs.
    @BeforeEach
    void setUp() {
        mockLevel = mock(Level.class);
        when(mockLevel.getId()).thenReturn(levelId);

        inProgressAttempt = new Attempt(userId, levelId, startTime);
        completedAttempt = new Attempt(userId, levelId, true, startTime, Optional.of(startTime.plusMinutes(5)));
    }

    @Test
    @DisplayName("Start Attempt - POST /levels/{id}/attempts - Success (201 Created)")
    @WithMockUser("user-123")
    void testStartAttemptSuccess() {
        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.startAttempt(userId, mockLevel)).thenReturn(inProgressAttempt);

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/levels/{id}/attempts")
                        .queryParam("userId", userId)
                        .build(levelId))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AttemptDto.class)
                .value(dto -> {
                    assertEquals(userId, dto.userId());
                    assertEquals(levelId, dto.levelId());
                    assertFalse(dto.completed());
                    assertEquals(0, dto.coinsCollected());
                    assertEquals(0, dto.snailsKilled());
                    assertEquals(0, dto.slimesKilled());
                    assertEquals(0, dto.boxesBroken());
                });
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Found (404 Not Found)")
    @WithMockUser("user-123")
    void testStartAttemptLevelNotFound() {
        when(levelService.getLevelById("invalid-id")).thenThrow(new NoSuchElementException("Level not found"));

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/levels/{id}/attempts")
                        .queryParam("userId", userId)
                        .build("invalid-id"))
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /levels/{id}/attempts - Fails when Level Not Published (400 Bad Request)")
    @WithMockUser("user-123")
    void testStartAttemptLevelNotPublished() {
        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.startAttempt(userId, mockLevel)).thenThrow(new IllegalArgumentException("Not published"));

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/levels/{id}/attempts")
                        .queryParam("userId", userId)
                        .build(levelId))
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Complete Attempt - POST /attempts/{id}/complete - Success (200 OK)")
    @WithMockUser("user-123")
    void testCompleteAttemptSuccess() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, levelId, startTime.plusMinutes(5));

        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(attemptId), any(Level.class), any(LocalDateTime.class)))
                .thenReturn(completedAttempt);

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/complete").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(AttemptDto.class)
                .value(response -> {
                        assertTrue(response.completed());
                        assertEquals(0, response.coinsCollected());
                        assertEquals(0, response.snailsKilled());
                        assertEquals(0, response.slimesKilled());
                        assertEquals(0, response.boxesBroken());
                });
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails when Level Not Found (404 Not Found)")
    @WithMockUser("user-123")
    void testCompleteAttemptLevelNotFound() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, "wrong-level", startTime.plusMinutes(5));

        when(levelService.getLevelById("wrong-level")).thenThrow(new NoSuchElementException("Level not found"));

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/complete").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("POST /attempts/{id}/complete - Fails with Invalid Attempt Data (400 Bad Request)")
    @WithMockUser("user-123")
    void testCompleteAttemptFailsValidation() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, levelId, startTime.plusMinutes(5));

        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(anyString(), any(Level.class), any(LocalDateTime.class)))
                .thenThrow(new IllegalArgumentException("Attempt does not belong to this level"));

        restTestClient.post()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/complete").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Get User Attempts - GET /levels/{id}/attempts/me - Success with Data (200 OK)")
    @WithMockUser("user-123")
    void testGetAttemptsForUserAndLevel() {
        when(attemptService.getAttemptsForUserAndLevel(userId, levelId))
                .thenReturn(List.of(inProgressAttempt, completedAttempt));

        restTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/levels/{id}/attempts/me")
                        .queryParam("userId", userId)
                        .build(levelId))
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<List<AttemptDto>>() {})
                .value(list -> {
                    assertEquals(2, list.size());
                    assertFalse(list.get(0).completed());
                    assertTrue(list.get(1).completed());
                });
    }
    
    @Test
    @DisplayName("PATCH /attempts/{id}/progress - Success (200 OK)")
    @WithMockUser("user-123")
    void testUpdateAttemptProgressSuccess() {
        AttemptProgressUpdateDto dto = new AttemptProgressUpdateDto("COINS", 3);
    
        Attempt updatedAttempt = new Attempt(userId, levelId, startTime);
        updatedAttempt.addCollectedCoins(3);
    
        when(attemptService.updateAttemptProgress(attemptId, "COINS", 3)).thenReturn(updatedAttempt);
    
        restTestClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/progress").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(AttemptDto.class)
                .value(response -> {
                    assertEquals(3, response.coinsCollected());
                    assertEquals(0, response.snailsKilled());
                    assertEquals(0, response.slimesKilled());
                    assertEquals(0, response.boxesBroken());
                });
    }
    
    @Test
    @DisplayName("PATCH /attempts/{id}/progress - Fails when Attempt Not Found (404 Not Found)")
    @WithMockUser("user-123")
    void testUpdateAttemptProgressNotFound() {
        AttemptProgressUpdateDto dto = new AttemptProgressUpdateDto("COINS", 3);
    
        when(attemptService.updateAttemptProgress("missing", "COINS", 3))
                .thenThrow(new NoSuchElementException("Attempt not found"));
    
        restTestClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/progress").build("missing"))
                .body(dto)
                .exchange()
                .expectStatus().isNotFound();
    }
    
    @Test
    @DisplayName("PATCH /attempts/{id}/progress - Fails with Invalid Progress Type (400 Bad Request)")
    @WithMockUser("user-123")
    void testUpdateAttemptProgressInvalidType() {
        AttemptProgressUpdateDto dto = new AttemptProgressUpdateDto("INVALID", 3);
    
        when(attemptService.updateAttemptProgress(attemptId, "INVALID", 3))
                .thenThrow(new IllegalArgumentException("Invalid progress type"));
    
        restTestClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/progress").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isBadRequest();
    }
    
    @Test
    @DisplayName("PATCH /attempts/{id}/progress - Fails when Attempt is Completed (409 Conflict)")
    @WithMockUser("user-123")
    void testUpdateAttemptProgressCompletedAttempt() {
        AttemptProgressUpdateDto dto = new AttemptProgressUpdateDto("COINS", 3);
    
        when(attemptService.updateAttemptProgress(attemptId, "COINS", 3))
                .thenThrow(new IllegalStateException("Cannot update progress of a completed attempt"));
    
        restTestClient.patch()
                .uri(uriBuilder -> uriBuilder.path("/attempts/{id}/progress").build(attemptId))
                .body(dto)
                .exchange()
                .expectStatus().isEqualTo(409);
    }
}