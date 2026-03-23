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
    
    @Test
    @DisplayName("completeAttempt() marks level as recompleted when creator completes successfully")
    public void completeAttemptCreatorSuccessfulMarksLevelAsRecompleted() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        attempt.addKilledSlimes(3);
    
        ClearCondition clearCondition = new ClearCondition(ClearConditionType.KILL_SLIMES, 3);
    
        when(unpublishedLevelByCreator.getClearCondition()).thenReturn(clearCondition);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt result = attemptService.completeAttempt("attempt-1", unpublishedLevelByCreator, END);
    
        assertTrue(result.isCompleted());
        assertEquals(Optional.of(END), result.getEndedAt());
    
        Mockito.verify(unpublishedLevelByCreator).setNeedsRecompletionBeforePublish(false);
        Mockito.verify(levelRepository).save(unpublishedLevelByCreator);
    }
    
    @Test
    @DisplayName("completeAttempt() does not mark level as recompleted when creator does not satisfy clear condition")
    public void completeAttemptCreatorUnsuccessfulDoesNotMarkLevelAsRecompleted() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        attempt.addKilledSlimes(2);
    
        ClearCondition clearCondition = new ClearCondition(ClearConditionType.KILL_SLIMES, 3);
    
        when(unpublishedLevelByCreator.getClearCondition()).thenReturn(clearCondition);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt result = attemptService.completeAttempt("attempt-1", unpublishedLevelByCreator, END);
    
        assertTrue(result.isCompleted());
        assertEquals(Optional.of(END), result.getEndedAt());
    
        Mockito.verify(unpublishedLevelByCreator, Mockito.never()).setNeedsRecompletionBeforePublish(false);
        Mockito.verify(levelRepository, Mockito.never()).save(unpublishedLevelByCreator);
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
    
        Attempt completedCoinsOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedCoinsOk.addCollectedCoins(10);
    
        Attempt completedCoinsNotEnough = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedCoinsNotEnough.addCollectedCoins(2);
    
        Attempt completedSnailsOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedSnailsOk.addKilledSnails(3);
    
        Attempt completedSlimesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedSlimesOk.addKilledSlimes(4);
    
        Attempt completedBoxesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedBoxesOk.addBrokenBoxes(2);
    
        Attempt completedEnemiesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end));
        completedEnemiesOk.addKilledSnails(2);
        completedEnemiesOk.addKilledSlimes(3);
    
        Attempt inProgressCoinsOk = new Attempt(USER_ID, LEVEL_ID, start);
        inProgressCoinsOk.addCollectedCoins(10);
    
        return Stream.of(
                Arguments.of(completedCoinsOk, new ClearCondition(ClearConditionType.COLLECT_COINS, 10), true, "completed attempt with enough coins"),
                Arguments.of(completedCoinsNotEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), false, "completed attempt with insufficient coins"),
                Arguments.of(completedSnailsOk, new ClearCondition(ClearConditionType.KILL_SNAILS, 3), true, "completed attempt with enough snails"),
                Arguments.of(completedSlimesOk, new ClearCondition(ClearConditionType.KILL_SLIMES, 4), true, "completed attempt with enough slimes"),
                Arguments.of(completedBoxesOk, new ClearCondition(ClearConditionType.BREAK_BOXES, 2), true, "completed attempt with enough broken boxes"),
                Arguments.of(completedEnemiesOk, new ClearCondition(ClearConditionType.KILL_ENEMIES, 5), true, "completed attempt with enough total enemies"),
                Arguments.of(inProgressCoinsOk, new ClearCondition(ClearConditionType.COLLECT_COINS, 10), false, "in-progress attempt is never successful"),
                Arguments.of(new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end)), new ClearCondition(ClearConditionType.NONE, 0), true, "completed attempt with NONE condition")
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
    
        Attempt coinsEnough = new Attempt(USER_ID, LEVEL_ID, start);
        coinsEnough.addCollectedCoins(5);
    
        Attempt coinsNotEnough = new Attempt(USER_ID, LEVEL_ID, start);
        coinsNotEnough.addCollectedCoins(2);
    
        Attempt snailsEnough = new Attempt(USER_ID, LEVEL_ID, start);
        snailsEnough.addKilledSnails(3);
    
        Attempt slimesEnough = new Attempt(USER_ID, LEVEL_ID, start);
        slimesEnough.addKilledSlimes(4);
    
        Attempt boxesEnough = new Attempt(USER_ID, LEVEL_ID, start);
        boxesEnough.addBrokenBoxes(2);
    
        Attempt enemiesEnough = new Attempt(USER_ID, LEVEL_ID, start);
        enemiesEnough.addKilledSnails(2);
        enemiesEnough.addKilledSlimes(3);
    
        Attempt enemiesNotEnough = new Attempt(USER_ID, LEVEL_ID, start);
        enemiesNotEnough.addKilledSnails(1);
        enemiesNotEnough.addKilledSlimes(1);
    
        return Stream.of(
                Arguments.of(new Attempt(USER_ID, LEVEL_ID, start), new ClearCondition(ClearConditionType.NONE, 0), true, "NONE condition always matches"),
                Arguments.of(coinsEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), true, "enough coins"),
                Arguments.of(coinsNotEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), false, "not enough coins"),
                Arguments.of(snailsEnough, new ClearCondition(ClearConditionType.KILL_SNAILS, 3), true, "enough snails"),
                Arguments.of(new Attempt(USER_ID, LEVEL_ID, start), new ClearCondition(ClearConditionType.KILL_SNAILS, 1), false, "no snails killed"),
                Arguments.of(slimesEnough, new ClearCondition(ClearConditionType.KILL_SLIMES, 4), true, "enough slimes"),
                Arguments.of(new Attempt(USER_ID, LEVEL_ID, start), new ClearCondition(ClearConditionType.KILL_SLIMES, 1), false, "no slimes killed"),
                Arguments.of(boxesEnough, new ClearCondition(ClearConditionType.BREAK_BOXES, 2), true, "enough boxes broken"),
                Arguments.of(new Attempt(USER_ID, LEVEL_ID, start), new ClearCondition(ClearConditionType.BREAK_BOXES, 1), false, "no boxes broken"),
                Arguments.of(enemiesEnough, new ClearCondition(ClearConditionType.KILL_ENEMIES, 5), true, "enough total enemies"),
                Arguments.of(enemiesNotEnough, new ClearCondition(ClearConditionType.KILL_ENEMIES, 3), false, "not enough total enemies")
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

    /* update */
    
    @Test
    @DisplayName("updateAttemptProgress() updates coins and saves the attempt")
    public void updateAttemptProgressCoins() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt updated = attemptService.updateAttemptProgress("attempt-1", "COINS", 3);
    
        assertEquals(3, updated.getCoinsCollected());
    }
    
    @Test
    @DisplayName("updateAttemptProgress() updates snails and saves the attempt")
    public void updateAttemptProgressSnails() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt updated = attemptService.updateAttemptProgress("attempt-1", "SNAILS", 2);
    
        assertEquals(2, updated.getSnailsKilled());
    }
    
    @Test
    @DisplayName("updateAttemptProgress() updates slimes and saves the attempt")
    public void updateAttemptProgressSlimes() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt updated = attemptService.updateAttemptProgress("attempt-1", "SLIMES", 4);
    
        assertEquals(4, updated.getSlimesKilled());
    }
    
    @Test
    @DisplayName("updateAttemptProgress() updates boxes and saves the attempt")
    public void updateAttemptProgressBoxes() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
        when(attemptRepository.save(any(Attempt.class))).thenAnswer(i -> i.getArgument(0));
    
        Attempt updated = attemptService.updateAttemptProgress("attempt-1", "BOXES", 1);
    
        assertEquals(1, updated.getBoxesBroken());
    }
    
    @Test
    @DisplayName("updateAttemptProgress() throws when attempt is not found")
    public void updateAttemptProgressAttemptNotFound() {
        when(attemptRepository.findById("missing")).thenReturn(Optional.empty());
    
        assertThrows(NoSuchElementException.class,
                () -> attemptService.updateAttemptProgress("missing", "COINS", 1));
    }
    
    @Test
    @DisplayName("updateAttemptProgress() throws when attempt is already completed")
    public void updateAttemptProgressCompletedAttempt() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, true, START, Optional.of(END));
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
    
        assertThrows(IllegalStateException.class,
                () -> attemptService.updateAttemptProgress("attempt-1", "COINS", 1));
    }
    
    @Test
    @DisplayName("updateAttemptProgress() throws when progressType is invalid")
    public void updateAttemptProgressInvalidType() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
    
        assertThrows(IllegalArgumentException.class,
                () -> attemptService.updateAttemptProgress("attempt-1", "INVALID", 1));
    }
    
    @Test
    @DisplayName("updateAttemptProgress() throws when amount is negative")
    public void updateAttemptProgressNegativeAmount() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);
        when(attemptRepository.findById("attempt-1")).thenReturn(Optional.of(attempt));
    
        assertThrows(IllegalArgumentException.class,
                () -> attemptService.updateAttemptProgress("attempt-1", "COINS", -1));
    }    
}