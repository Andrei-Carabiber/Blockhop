package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;
import java.util.Optional;

/// Tests for AttemptDto.
@DisplayName("In the AttemptDto class")
class AttemptDtoTest {

    /// Sample start time used throughout the tests.
    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

    /// Sample end time used throughout the tests.
    private static final LocalDateTime END = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    /// Sample user id used throughout the tests.
    private static final String USER_ID = "user-123";

    /// Sample level id used throughout the tests.
    private static final String LEVEL_ID = "level-abc";

    /// Sample startedFromCheckpoint used throughout the tests.
    private static final Integer STARTED_FROM_CHECKPOINT = 0;

    @Test
    @DisplayName("from() maps an in-progress attempt correctly")
    void fromMapsInProgressAttempt() {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

        final AttemptDto dto = AttemptDto.from(attempt, false);

        Assertions.assertAll(
                () -> Assertions.assertEquals(Optional.empty(), dto.id()),
                () -> Assertions.assertEquals(USER_ID, dto.userId()),
                () -> Assertions.assertEquals(LEVEL_ID, dto.levelId()),
                () -> Assertions.assertFalse(dto.completed()),
                () -> Assertions.assertEquals(START, dto.startedAt()),
                () -> Assertions.assertEquals(Optional.empty(), dto.endedAt()),
                () -> Assertions.assertEquals(0, dto.coinsCollected()),
                () -> Assertions.assertEquals(0, dto.snailsKilled()),
                () -> Assertions.assertEquals(0, dto.slimesKilled()),
                () -> Assertions.assertEquals(0, dto.boxesBroken()),
                () -> Assertions.assertFalse(dto.metClearCondition())
        );
    }

    @Test
    @DisplayName("from() maps a completed attempt correctly")
    void fromMapsCompletedAttempt() {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);

        final AttemptDto dto = AttemptDto.from(attempt, true);

        Assertions.assertAll(
                () -> Assertions.assertTrue(dto.completed()),
                () -> Assertions.assertEquals(Optional.of(END), dto.endedAt()),
                () -> Assertions.assertTrue(dto.metClearCondition())
        );
    }

    @Test
    @DisplayName("from() maps progress counters correctly")
    void fromMapsProgressCounters() {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
        attempt.addCollectedCoins(3);
        attempt.addKilledSnails(1);
        attempt.addKilledSlimes(2);
        attempt.addBrokenBoxes(4);

        final AttemptDto dto = AttemptDto.from(attempt, false);

        Assertions.assertAll(
                () -> Assertions.assertEquals(3, dto.coinsCollected()),
                () -> Assertions.assertEquals(1, dto.snailsKilled()),
                () -> Assertions.assertEquals(2, dto.slimesKilled()),
                () -> Assertions.assertEquals(4, dto.boxesBroken())
        );
    }

    @Test
    @DisplayName("from() sets metClearCondition to false when not met")
    void fromSetsClearConditionFalse() {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
        final AttemptDto dto = AttemptDto.from(attempt, false);
        Assertions.assertFalse(dto.metClearCondition());
    }
}