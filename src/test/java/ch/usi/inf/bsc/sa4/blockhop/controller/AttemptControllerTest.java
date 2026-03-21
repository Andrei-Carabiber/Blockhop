package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.AttemptService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AttemptControllerTest {

    private AttemptService attemptService;
    private LevelService levelService;
    private AttemptController attemptController;

    private Attempt inProgressAttempt;
    private Attempt completedAttempt;
    private Level mockLevel;

    private final String userId = "user-123";
    private final String levelId = "level-456";
    private final String attemptId = "attempt-789";
    private final LocalDateTime startTime = LocalDateTime.of(2026, 3, 21, 14, 0);

    @BeforeEach
    void setUp() {
        // 1. Create standard Mockito mocks
        attemptService = mock(AttemptService.class);
        levelService = mock(LevelService.class);

        // 2. Inject them manually into the controller
        attemptController = new AttemptController(attemptService, levelService);

        mockLevel = mock(Level.class);
        when(mockLevel.getId()).thenReturn(levelId);

        inProgressAttempt = new Attempt(userId, levelId, startTime);
        completedAttempt = new Attempt(userId, levelId, true, startTime, Optional.of(startTime.plusMinutes(5)));
    }

    @Test
    @DisplayName("Start Attempt - Success (201 Created)")
    void testStartAttemptSuccess() {
        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.startAttempt(userId, mockLevel)).thenReturn(inProgressAttempt);

        ResponseEntity<AttemptDto> response = attemptController.startAttempt(levelId, userId);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(userId, response.getBody().userId());
        assertFalse(response.getBody().completed());
    }

    @Test
    @DisplayName("Start Attempt - Fails when Level Not Found (404 Not Found)")
    void testStartAttemptLevelNotFound() {
        when(levelService.getLevelById("invalid-id")).thenThrow(new IllegalArgumentException("Not found"));

        ResponseEntity<AttemptDto> response = attemptController.startAttempt("invalid-id", userId);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Complete Attempt - Success (200 OK)")
    void testCompleteAttemptSuccess() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, levelId, startTime.plusMinutes(5));

        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(attemptId), any(Level.class), any(LocalDateTime.class)))
                .thenReturn(completedAttempt);

        ResponseEntity<AttemptDto> response = attemptController.completeAttempt(attemptId, dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().completed());
    }

    @Test
    @DisplayName("Complete Attempt - Fails when Level Not Found (404 Not Found)")
    void testCompleteAttemptLevelNotFound() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, "wrong-level", startTime.plusMinutes(5));

        when(levelService.getLevelById("wrong-level")).thenThrow(new IllegalArgumentException("Not found"));

        ResponseEntity<AttemptDto> response = attemptController.completeAttempt(attemptId, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Complete Attempt - Fails with Invalid Data (400 Bad Request)")
    void testCompleteAttemptFailsValidation() {
        CompleteAttemptDto dto = new CompleteAttemptDto(userId, levelId, startTime.plusMinutes(5));

        when(levelService.getLevelById(levelId)).thenReturn(mockLevel);
        when(attemptService.completeAttempt(eq(attemptId), any(Level.class), any(LocalDateTime.class)))
                .thenThrow(new IllegalArgumentException("Attempt invalid"));

        ResponseEntity<AttemptDto> response = attemptController.completeAttempt(attemptId, dto);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("Get Attempts - Success with Data (200 OK)")
    void testGetAttemptsForUserAndLevel() {
        when(attemptService.getAttemptsForUserAndLevel(userId, levelId))
                .thenReturn(List.of(inProgressAttempt, completedAttempt));

        ResponseEntity<List<AttemptDto>> response = attemptController.getAttemptsForUserAndLevel(levelId, userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertFalse(response.getBody().get(0).completed());
        assertTrue(response.getBody().get(1).completed());
    }

    @Test
    @DisplayName("Get Attempts - Success with Empty List (200 OK)")
    void testGetAttemptsForUserAndLevelEmpty() {
        when(attemptService.getAttemptsForUserAndLevel(userId, levelId))
                .thenReturn(List.of());

        ResponseEntity<List<AttemptDto>> response = attemptController.getAttemptsForUserAndLevel(levelId, userId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }
}