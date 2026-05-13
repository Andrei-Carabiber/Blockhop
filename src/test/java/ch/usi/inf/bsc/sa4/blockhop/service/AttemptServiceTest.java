package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentMatchers;
import org.jspecify.annotations.Nullable;

///
/// Tests for the AttemptService class.
///
@DisplayName("In the AttemptService class")
class AttemptServiceTest {

    /// Sample User ID.
    private static final String USER_ID = "user-123";

    /// Sample Level ID.
    private static final String LEVEL_ID = "level-abc";

    /// Sample Creator ID.
    private static final String CREATOR_ID = "creator-456";

    /// Sample start time.
    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

    /// Sample end time.
    private static final LocalDateTime END = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    /// Sample startedFromCheckpoint value (spawn).
    private static final @Nullable Integer STARTED_FROM_CHECKPOINT = null;

    /// Sample attempt ID.
    private static final String ATTEMPT_1 = "attempt-1";


    /// The attempt repository mock.
    private AttemptRepository attemptRepository;

    /// The level repository mock.
    private LevelRepository levelRepository;

    /// The attempt service under test.
    private AttemptService attemptService;



    /// A mock level that is published.
    private Level publishedLevel;

    /// A mock level that is not published.
    private Level unpublishedLevel;

    /// A mock level that is not published and owned by the test user.
    private Level unpublishedLevelByCreator;

    @BeforeEach
    void setUp() {
        attemptRepository = Mockito.mock(AttemptRepository.class);
        levelRepository = Mockito.mock(LevelRepository.class);
        attemptService = new AttemptService(attemptRepository, levelRepository);

        publishedLevel = Mockito.mock(Level.class);
        Mockito.when(publishedLevel.getId()).thenReturn(LEVEL_ID);
        Mockito.when(publishedLevel.isPublished()).thenReturn(Boolean.TRUE);
        Mockito.when(publishedLevel.getCreatorSwitchId()).thenReturn(CREATOR_ID);
        Mockito.when(publishedLevel.getClearCondition()).thenReturn(new ClearCondition());
        Mockito.when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(Boolean.FALSE);

        unpublishedLevel = Mockito.mock(Level.class);
        Mockito.when(unpublishedLevel.getId()).thenReturn("level-unpublished");
        Mockito.when(unpublishedLevel.isPublished()).thenReturn(Boolean.FALSE);
        Mockito.when(unpublishedLevel.getCreatorSwitchId()).thenReturn(CREATOR_ID);

        unpublishedLevelByCreator = Mockito.mock(Level.class);
        Mockito.when(unpublishedLevelByCreator.getId()).thenReturn(LEVEL_ID);
        Mockito.when(unpublishedLevelByCreator.isPublished()).thenReturn(Boolean.FALSE);
        Mockito.when(unpublishedLevelByCreator.getCreatorSwitchId()).thenReturn(USER_ID);
        Mockito.when(unpublishedLevelByCreator.getClearCondition()).thenReturn(new ClearCondition());

    }

    ///
    /// Test class for startAttempt().
    ///
    @Nested
    @DisplayName("startAttempt()")
    class StartAttempt {

        @Test
        @DisplayName("creates and saves a new in-progress attempt on a published level")
        void testStartAttemptOnPublishedLevel() {
            final Attempt saved = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenReturn(saved);

            final Attempt result = attemptService.startAttempt(USER_ID, publishedLevel);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(USER_ID, result.getUserId()),
                    () -> Assertions.assertFalse(result.isCompleted()),
                    () -> Assertions.assertTrue(result.getEndedAt().isEmpty())
            );
        }

        @Test
        @DisplayName("allows the creator to attempt their own unpublished level")
        void testStartAttemptCreatorOnUnpublishedLevel() {
            final Attempt saved = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenReturn(saved);

            Assertions.assertDoesNotThrow(() -> attemptService.startAttempt(USER_ID, unpublishedLevelByCreator));
        }

        @Test
        @DisplayName("throws when a non-creator attempts an unpublished level")
        void testStartAttemptNonCreatorOnUnpublishedLevel() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.startAttempt(USER_ID, unpublishedLevel));
        }

        @Test
        @DisplayName("creates an attempt with a valid checkpoint index")
        void testStartAttemptWithValidCheckpoint() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition(1, 1),
                    new ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition(2, 2)));
            final Attempt saved = new Attempt(USER_ID, LEVEL_ID, START, 1);
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenReturn(saved);

            final Attempt result = attemptService.startAttempt(USER_ID, publishedLevel, 1);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(USER_ID, result.getUserId()),
                    () -> Assertions.assertEquals(Integer.valueOf(1), result.getStartedFromCheckpoint()),
                    () -> Assertions.assertFalse(result.isCompleted())
            );
        }

        @Test
        @DisplayName("creates an attempt from spawn when checkpoint is null")
        void testStartAttemptWithNullCheckpoint() {
            final Attempt saved = new Attempt(USER_ID, LEVEL_ID, START, null);
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenReturn(saved);

            final Attempt result = attemptService.startAttempt(USER_ID, publishedLevel, null);

            Assertions.assertNull(result.getStartedFromCheckpoint());
        }

        @Test
        @DisplayName("throws when checkpoint index is negative")
        void testStartAttemptWithNegativeCheckpoint() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition(1, 1)));

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.startAttempt(USER_ID, publishedLevel, -1));
        }

        @Test
        @DisplayName("throws when checkpoint index is out of range")
        void testStartAttemptWithOutOfRangeCheckpoint() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition(1, 1)));

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.startAttempt(USER_ID, publishedLevel, 5));
        }

        @Test
        @DisplayName("throws when checkpoint index is provided but level has no checkpoints")
        void testStartAttemptCheckpointWithEmptyList() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of());

            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.startAttempt(USER_ID, publishedLevel, 0));
        }
    }

    ///
    /// Tests for completeAttempt().
    ///
    @Nested
    @DisplayName("completeAttempt()")
    class CompleteAttempt {

        @Test
        @DisplayName("marks an attempt as completed and saves it")
        void testCompleteAttemptValid() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.findById(ATTEMPT_1)).thenReturn(Optional.of(attempt));
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenAnswer(i -> i.getArgument(0));

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto(ATTEMPT_1, END, true, 0, 0, 0, 0);
            final Attempt result = attemptService.completeAttempt(ATTEMPT_1, publishedLevel, completeAttemptDto);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.isCompleted()),
                    () -> Assertions.assertEquals(Optional.of(END), result.getEndedAt())
            );
        }

        @Test
        @DisplayName("throws when the attempt is not found")
        void testCompleteAttemptNotFound() {
            Mockito.when(attemptRepository.findById("missing")).thenReturn(Optional.empty());

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto("missing", END, true, 0, 0, 0, 0);
            Assertions.assertThrows(NoSuchElementException.class,
                    () -> attemptService.completeAttempt("missing", publishedLevel, completeAttemptDto));
        }

        /// Verifies that completeAttempt() does NOT mark the attempt as completed
        /// when the user has not reached the end gate (e.g. they died).
        @Test
        @DisplayName("does not mark attempt as completed when gate has not been reached")
        void testCompleteAttemptNotReachedEndGate() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.findById(ATTEMPT_1)).thenReturn(Optional.of(attempt));
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenAnswer(i -> i.getArgument(0));

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto(ATTEMPT_1, END, false, 0, 0, 0, 0);
            final Attempt result = attemptService.completeAttempt(ATTEMPT_1, publishedLevel, completeAttemptDto);
            Assertions.assertFalse(result.isCompleted());
        }

        @Test
        @DisplayName("throws when the attempt does not belong to the level")
        void testCompleteAttemptWrongLevel() {
            final Attempt attempt = new Attempt(USER_ID, "other-level", START, STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.findById(ATTEMPT_1)).thenReturn(Optional.of(attempt));

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto(ATTEMPT_1, END, true, 0, 0, 0, 0);
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.completeAttempt(ATTEMPT_1, publishedLevel, completeAttemptDto));
        }

        @Test
        @DisplayName("marks level as recompleted when creator completes successfully")
        void testCompleteAttemptCreatorSuccessfulMarksLevelAsRecompleted() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final ClearCondition clearCondition = new ClearCondition(ClearConditionType.KILL_SLIMES, 3);

            Mockito.when(unpublishedLevelByCreator.getClearCondition()).thenReturn(clearCondition);
            Mockito.when(attemptRepository.findById(ATTEMPT_1)).thenReturn(Optional.of(attempt));
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenAnswer(i -> i.getArgument(0));

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto(ATTEMPT_1, END, true, 0, 0, 3, 0);
            final Attempt result = attemptService.completeAttempt(ATTEMPT_1, unpublishedLevelByCreator, completeAttemptDto);

            Assertions.assertAll(
                    () -> Mockito.verify(unpublishedLevelByCreator).setNeedsRecompletionBeforePublish(false),
                    () -> Mockito.verify(levelRepository).save(unpublishedLevelByCreator),
                    () -> Assertions.assertTrue(result.isCompleted()),
                    () -> Assertions.assertEquals(Optional.of(END), result.getEndedAt())
            );
        }

        @Test
        @DisplayName("does not mark level as recompleted when creator does not satisfy clear condition")
        void testCompleteAttemptCreatorUnsuccessfulDoesNotMarkLevelAsRecompleted() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final ClearCondition clearCondition = new ClearCondition(ClearConditionType.KILL_SLIMES, 3);

            Mockito.when(unpublishedLevelByCreator.getClearCondition()).thenReturn(clearCondition);
            Mockito.when(attemptRepository.findById(ATTEMPT_1)).thenReturn(Optional.of(attempt));
            Mockito.when(attemptRepository.save(ArgumentMatchers.any(Attempt.class))).thenAnswer(i -> i.getArgument(0));

            final CompleteAttemptDto completeAttemptDto = new CompleteAttemptDto(ATTEMPT_1, END, true, 0, 0, 2, 0);
            final Attempt result = attemptService.completeAttempt(ATTEMPT_1, unpublishedLevelByCreator, completeAttemptDto);

            Assertions.assertAll(
                    () -> Mockito.verify(unpublishedLevelByCreator, Mockito.never()).setNeedsRecompletionBeforePublish(false),
                    () -> Mockito.verify(levelRepository, Mockito.never()).save(unpublishedLevelByCreator),
                    () -> Assertions.assertTrue(result.isCompleted())
            );
        }
    }

    ///
    /// Test class for getAttemptsForUserAndLevel(String, String).
    ///
    @Nested
    @DisplayName("getAttemptsForUserAndLevel()")
    class GetAttemptsForUserAndLevel {

        @Test
        @DisplayName("returns all attempts for a user and level")
        void testGetAttemptsForUserAndLevel() {
            final Attempt a1 = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt a2 = new Attempt(USER_ID, LEVEL_ID, START.plusHours(1), STARTED_FROM_CHECKPOINT);
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(USER_ID, LEVEL_ID))
                    .thenReturn(List.of(a1, a2));

            final List<Attempt> result = attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID);

            Assertions.assertEquals(2, result.size());
        }

        @Test
        @DisplayName("returns empty list when no attempts exist")
        void testGetAttemptsForUserAndLevelEmpty() {
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(USER_ID, LEVEL_ID))
                    .thenReturn(List.of());

            final List<Attempt> result = attemptService.getAttemptsForUserAndLevel(USER_ID, LEVEL_ID);

            Assertions.assertTrue(result.isEmpty());
        }
    }

    ///
    /// Test class for hasCreatorCompletedLevelFromScratch(Level).
    ///
    @Nested
    @DisplayName("hasCreatorCompletedLevelFromScratch()")
    class HasCreatorCompletedLevelFromScratch {

        @Test
        @DisplayName("returns true when needsRecompletionBeforePublish is false")
        void testCreatorCompletedFromScratch() {
            Mockito.when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(Boolean.FALSE);

            Assertions.assertTrue(attemptService.hasCreatorCompletedLevelFromScratch(publishedLevel));
        }

        @Test
        @DisplayName("returns false when needsRecompletionBeforePublish is true")
        void testCreatorHasNotCompletedFromScratch() {
            Mockito.when(publishedLevel.needsRecompletionBeforePublish()).thenReturn(Boolean.TRUE);

            Assertions.assertFalse(attemptService.hasCreatorCompletedLevelFromScratch(publishedLevel));
        }
    }

    ///
    /// Test class for isSuccessful(Attempt, Level).
    ///
    @Nested
    @DisplayName("isSuccessful(Attempt)")
    class IsSuccessfulByAttempt {

        @Test
        @DisplayName("returns true when attempt is completed and level found with NONE condition")
        void testIsSuccessfulByAttemptAlone() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);
            Mockito.when(levelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(publishedLevel));
            Mockito.when(publishedLevel.getClearCondition()).thenReturn(new ClearCondition(ClearConditionType.NONE, 0));

            Assertions.assertTrue(attemptService.isSuccessful(attempt));
        }

        @Test
        @DisplayName("returns false when attempt is in progress")
        void testIsSuccessfulByAttemptAloneInProgress() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            Mockito.when(levelRepository.findById(LEVEL_ID)).thenReturn(Optional.of(publishedLevel));
            Mockito.when(publishedLevel.getClearCondition()).thenReturn(new ClearCondition(ClearConditionType.NONE, 0));

            Assertions.assertFalse(attemptService.isSuccessful(attempt));
        }

        @Test
        @DisplayName("throws when the level is not found")
        void testIsSuccessfulByAttemptAloneLevelNotFound() {
            final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);
            Mockito.when(levelRepository.findById(LEVEL_ID)).thenReturn(Optional.empty());

            Assertions.assertThrows(NoSuchElementException.class, () -> attemptService.isSuccessful(attempt));
        }
    }

    ///
    /// Test class for isSuccessful(Attempt, Level).
    ///
    @Nested
    @DisplayName("isSuccessful(Attempt, Level)")
    class IsSuccessfulByAttemptAndLevel {

        /// Provider for the isSuccessful(Attempt, Level) test.
        private static Stream<Arguments> clearConditionsProvider() {
            final LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
            final LocalDateTime end = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

            final Attempt completedCoinsOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedCoinsOk.addCollectedCoins(10);

            final Attempt completedCoinsNotEnough = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedCoinsNotEnough.addCollectedCoins(2);

            final Attempt completedSnailsOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedSnailsOk.addKilledSnails(3);

            final Attempt completedSlimesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedSlimesOk.addKilledSlimes(4);

            final Attempt completedBoxesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedBoxesOk.addBrokenBoxes(2);

            final Attempt completedEnemiesOk = new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT);
            completedEnemiesOk.addKilledSnails(2);
            completedEnemiesOk.addKilledSlimes(3);

            final Attempt inProgressCoinsOk = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            inProgressCoinsOk.addCollectedCoins(10);

            return Stream.of(
                    Arguments.of(completedCoinsOk, new ClearCondition(ClearConditionType.COLLECT_COINS, 10), Boolean.TRUE, "completed attempt with enough coins"),
                    Arguments.of(completedCoinsNotEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), Boolean.FALSE, "completed attempt with insufficient coins"),
                    Arguments.of(completedSnailsOk, new ClearCondition(ClearConditionType.KILL_SNAILS, 3), Boolean.TRUE, "completed attempt with enough snails"),
                    Arguments.of(completedSlimesOk, new ClearCondition(ClearConditionType.KILL_SLIMES, 4), Boolean.TRUE, "completed attempt with enough slimes"),
                    Arguments.of(completedBoxesOk, new ClearCondition(ClearConditionType.BREAK_BOXES, 2), Boolean.TRUE, "completed attempt with enough broken boxes"),
                    Arguments.of(completedEnemiesOk, new ClearCondition(ClearConditionType.KILL_ENEMIES, 5), Boolean.TRUE, "completed attempt with enough total enemies"),
                    Arguments.of(inProgressCoinsOk, new ClearCondition(ClearConditionType.COLLECT_COINS, 10), Boolean.FALSE, "in-progress attempt is never successful"),
                    Arguments.of(new Attempt(USER_ID, LEVEL_ID, true, start, Optional.of(end), STARTED_FROM_CHECKPOINT), new ClearCondition(ClearConditionType.NONE, 0), Boolean.TRUE, "completed attempt with NONE condition")
            );
        }

        @ParameterizedTest(name = "should return {2} for {3}")
        @MethodSource("clearConditionsProvider")
        void testIsSuccessful(final Attempt attempt, final ClearCondition clearCondition,
                              final boolean expected, final String description) {
            Mockito.when(publishedLevel.getClearCondition()).thenReturn(clearCondition);
            Assertions.assertEquals(expected, attemptService.isSuccessful(attempt, publishedLevel));
        }
    }

    ///
    /// Test class for matchesClearCondition(Attempt, ClearCondition).
    ///
    @Nested
    @DisplayName("matchesClearCondition(Attempt, ClearCondition)")
    class MatchesClearConditionTests {

        /// Provider for the matchesClearCondition test.
        private static Stream<Arguments> matchesClearConditionProvider() {
            final LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

            final Attempt coinsEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            coinsEnough.addCollectedCoins(5);

            final Attempt coinsNotEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            coinsNotEnough.addCollectedCoins(2);

            final Attempt snailsEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            snailsEnough.addKilledSnails(3);

            final Attempt slimesEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            slimesEnough.addKilledSlimes(4);

            final Attempt boxesEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            boxesEnough.addBrokenBoxes(2);

            final Attempt enemiesEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            enemiesEnough.addKilledSnails(2);
            enemiesEnough.addKilledSlimes(3);

            final Attempt enemiesNotEnough = new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT);
            enemiesNotEnough.addKilledSnails(1);
            enemiesNotEnough.addKilledSlimes(1);

            return Stream.of(
                    Arguments.of(new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT), new ClearCondition(ClearConditionType.NONE, 0), Boolean.TRUE, "NONE condition always matches"),
                    Arguments.of(coinsEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), Boolean.TRUE, "enough coins"),
                    Arguments.of(coinsNotEnough, new ClearCondition(ClearConditionType.COLLECT_COINS, 5), Boolean.FALSE, "not enough coins"),
                    Arguments.of(snailsEnough, new ClearCondition(ClearConditionType.KILL_SNAILS, 3), Boolean.TRUE, "enough snails"),
                    Arguments.of(new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT), new ClearCondition(ClearConditionType.KILL_SNAILS, 1), Boolean.FALSE, "no snails killed"),
                    Arguments.of(slimesEnough, new ClearCondition(ClearConditionType.KILL_SLIMES, 4), Boolean.TRUE, "enough slimes"),
                    Arguments.of(new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT), new ClearCondition(ClearConditionType.KILL_SLIMES, 1), Boolean.FALSE, "no slimes killed"),
                    Arguments.of(boxesEnough, new ClearCondition(ClearConditionType.BREAK_BOXES, 2), Boolean.TRUE, "enough boxes broken"),
                    Arguments.of(new Attempt(USER_ID, LEVEL_ID, start, STARTED_FROM_CHECKPOINT), new ClearCondition(ClearConditionType.BREAK_BOXES, 1), Boolean.FALSE, "no boxes broken"),
                    Arguments.of(enemiesEnough, new ClearCondition(ClearConditionType.KILL_ENEMIES, 5), Boolean.TRUE, "enough total enemies"),
                    Arguments.of(enemiesNotEnough, new ClearCondition(ClearConditionType.KILL_ENEMIES, 3), Boolean.FALSE, "not enough total enemies")
            );
        }

        @ParameterizedTest(name = "should return {2} for {3}")
        @MethodSource("matchesClearConditionProvider")
        void testMatchesClearCondition(final Attempt attempt, final ClearCondition clearCondition,
                                       final boolean expected, final String description) {
            Assertions.assertEquals(expected, attemptService.matchesClearCondition(attempt, clearCondition));
        }
    }

    ///
    /// Test class for validateAttempt.
    ///
    @Nested
    @DisplayName("validateAttempt")
    class ValidateAttempt {

        @Test
        @DisplayName("throws when a non-creator attempts an unpublished level")
        void testValidateAttemptUnpublishedNonCreator() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> attemptService.validateAttempt(USER_ID, unpublishedLevel));
        }

        @Test
        @DisplayName("does not throw for a published level")
        void testValidateAttemptPublished() {
            Assertions.assertDoesNotThrow(() -> attemptService.validateAttempt(USER_ID, publishedLevel));
        }

        @Test
        @DisplayName("does not throw when the creator attempts their own unpublished level")
        void testValidateAttemptCreatorUnpublished() {
            Assertions.assertDoesNotThrow(() -> attemptService.validateAttempt(USER_ID, unpublishedLevelByCreator));
        }
    }

    ///
    /// Test class for getLevelsPlayedByUserId.
    ///
    @Nested
    @DisplayName("getLevelsPlayedByUserId")
    class GetLevelsPlayedByUserId {

        @Test
        @DisplayName("returns the count of distinct levels played by a user")
        void testGetLevelsPlayedByUserId() {
            Mockito.when(attemptRepository.countDistinctLevelsByUserId(USER_ID)).thenReturn(Optional.of(5));

            final int result = attemptService.getLevelsPlayedByUserId(USER_ID);

            Assertions.assertEquals(5, result);
        }

        @Test
        @DisplayName("returns 0 when user has not played any levels")
        void testGetLevelsPlayedByUserIdNoLevels() {
            Mockito.when(attemptRepository.countDistinctLevelsByUserId(USER_ID)).thenReturn(Optional.empty());

            final int result = attemptService.getLevelsPlayedByUserId(USER_ID);

            Assertions.assertEquals(0, result);
        }
    }

    ///
    /// Test class for getLevelsCompletedByUserId.
    ///
    @Nested
    @DisplayName("getLevelsCompletedByUserId")
    class GetLevelsCompletedByUserId {

        @Test
        @DisplayName("returns the count of distinct levels completed by a user")
        void testGetLevelsCompletedByUserId() {
            Mockito.when(attemptRepository.countDistinctLevelsByUserIdAndCompletedTrue(USER_ID)).thenReturn(Optional.of(3));

            final int result = attemptService.getLevelsCompletedByUserId(USER_ID);

            Assertions.assertEquals(3, result);
        }

        @Test
        @DisplayName("returns 0 when user has not completed any levels")
        void testGetLevelsCompletedByUserIdNoCompletions() {
            Mockito.when(attemptRepository.countDistinctLevelsByUserIdAndCompletedTrue(USER_ID)).thenReturn(Optional.empty());

            final int result = attemptService.getLevelsCompletedByUserId(USER_ID);

            Assertions.assertEquals(0, result);
        }

        @Test
        @DisplayName("returns fewer than getLevelsPlayedByUserId() when not all attempts are successful")
        void testGetLevelsCompletedByUserIdLessThanPlayed() {
            Mockito.when(attemptRepository.countDistinctLevelsByUserId(USER_ID)).thenReturn(Optional.of(5));
            Mockito.when(attemptRepository.countDistinctLevelsByUserIdAndCompletedTrue(USER_ID)).thenReturn(Optional.of(2));

            final int levelsPlayed = attemptService.getLevelsPlayedByUserId(USER_ID);
            final int levelsCompleted = attemptService.getLevelsCompletedByUserId(USER_ID);

            Assertions.assertTrue(levelsCompleted < levelsPlayed);
        }
    }


    ///
    /// Test class for getLevelStats(Level level).
    ///
    @Nested
    @DisplayName("getStatsForLevel()")
    class GetStatsForLevel {

        @Test
        @DisplayName("returns correct player count, completed count and total attempts")
        void returnsCorrectStats() {
            final LocalDateTime publishedAt = LocalDateTime.of(2024, 1, 1, 0, 0);
            Mockito.when(publishedLevel.getLastPublishedAt()).thenReturn(publishedAt);
            Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(5);
            Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(3);
            Mockito.when(attemptRepository.countAttemptsByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(10L);

            final AttemptService.LevelAttemptStats stats = attemptService.getStatsForLevel(publishedLevel);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(5, stats.players()),
                    () -> Assertions.assertEquals(3, stats.completed()),
                    () -> Assertions.assertEquals(10L, stats.totalAttempts()));
        }

        @Test
        @DisplayName("returns zero when repository returns null")
        void returnsZeroWhenNull() {
            Mockito.when(publishedLevel.getLastPublishedAt()).thenReturn(null);
            Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(null);
            Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(null);
            Mockito.when(attemptRepository.countAttemptsByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.any(), Mockito.any())).thenReturn(0L);

            final AttemptService.LevelAttemptStats stats = attemptService.getStatsForLevel(publishedLevel);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(0, stats.players()),
                    () -> Assertions.assertEquals(0, stats.completed()),
                    () -> Assertions.assertEquals(0L, stats.totalAttempts()));
        }

        @Test
        @DisplayName("uses lastPublishedAt as start date when present")
        void usesLastPublishedAt() {
            final LocalDateTime publishedAt = LocalDateTime.of(2024, 6, 1, 12, 0);
            Mockito.when(publishedLevel.getLastPublishedAt()).thenReturn(publishedAt);
            Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(publishedAt), Mockito.any())).thenReturn(2);
            Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(publishedAt), Mockito.any())).thenReturn(1);
            Mockito.when(attemptRepository.countAttemptsByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(publishedAt), Mockito.any())).thenReturn(4L);

            final AttemptService.LevelAttemptStats stats = attemptService.getStatsForLevel(publishedLevel);

            Assertions.assertEquals(2, stats.players());
            Mockito.verify(attemptRepository).countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(publishedAt), Mockito.any());
        }

        @Test
        @DisplayName("uses year 2000 as start date when lastPublishedAt is null")
        void usesDefaultStartDate() {
            final LocalDateTime defaultStart = LocalDateTime.of(2000, 1, 1, 0, 0);
            Mockito.when(publishedLevel.getLastPublishedAt()).thenReturn(null);
            Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(defaultStart), Mockito.any())).thenReturn(3);
            Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                    Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(1);
            Mockito.when(attemptRepository.countAttemptsByLevelInPeriod(
                    Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(5L);

            attemptService.getStatsForLevel(publishedLevel);

            Mockito.verify(attemptRepository).countDistinctPlayersByLevelInPeriod(
                    Mockito.eq(LEVEL_ID), Mockito.eq(defaultStart), Mockito.any());
        }
    }

    /// test class for isCreatorReadyToPublish()
    @Nested
    @DisplayName("isCreatorReadyToPublish()")
    class IsCreatorReadyToPublish {

        /// Builds a completed attempt for the creator of publishedLevel.
        private Attempt completedAttempt(final @Nullable Integer checkpointIdx) {
            final Attempt attempt = new Attempt(CREATOR_ID, LEVEL_ID, START, checkpointIdx);
            attempt.complete(END, true);
            return attempt;
        }

        @Test
        @DisplayName("returns true when spawn is completed and there are no checkpoints")
        void returnsTrueWhenSpawnCompletedAndNoCheckpoints() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of());
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of(completedAttempt(null)));

            Assertions.assertTrue(attemptService.isCreatorReadyToPublish(publishedLevel));
        }

        @Test
        @DisplayName("returns true when spawn and all checkpoints are completed")
        void returnsTrueWhenAllPathsCompleted() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new CheckpointPosition(1, 1),
                    new CheckpointPosition(2, 2)));
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of(completedAttempt(null), completedAttempt(0), completedAttempt(1)));

            Assertions.assertTrue(attemptService.isCreatorReadyToPublish(publishedLevel));
        }

        @Test
        @DisplayName("returns false when attempt list is empty")
        void returnsFalseWhenNoAttempts() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of());
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of());

            Assertions.assertFalse(attemptService.isCreatorReadyToPublish(publishedLevel));
        }

        @Test
        @DisplayName("returns false when a checkpoint completion is missing")
        void returnsFalseWhenCheckpointMissing() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new CheckpointPosition(1, 1),
                    new CheckpointPosition(2, 2)));
            // spawn + checkpoint 0 only; checkpoint 1 missing
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of(completedAttempt(null), completedAttempt(0)));

            Assertions.assertFalse(attemptService.isCreatorReadyToPublish(publishedLevel));
        }

        @Test
        @DisplayName("returns false when only checkpoint attempts exist but no spawn")
        void returnsFalseWhenOnlyCheckpointAttemptsExist() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of(
                    new CheckpointPosition(1, 1)));
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of(completedAttempt(0)));

            Assertions.assertFalse(attemptService.isCreatorReadyToPublish(publishedLevel));
        }

        @Test
        @DisplayName("ignores in-progress attempts when evaluating readiness")
        void ignoresInProgressAttempts() {
            Mockito.when(publishedLevel.getCheckpoints()).thenReturn(List.of());
            final Attempt inProgress = new Attempt(CREATOR_ID, LEVEL_ID, START, null);
            Mockito.when(attemptRepository.findAllByUserIdAndLevelId(CREATOR_ID, LEVEL_ID))
                    .thenReturn(List.of(inProgress));

            Assertions.assertFalse(attemptService.isCreatorReadyToPublish(publishedLevel));
        }
    }

}