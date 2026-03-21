package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@DisplayName("In the AttemptService class")
public class AttemptServiceTest {

    private static final String USER_ID    = "user-123";
    private static final String LEVEL_ID   = "level-abc";
    private static final String CREATOR_ID = "creator-456";

    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    private AttemptRepository attemptRepository;
    private LevelRepository levelRepository;
    private AttemptService attemptService;
    private Level publishedLevel;
    private Level unpublishedLevel;
    private Level unpublishedLevelByCreator;

    @BeforeEach
    public void setUp() {
        attemptRepository = Mockito.mock(AttemptRepository.class);
        levelRepository = Mockito.mock(LevelRepository.class);
        attemptService = new AttemptService(attemptRepository, levelRepository);

        publishedLevel = Mockito.mock(Level.class);
        when(publishedLevel.getId()).thenReturn(LEVEL_ID);
        when(publishedLevel.isPublished()).thenReturn(true);
        when(publishedLevel.getCreatorSwitchId()).thenReturn(CREATOR_ID);
        when(publishedLevel.getClearCondition()).thenReturn(new ClearCondition());
        when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(false);

        unpublishedLevel = Mockito.mock(Level.class);
        when(unpublishedLevel.getId()).thenReturn("level-unpublished");
        when(unpublishedLevel.isPublished()).thenReturn(false);
        when(unpublishedLevel.getCreatorSwitchId()).thenReturn(CREATOR_ID);

        unpublishedLevelByCreator = Mockito.mock(Level.class);
        when(unpublishedLevelByCreator.getId()).thenReturn(LEVEL_ID);
        when(unpublishedLevelByCreator.isPublished()).thenReturn(false);
        when(unpublishedLevelByCreator.getCreatorSwitchId()).thenReturn(USER_ID);
        when(unpublishedLevelByCreator.getClearCondition()).thenReturn(new ClearCondition());
    }


    /* startAttempt */

    @Test
    @DisplayName("startAttempt() creates and saves a new in-progress attempt on a published level")
    public void startAttemptOnPublishedLevel() {
        Attempt saved = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.save(any(Attempt.class))).thenReturn(saved);

        Attempt result = attemptService.startAttempt(USER_ID, publishedLevel);

        assertEquals(USER_ID, result.getUserId());
        assertFalse(result.isCompleted());
        assertTrue(result.getEndedAt().isEmpty());
    }

    @Test
    @DisplayName("startAttempt() allows the creator to attempt their own unpublished level")
    public void startAttemptCreatorOnUnpublishedLevel() {
        Attempt saved = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.save(any(Attempt.class))).thenReturn(saved);

        assertDoesNotThrow(() -> attemptService.startAttempt(USER_ID, unpublishedLevelByCreator));
    }

    @Test
    @DisplayName("startAttempt() throws when a non-creator attempts an unpublished level")
    public void startAttemptNonCreatorOnUnpublishedLevel() {
        assertThrows(IllegalArgumentException.class,
                () -> attemptService.startAttempt(USER_ID, unpublishedLevel));
    }


    /* completeAttempt */

    @Test
    @DisplayName("completeAttempt() marks an attempt as completed and saves it")
    public void completeAttemptValid() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));

        Attempt result = attemptService.completeAttempt("attempt-1", publishedLevel, END);

        assertTrue(result.isCompleted());
        assertEquals(Optional.of(END), result.getEndedAt());
    }

    @Test
    @DisplayName("completeAttempt() throws when the attempt is not found")
    public void completeAttemptNotFound() {
        when(attemptRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> attemptService.completeAttempt("missing", publishedLevel, END));
    }

    @Test
    @DisplayName("completeAttempt() throws when the attempt does not belong to the level")
    public void completeAttemptWrongLevel() {
        Attempt attempt = new Attempt(USER_ID, "other-level", START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));

        assertThrows(IllegalArgumentException.class,
                () -> attemptService.completeAttempt("attempt-1", publishedLevel, END));
    }


    /* getAttemptsForUserAndLevel */

    @Test
    @DisplayName("getAttemptsForUserAndLevel() returns all attempts for a user and level")
    public void getAttemptsForUserAndLevel() {
        Attempt a1 = new Attempt(USER_ID, LEVEL_ID, START);
        Attempt a2 = new Attempt(USER_ID, LEVEL_ID, START.plusHours(1));
        when(attemptRepository.findAllByUserIdAndLevelId(USER_ID, LEVEL_ID))
                .thenReturn(List.of(a1, a2));

        List<Attempt> result = attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID);

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("getAttemptsForUserAndLevel() returns empty list when no attempts exist")
    public void getAttemptsForUserAndLevelEmpty() {
        when(attemptRepository.findAllByUserIdAndLevelId(USER_ID, LEVEL_ID))
                .thenReturn(List.of());

        List<Attempt> result = attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID);

        assertTrue(result.isEmpty());
    }


    /* hasCreatorCompletedLevelFromScratch */

    @Test
    @DisplayName("hasCreatorCompletedLevelFromScratch() returns true when needsRecompletionBeforePublish is false")
    public void creatorCompletedFromScratch() {
        when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(false);

        assertTrue(attemptService.hasCreatorCompletedLevelFromScratch(publishedLevel));
    }

    @Test
    @DisplayName("hasCreatorCompletedLevelFromScratch() returns false when needsRecompletionBeforePublish is true")
    public void creatorHasNotCompletedFromScratch() {
        when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(true);

        assertFalse(attemptService.hasCreatorCompletedLevelFromScratch(publishedLevel));
    }


    /* isSuccessful */

    public static Stream<Arguments> isSuccessfulProvider() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
        LocalDateTime end   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);
        return Stream.of(
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.NONE, 0),
                        true,
                        "completed attempt with NONE condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.COLLECT_COINS, 10),
                        true,
                        "completed attempt with COLLECT_COINS condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.KILL_SNAILS, 3),
                        true,
                        "completed attempt with KILL_SNAILS condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.KILL_SLIMES, 3),
                        true,
                        "completed attempt with KILL_SLIMES condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.BREAK_BOXES, 2),
                        true,
                        "completed attempt with BREAK_BOXES condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.COLLECT_COINS, 10),
                        false,
                        "in-progress attempt with COLLECT_COINS condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.BREAK_BOXES, 2),
                        false,
                        "in-progress attempt with BREAK_BOXES condition"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.KILL_SNAILS, 3),
                        false,
                        "in-progress attempt with KILL_SNAILS condition"
                )
        );
    }

    @ParameterizedTest(name = "isSuccessful() should return {2} for {3}")
    @MethodSource("isSuccessfulProvider")
    public void testIsSuccessful(Attempt attempt, ClearCondition clearCondition,
                                 boolean expected, String description) {
        when(publishedLevel.getClearCondition()).thenReturn(clearCondition);
        assertEquals(expected, attemptService.isSuccessful(attempt, publishedLevel));
    }


    /* matchesClearCondition */

    public static Stream<Arguments> matchesClearConditionProvider() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
        LocalDateTime end   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);
        return Stream.of(
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.NONE, 0),
                        true,
                        "NONE condition always matches"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.COLLECT_COINS, 5),
                        true,
                        "COLLECT_COINS matches a completed attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.COLLECT_COINS, 5),
                        false,
                        "COLLECT_COINS does not match an in-progress attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.KILL_SNAILS, 3),
                        true,
                        "KILL_SNAILS matches a completed attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.KILL_SNAILS, 3),
                        false,
                        "KILL_SNAILS does not match an in-progress attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.KILL_SLIMES, 3),
                        true,
                        "KILL_SLIMES matches a completed attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.KILL_SLIMES, 3),
                        false,
                        "KILL_SLIMES does not match an in-progress attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)),
                        new ClearCondition(ClearConditionType.BREAK_BOXES, 2),
                        true,
                        "BREAK_BOXES matches a completed attempt"
                ),
                Arguments.of(
                        new Attempt(USER_ID, LEVEL_ID, start),
                        new ClearCondition(ClearConditionType.BREAK_BOXES, 2),
                        false,
                        "BREAK_BOXES does not match an in-progress attempt"
                )
        );
    }

    @ParameterizedTest(name = "matchesClearCondition() should return {2} for {3}")
    @MethodSource("matchesClearConditionProvider")
    public void testMatchesClearCondition(Attempt attempt, ClearCondition clearCondition,
                                          boolean expected, String description) {
        assertEquals(expected, attemptService.matchesClearCondition(attempt, clearCondition));
    }


    /* validateAttempt */

    @Test
    @DisplayName("validateAttempt() throws when a non-creator attempts an unpublished level")
    public void testValidateAttemptUnpublishedNonCreator() {
        assertThrows(IllegalArgumentException.class,
                () -> attemptService.validateAttempt(USER_ID, unpublishedLevel));
    }

    @Test
    @DisplayName("validateAttempt() does not throw for a published level")
    public void testValidateAttemptPublished() {
        assertDoesNotThrow(() -> attemptService.validateAttempt(USER_ID, publishedLevel));
    }

    @Test
    @DisplayName("validateAttempt() does not throw when the creator attempts their own unpublished level")
    public void testValidateAttemptCreatorUnpublished() {
        assertDoesNotThrow(() -> attemptService.validateAttempt(USER_ID, unpublishedLevelByCreator));
    }
}