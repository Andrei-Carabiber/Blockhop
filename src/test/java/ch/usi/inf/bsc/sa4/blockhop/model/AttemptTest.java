package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Attempt class.
 */
@DisplayName("In the Attempt class")
/* default */ class AttemptTest {

    /**
     * Default constructor.
     */
    /* default */ AttemptTest() {}

    /**
     * Sample USER ID.
     */
    private static final String VALID_USER_ID  = "user-123";

    /**
     * Sample LEVEL ID
     */
    private static final String VALID_LEVEL_ID = "level-abc";

    /**
     * LocalDateTime START.
     */
    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);

    /**
     * LocalDateTime END.
     */
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    /**
     * Test suite for Attempt class.
     */
    @Test
    @DisplayName("should instantiate the test suite")
    void testSuiteInstantiates() {
        assertNotNull(new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START));
    }

    /** 
     * Tests for Attempt class constructors.
    */
    @Nested
    @DisplayName("Constructor tests")
    /* default */ class ConstructorTests {

        /**
         * Default constructor.
         */
        /* default */ ConstructorTests() {}

        @Test
        @DisplayName("convenience constructor works as expected with valid in-progress input")
        void validConvenienceConstructorTest() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
    
            assertAll("Verify Attempt properties",
                    () -> assertEquals(VALID_USER_ID, attempt.getUserId()),
                    () -> assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                    () -> assertEquals(START, attempt.getStartedAt()),
                    () -> assertFalse(attempt.isCompleted()),
                    () -> assertTrue(attempt.getEndedAt().isEmpty())
            );
        }
    
        @Test
        @DisplayName("full constructor works as expected with valid completed input")
        void validFullConstructorCompletedTest() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));
    
            assertAll("Verify Attempt properties",
                    () -> assertEquals(VALID_USER_ID, attempt.getUserId()),
                    () -> assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                    () -> assertEquals(START, attempt.getStartedAt()),
                    () -> assertTrue(attempt.isCompleted()),
                    () -> assertEquals(Optional.of(END), attempt.getEndedAt())
            );
        }
    
        @Test
        @DisplayName("constructor accepts endedAt one nanosecond after startedAt")
        void boundaryEndedAtOneNanoAfterStart() {
            assertDoesNotThrow(() ->
                new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.plusNanos(1))));
        }
    
        public static Stream<Arguments> invalidConstructorInputProvider() {
            return Stream.of(
                    Arguments.of("   ", VALID_LEVEL_ID, "userId must not be blank"),
                    Arguments.of("",   VALID_LEVEL_ID, "userId must not be blank"),
                    Arguments.of(VALID_USER_ID, "   ", "levelId must not be blank"),
                    Arguments.of(VALID_USER_ID, "",    "levelId must not be blank")
            );
        }
    
        @ParameterizedTest(name = "constructor throws when userId={0} levelId={1}: expects \"{2}\"")
        @MethodSource("invalidConstructorInputProvider")
        void constructorThrowsOnInvalidInput(final String userId, final String levelId, String expectedMessage) {
            assertThrows(IllegalArgumentException.class,
                        () -> new Attempt(userId, levelId, START));
    
        }
    
        @Test
        @DisplayName("constructor throws when endedAt equals startedAt")
        void throwsOnEndedAtEqualToStartedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(START);
            assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt);
            });
        }
    
        @Test
        @DisplayName("constructor throws when endedAt is before startedAt")
        void throwsOnEndedAtBeforeStartedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(START.minusSeconds(1));
            assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt);
            });
        }
    
        @Test
        @DisplayName("constructor throws when completed is true and endedAt is empty")
        void throwsOnCompletedTrueWithEmptyEndedAt() {
            final Optional<LocalDateTime> endedAt = Optional.empty();
            assertThrows(IllegalArgumentException.class, () -> { 
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt);
            });
        }
    
        @Test
        @DisplayName("constructor throws when completed is false and endedAt is present")
        void throwsOnCompletedFalseWithPresentEndedAt() {
            final Optional<LocalDateTime> endedAt = Optional.of(END);
            assertThrows(IllegalArgumentException.class, () -> {
                Attempt _ = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, false, START, endedAt);
            });
        } 
    
        @Test
        @DisplayName("constructors initialize all progress counters to zero")
        void constructorsInitializeProgressToZero() {
    
            final Attempt inProgress = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
            final Attempt completed = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));
    
            assertAll(
                    () -> assertEquals(0, inProgress.getCoinsCollected()),
                    () -> assertEquals(0, inProgress.getSnailsKilled()),
                    () -> assertEquals(0, inProgress.getSlimesKilled()),
                    () -> assertEquals(0, inProgress.getBoxesBroken()),
                    () -> assertEquals(0, completed.getCoinsCollected()),
                    () -> assertEquals(0, completed.getSnailsKilled()),
                    () -> assertEquals(0, completed.getSlimesKilled()),
                    () -> assertEquals(0, completed.getBoxesBroken())
            );
        }
    }


    /**
     * Tests for the complete() method.
     */
    @Nested
    @DisplayName("complete() method tests")
    /* default */ class CompleteMethodTests {

        /**
         * Default constructor.
         */
        /* default */ CompleteMethodTests() {}

        @Test
        @DisplayName("complete() works as expected with a valid endedAt")
        void completeValidEndedAt() {
            Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.complete(END, true);

            assertAll(
                    () -> assertTrue(attempt.isCompleted()),
                    () -> assertEquals(Optional.of(END), attempt.getEndedAt())
            );
        }

        @Test
        @DisplayName("complete() accepts endedAt one nanosecond after startedAt")
        void completeBoundaryOneNanoAfterStart() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertAll(
                    () -> assertDoesNotThrow(() -> attempt.complete(START.plusNanos(1), true)),
                    () -> assertTrue(attempt.isCompleted())
            );
        }

        @Test
        @DisplayName("complete() marks attempt as completed even when user has not reached end gate")
        void completeSucceedsWhenNotReachedEndGate() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.complete(END, false);
            assertTrue(attempt.isCompleted());
        }

        @Test
        @DisplayName("complete() throws when endedAt equals startedAt and does not modify state")
        void completeThrowsOnEndedAtEqualToStartedAt() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertAll(
                    () -> assertThrows(IllegalArgumentException.class, () -> attempt.complete(START, true)),
                    () -> assertFalse(attempt.isCompleted()),
                    () -> assertTrue(attempt.getEndedAt().isEmpty())
            );
        }

        @Test
        @DisplayName("complete() throws when endedAt is before startedAt and does not modify state")
        void completeThrowsOnEndedAtBeforeStartedAt() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            final LocalDateTime invalidEndTime = START.minusMinutes(1);

            assertAll(
                    () -> assertThrows(IllegalArgumentException.class, () -> attempt.complete(invalidEndTime, true), "endedAt must be strictly after startedAt"),
                    () -> assertFalse(attempt.isCompleted()),
                    () -> assertTrue(attempt.getEndedAt().isEmpty())
            );
        }

    }


    /**
     * Tests for utility methods.
     */
    @Nested
    @DisplayName("utility method tests")
    /* default */ class UtilityMethodTests {

        /**
         * Default constructor.
         */
        /* default */ UtilityMethodTests() {}

        @Test
        @DisplayName("toString() contains key fields for an in-progress attempt")
        void shouldReturnCorrectStringRepresentationInProgress() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            final String result = attempt.toString();

            assertAll(
                    () -> assertTrue(result.contains(VALID_USER_ID)),
                    () -> assertTrue(result.contains(VALID_LEVEL_ID)),
                    () -> assertTrue(result.contains(START.toString())),
                    () -> assertTrue(result.contains("in progress")),
                    () -> assertTrue(result.contains("coinsCollected=0")),
                    () -> assertTrue(result.contains("snailsKilled=0")),
                    () -> assertTrue(result.contains("slimesKilled=0")),
                    () -> assertTrue(result.contains("boxesBroken=0"))
            );
        }

        @Test
        @DisplayName("toString() contains completed and endedAt for a completed attempt")
        void shouldReturnCorrectStringRepresentationCompleted() {
            Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));
            attempt.addCollectedCoins(2);
            attempt.addKilledSnails(1);
            attempt.addKilledSlimes(3);
            attempt.addBrokenBoxes(4);

            String result = attempt.toString();

            assertAll(
                    () -> assertTrue(result.contains("completed")),
                    () -> assertTrue(result.contains(END.toString())),
                    () -> assertTrue(result.contains("coinsCollected=2")),
                    () -> assertTrue(result.contains("snailsKilled=1")),
                    () -> assertTrue(result.contains("slimesKilled=3")),
                    () -> assertTrue(result.contains("boxesBroken=4"))
            );

        }
        
        @Test
        @DisplayName("equals() returns false when progress counters differ")
        void equalsReturnsFalseWhenProgressDiffers() {
            final Attempt first = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
            final Attempt second = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        
            second.addKilledSlimes(1);
        
            assertNotEquals(first, second);
        }

        public static Stream<Arguments> equalsProvider() {
            final Attempt base = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
            final Attempt same = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
            final Attempt diff = new Attempt(VALID_USER_ID, "level-xyz", START);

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
            assertEquals(expected, attempt.equals(other), description);
        }

        @Test
        @DisplayName("hashCode() is consistent if the object does not change")
        void consistentHashCode() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertEquals(attempt.hashCode(), attempt.hashCode());
        }

        @Test
        @DisplayName("hashCode() is the same for two attempts with the same fields")
        void sameHashCodeForEqualAttempts() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
            final Attempt other  = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            if (attempt.equals(other)) {
                assertEquals(attempt.hashCode(), other.hashCode());
            }
        }
    }

    /** 
     * Tests for mutator methods.
     */
    @Nested
    @DisplayName("mutator tests")
    /* default */ class MutatorTests {

        /**
         * Default constructor.
         */
        /* default */ MutatorTests() {}

        @Test
        @DisplayName("addCollectedCoins() increases collected coins")
        void addCollectedCoinsWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.addCollectedCoins(3);

            assertEquals(3, attempt.getCoinsCollected());
        }

        @Test
        @DisplayName("addKilledSnails() increases killed snails")
        void addKilledSnailsWorks() {

            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.addKilledSnails(4);

            assertEquals(4, attempt.getSnailsKilled());
        }

        @Test
        @DisplayName("addKilledSlimes() increases killed slimes")
        void addKilledSlimesWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.addKilledSlimes(2);

            assertEquals(2, attempt.getSlimesKilled());
        }

        @Test
        @DisplayName("addBrokenBoxes() increases broken boxes")
        void addBrokenBoxesWorks() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            attempt.addBrokenBoxes(5);

            assertEquals(5, attempt.getBoxesBroken());
        }

        @Test
        @DisplayName("addCollectedCoins() throws when amount is negative")
        void addCollectedCoinsThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertThrows(IllegalArgumentException.class, () -> attempt.addCollectedCoins(-1));
        }

        @Test
        @DisplayName("addKilledSnails() throws when amount is negative")
        void addKilledSnailsThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSnails(-1));
        }

        @Test
        @DisplayName("addKilledSlimes() throws when amount is negative")
        void addKilledSlimesThrowsOnNegativeAmount() {
            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSlimes(-1));
        }

        @Test
        @DisplayName("addBrokenBoxes() throws when amount is negative")
        void addBrokenBoxesThrowsOnNegativeAmount() {

            final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

            assertThrows(IllegalArgumentException.class, () -> attempt.addBrokenBoxes(-1));
        }
    }
}