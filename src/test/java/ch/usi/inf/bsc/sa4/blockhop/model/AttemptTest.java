package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;


/// Tests for Attempt class.
@DisplayName("In the Attempt class")
class AttemptTest { /* default */

    /// Sample USER ID.
    private static final String VALID_USER_ID  = "user-123";

    /// Sample LEVEL ID.
    private static final String VALID_LEVEL_ID = "level-abc";

    /// LocalDateTime START.
    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

    /// LocalDateTime END.
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    /// Sample STARTED_FROM_CHECKPOINT.
    private static final Integer STARTED_FROM_CHECKPOINT = 0;

    @Test
    @DisplayName("should instantiate the test suite")
    void testSuiteInstantiates() {
        Assertions.assertNotNull(new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT));
    }

    /// Tests for Attempt class constructors.
    @Nested
    @DisplayName("Constructor tests")
    class ConstructorTests { /* default */

        @Test
        @DisplayName("convenience constructor works as expected with valid in-progress input")
        void validConvenienceConstructorTest() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertAll("Verify Attempt properties",
                    () -> Assertions.assertEquals(VALID_USER_ID, attempt.getUserId()),
                    () -> Assertions.assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                    () -> Assertions.assertEquals(START, attempt.getStartedAt()),
                    () -> Assertions.assertFalse(attempt.isCompleted()),
                    () -> Assertions.assertTrue(attempt.getEndedAt().isEmpty()),
                    () -> Assertions.assertEquals(STARTED_FROM_CHECKPOINT, attempt.getStartedFromCheckpoint())
            );
        }

        @Test
        @DisplayName("full constructor works as expected with valid completed input")
        void validFullConstructorCompletedTest() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);

            Assertions.assertAll("Verify Attempt properties",
                    () -> Assertions.assertEquals(VALID_USER_ID, attempt.getUserId()),
                    () -> Assertions.assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                    () -> Assertions.assertEquals(START, attempt.getStartedAt()),
                    () -> Assertions.assertTrue(attempt.isCompleted()),
                    () -> Assertions.assertEquals(Optional.of(END), attempt.getEndedAt()),
                    () -> Assertions.assertEquals(STARTED_FROM_CHECKPOINT, attempt.getStartedFromCheckpoint())
            );
        }

        @Test
        @DisplayName("constructor accepts endedAt one nanosecond after startedAt")
        void boundaryEndedAtOneNanoAfterStart() {
            Assertions.assertDoesNotThrow(() ->
                    new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.plusNanos(1)), STARTED_FROM_CHECKPOINT));
        }

        /// Provider for invalid constructor input.
        /// @return Stream of Arguments.
        private static Stream<Arguments> invalidConstructorInputProvider() {
            return Stream.of(
                    Arguments.of("   ", VALID_LEVEL_ID, "userId must not be blank"),
                    Arguments.of("",   VALID_LEVEL_ID, "userId must not be blank"),
                    Arguments.of(VALID_USER_ID, "   ", "levelId must not be blank"),
                    Arguments.of(VALID_USER_ID, "",    "levelId must not be blank")
            );
        }

        @ParameterizedTest(name = "constructor throws when userId={0} levelId={1}: expects \"{2}\"")
        @MethodSource("invalidConstructorInputProvider")
        void constructorThrowsOnInvalidInput(final String userId, final String levelId, final String expectedMessage) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(userId, levelId, START, STARTED_FROM_CHECKPOINT);
            });
        }

        @Test
        @DisplayName("constructor throws when endedAt equals startedAt")
        void throwsOnEndedAtEqualToStartedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(START);
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt, STARTED_FROM_CHECKPOINT);
            });
        }

        @Test
        @DisplayName("constructor throws when endedAt is before startedAt")
        void throwsOnEndedAtBeforeStartedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(START.minusSeconds(1));
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt, STARTED_FROM_CHECKPOINT);
            });
        }

        @Test
        @DisplayName("constructor throws when completed is true and endedAt is empty")
        void throwsOnCompletedTrueWithEmptyEndedAt() {
            final Optional<LocalDateTime> endedAt = Optional.empty();
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt, STARTED_FROM_CHECKPOINT);
            });
        }

        @Test
        @DisplayName("constructor throws when completed is false and endedAt is present")
        void throwsOnCompletedFalseWithPresentEndedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(END);
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, false, START, endedAt, STARTED_FROM_CHECKPOINT);
            });
        }

        @Test
        @DisplayName("constructors initialize all progress counters to zero")
        void constructorsInitializeProgressToZero() {
            final Attempt inProgress = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt completed = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(0, inProgress.getCoinsCollected()),
                    () -> Assertions.assertEquals(0, inProgress.getSnailsKilled()),
                    () -> Assertions.assertEquals(0, inProgress.getSlimesKilled()),
                    () -> Assertions.assertEquals(0, inProgress.getBoxesBroken()),
                    () -> Assertions.assertEquals(0, completed.getCoinsCollected()),
                    () -> Assertions.assertEquals(0, completed.getSnailsKilled()),
                    () -> Assertions.assertEquals(0, completed.getSlimesKilled()),
                    () -> Assertions.assertEquals(0, completed.getBoxesBroken())
            );
        }
    }


    /// Tests for the complete() method.
    @Nested
    @DisplayName("complete() method tests")
    class CompleteMethodTests { /* default */

        @Test
        @DisplayName("complete() works as expected with a valid endedAt")
        void completeValidEndedAt() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.complete(END, true);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(attempt.isCompleted()),
                    () -> Assertions.assertEquals(Optional.of(END), attempt.getEndedAt())
            );
        }

        @Test
        @DisplayName("complete() accepts endedAt one nanosecond after startedAt")
        void completeBoundaryOneNanoAfterStart() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertAll(
                    () -> Assertions.assertDoesNotThrow(() -> attempt.complete(START.plusNanos(1), true)),
                    () -> Assertions.assertTrue(attempt.isCompleted())
            );
        }

        @Test
        @DisplayName("complete() leaves attempt not completed when user has not reached end gate")
        void completeLeavesNotCompletedWhenNotReachedEndGate() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.complete(END, false);
            Assertions.assertFalse(attempt.isCompleted());
        }

        @Test
        @DisplayName("complete() throws when endedAt equals startedAt and does not modify state")
        void completeThrowsOnEndedAtEqualToStartedAt() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertAll(
                    () -> Assertions.assertThrows(IllegalArgumentException.class, () -> attempt.complete(START, true)),
                    () -> Assertions.assertFalse(attempt.isCompleted()),
                    () -> Assertions.assertTrue(attempt.getEndedAt().isEmpty())
            );
        }

        @Test
        @DisplayName("complete() throws when endedAt is before startedAt and does not modify state")
        void completeThrowsOnEndedAtBeforeStartedAt() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            final LocalDateTime invalidEndTime = START.minusMinutes(1);

            Assertions.assertAll(
                    () -> Assertions.assertThrows(IllegalArgumentException.class,
                            () -> attempt.complete(invalidEndTime, true),
                            "endedAt must be strictly after startedAt"),
                    () -> Assertions.assertFalse(attempt.isCompleted()),
                    () -> Assertions.assertTrue(attempt.getEndedAt().isEmpty())
            );
        }
    }


    /// Tests for utility methods.
    @Nested
    @DisplayName("utility method tests")
    class UtilityMethodTests { /* default */

        @Test
        @DisplayName("toString() contains key fields for an in-progress attempt")
        void shouldReturnCorrectStringRepresentationInProgress() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            final String result = attempt.toString();

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.contains(VALID_USER_ID)),
                    () -> Assertions.assertTrue(result.contains(VALID_LEVEL_ID)),
                    () -> Assertions.assertTrue(result.contains(START.toString())),
                    () -> Assertions.assertTrue(result.contains("in progress")),
                    () -> Assertions.assertTrue(result.contains("coinsCollected=0")),
                    () -> Assertions.assertTrue(result.contains("snailsKilled=0")),
                    () -> Assertions.assertTrue(result.contains("slimesKilled=0")),
                    () -> Assertions.assertTrue(result.contains("boxesBroken=0"))
            );
        }

        @Test
        @DisplayName("toString() contains completed and endedAt for a completed attempt")
        void shouldReturnCorrectStringRepresentationCompleted() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END), STARTED_FROM_CHECKPOINT);
            attempt.addCollectedCoins(2);
            attempt.addKilledSnails(1);
            attempt.addKilledSlimes(3);
            attempt.addBrokenBoxes(4);

            final String result = attempt.toString();

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.contains("completed")),
                    () -> Assertions.assertTrue(result.contains(END.toString())),
                    () -> Assertions.assertTrue(result.contains("coinsCollected=2")),
                    () -> Assertions.assertTrue(result.contains("snailsKilled=1")),
                    () -> Assertions.assertTrue(result.contains("slimesKilled=3")),
                    () -> Assertions.assertTrue(result.contains("boxesBroken=4"))
            );
        }

        @Test
        @DisplayName("equals() returns false when progress counters differ")
        void equalsReturnsFalseWhenProgressDiffers() {
            final Attempt first = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt second = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            second.addKilledSlimes(1);

            Assertions.assertNotEquals(first, second);
        }

        /// Provider for equals() tests.
        /// @return Stream of Arguments.
        private static Stream<Arguments> equalsProvider() {
            final Attempt base = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt same = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt diff = new Attempt(VALID_USER_ID, "level-xyz", START, STARTED_FROM_CHECKPOINT);

            return Stream.of(
                    Arguments.of(base, base,             Boolean.TRUE,  "same object"),
                    Arguments.of(base, same,             Boolean.TRUE,  "two in-progress attempts with same fields"),
                    Arguments.of(base, diff,             Boolean.FALSE, "attempts with different levelIds"),
                    Arguments.of(base, null,             Boolean.FALSE, "attempt compared to null"),
                    Arguments.of(base, "not an Attempt", Boolean.FALSE, "attempt compared to a different type")
            );
        }

        @ParameterizedTest(name = "equals() should return {2} for {3}")
        @MethodSource("equalsProvider")
        void testEquals(final Attempt attempt, final Object other, final boolean expected, final String description) {
            Assertions.assertEquals(expected, attempt.equals(other), description);
        }

        @Test
        @DisplayName("hashCode() is the same for two attempts with the same checkpoint start")
        void sameHashCodeForEqualAttemptsWithCheckpoint() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt other  = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertEquals(attempt, other);
            Assertions.assertEquals(attempt.hashCode(), other.hashCode());
        }

        @Test
        @DisplayName("equals() returns false when startedFromCheckpoint differs")
        void equalsReturnsFalseWhenStartedFromCheckpointDiffers() {
            final Attempt attemptFromCheckpoint = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);
            final Attempt attemptFromSpawn = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, null);

            Assertions.assertNotEquals(attemptFromCheckpoint, attemptFromSpawn);
        }
    }

    /// Tests for mutator methods.
    @Nested
    @DisplayName("mutator tests")
    class MutatorTests { /* default */

        @Test
        @DisplayName("addCollectedCoins() increases collected coins")
        void addCollectedCoinsWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.addCollectedCoins(3);

            Assertions.assertEquals(3, attempt.getCoinsCollected());
        }

        @Test
        @DisplayName("addKilledSnails() increases killed snails")
        void addKilledSnailsWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.addKilledSnails(4);

            Assertions.assertEquals(4, attempt.getSnailsKilled());
        }

        @Test
        @DisplayName("addKilledSlimes() increases killed slimes")
        void addKilledSlimesWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.addKilledSlimes(2);

            Assertions.assertEquals(2, attempt.getSlimesKilled());
        }

        @Test
        @DisplayName("addBrokenBoxes() increases broken boxes")
        void addBrokenBoxesWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            attempt.addBrokenBoxes(5);

            Assertions.assertEquals(5, attempt.getBoxesBroken());
        }

        @Test
        @DisplayName("addCollectedCoins() throws when amount is negative")
        void addCollectedCoinsThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertThrows(IllegalArgumentException.class, () -> attempt.addCollectedCoins(-1));
        }

        @Test
        @DisplayName("addKilledSnails() throws when amount is negative")
        void addKilledSnailsThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSnails(-1));
        }

        @Test
        @DisplayName("addKilledSlimes() throws when amount is negative")
        void addKilledSlimesThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSlimes(-1));
        }

        @Test
        @DisplayName("addBrokenBoxes() throws when amount is negative")
        void addBrokenBoxesThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START, STARTED_FROM_CHECKPOINT);

            Assertions.assertThrows(IllegalArgumentException.class, () -> attempt.addBrokenBoxes(-1));
        }
    }
}