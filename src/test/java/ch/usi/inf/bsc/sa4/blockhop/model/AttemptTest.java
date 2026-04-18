package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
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
class AttemptTest {

    AttemptTest() {
        // Explicit empty constructor.
    }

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


    /* CONSTRUCTOR TESTS */

    @Test
    /**
     * Convenience constructor test case with valid in-progress input.
     */
    @DisplayName("convenience constructor works as expected with valid in-progress input")
    void validConvenienceConstructorTest() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertAll("Verify Attempt properties",
                () -> assertEquals(VALID_USER_ID, attempt.getUserId()),
                () -> assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                () -> assertEquals(START, attempt.getStartedAt()),
                () -> assertFalse(attempt.isCompleted()),
                () -> assertTrue(attempt.getEndedAt().isEmpty())
        );
    }

    @Test
    /**
     * Full constructor test case with valid completed input.
     */
    @DisplayName("full constructor works as expected with valid completed input")
    void validFullConstructorCompletedTest() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));

        assertAll("Verify Attempt properties",
                () -> assertEquals(VALID_USER_ID, attempt.getUserId()),
                () -> assertEquals(VALID_LEVEL_ID, attempt.getLevelId()),
                () -> assertEquals(START, attempt.getStartedAt()),
                () -> assertTrue(attempt.isCompleted()),
                () -> assertEquals(Optional.of(END), attempt.getEndedAt())
        );
    }

    @Test
    /**
     * Constructor test case with endedAt one nanosecond after startedAt.
     */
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
    /**
     * Constructor test case with invalid input.
     */
    @MethodSource("invalidConstructorInputProvider")
    void constructorThrowsOnInvalidInput(String userId, String levelId, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Attempt(userId, levelId, START));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    /**
     * Constructor test case with endedAt equals startedAt.
     */
    @DisplayName("constructor throws when endedAt equals startedAt")
    void throwsOnEndedAtEqualToStartedAt() {
        Optional<LocalDateTime> endedAt = Optional.of(START);
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt));
    }

    @Test
    /**
     * Constructor test case with endedAt before startedAt.
     */
    @DisplayName("constructor throws when endedAt is before startedAt")
    void throwsOnEndedAtBeforeStartedAt() {
        Optional<LocalDateTime> endedAt = Optional.of(START.minusSeconds(1));
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt));
    }

    @Test
    /**
     * Constructor test case with completed is true and endedAt is empty.
     */
    @DisplayName("constructor throws when completed is true and endedAt is empty")
    void throwsOnCompletedTrueWithEmptyEndedAt() {
        Optional<LocalDateTime> endedAt = Optional.empty();
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, endedAt));
    }

    @Test
    /**
     * Constructor test case with completed is false and endedAt is present.
     */
    @DisplayName("constructor throws when completed is false and endedAt is present")
    void throwsOnCompletedFalseWithPresentEndedAt() {
        Optional<LocalDateTime> endedAt = Optional.of(END);
        assertThrows(IllegalArgumentException.class,
            () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, false, START, endedAt));
    }

    @Test
    /**
     * Constructor test case to verify that both constructors initialize all progress counters to zero.
     */
    @DisplayName("constructors initialize all progress counters to zero")
    void constructorsInitializeProgressToZero() {

        Attempt inProgress = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt completed = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));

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

    /* COMPLETE METHOD TESTS */

    @Test
    /**
     * complete() test case with a valid endedAt.
     */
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
    /**
     * complete() test case with endedAt one nanosecond after startedAt.
     */
    @DisplayName("complete() accepts endedAt one nanosecond after startedAt")
    void completeBoundaryOneNanoAfterStart() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertAll(
                () -> assertDoesNotThrow(() -> attempt.complete(START.plusNanos(1), true)),
                () -> assertTrue(attempt.isCompleted())
        );
    }

    @Test
    /**
     * complete() test case when user has not reached end gate.
     */
    @DisplayName("complete() marks attempt as completed even when user has not reached end gate")
    void completeSucceedsWhenNotReachedEndGate() {
        final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.complete(END, false);
        assertTrue(attempt.isCompleted());
    }

    @Test
    /**
     * complete() test case when endedAt equals startedAt, which should throw an exception and not modify the attempt's state.
     */
    @DisplayName("complete() throws when endedAt equals startedAt and does not modify state")
    void completeThrowsOnEndedAtEqualToStartedAt() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> attempt.complete(START, true)),
                () -> assertFalse(attempt.isCompleted()),
                () -> assertTrue(attempt.getEndedAt().isEmpty())
        );
    }

    @Test
    /**
     * complete() test case when endedAt is before startedAt, which should throw an exception and not modify the attempt's state.
     */
    @DisplayName("complete() throws when endedAt is before startedAt and does not modify state")
    void completeThrowsOnEndedAtBeforeStartedAt() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        var invalidEndTime = START.minusMinutes(1);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> attempt.complete(invalidEndTime, true), "endedAt must be strictly after startedAt"),
                () -> assertFalse(attempt.isCompleted()),
                () -> assertTrue(attempt.getEndedAt().isEmpty())
        );
    }


    /* UTILITY METHOD TESTS */

    @Test
    /**
     * toString() test case for an in-progress attempt.
     */
    @DisplayName("toString() contains key fields for an in-progress attempt")
    void toStringInProgress() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        String result = attempt.toString();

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
    /**
     * toString() test case for a completed attempt.
     */
    @DisplayName("toString() contains completed and endedAt for a completed attempt")
    void toStringCompleted() {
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
    /**
     * equals() test case when progress counters differ.
     */
    @DisplayName("equals() returns false when progress counters differ")
    void equalsReturnsFalseWhenProgressDiffers() {
        Attempt first = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt second = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
    
        second.addKilledSlimes(1);
    
        assertNotEquals(first, second);
    }

    public static Stream<Arguments> equalsProvider() {
        Attempt base = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt same = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt diff = new Attempt(VALID_USER_ID, "level-xyz", START);

        return Stream.of(
                Arguments.of(base, base,             true,  "same object"),
                Arguments.of(base, same,             true,  "two in-progress attempts with same fields"),
                Arguments.of(base, diff,             false, "attempts with different levelIds"),
                Arguments.of(base, null,             false, "attempt compared to null"),
                Arguments.of(base, "not an Attempt", false, "attempt compared to a different type")
        );
    }

    @ParameterizedTest(name = "equals() should return {2} for {3}")
    /**
     * equals() test case for an attempt with no changes.
     * @param attempt
     * @param other
     * @param expected
     * @param description
     */
    @MethodSource("equalsProvider")
    void testEquals(Attempt attempt, Object other, boolean expected, String description) {
        assertEquals(expected, attempt.equals(other));
    }

    @Test
    /**
     * hashCode() test case for an attempt with no changes.
     */
    @DisplayName("hashCode() is consistent if the object does not change")
    void consistentHashCode() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertEquals(attempt.hashCode(), attempt.hashCode());
    }

    @Test
    /**
     * hashCode() test case for two attempts with the same fields.
     */
    @DisplayName("hashCode() is the same for two attempts with the same fields")
    void sameHashCodeForEqualAttempts() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt other  = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        if (attempt.equals(other)) {
            assertEquals(attempt.hashCode(), other.hashCode());
        }
    }

    /** MUTATORS */

    @Test
    /**
     * addCollectedCoins() test case for valid input.
     */
    @DisplayName("addCollectedCoins() increases collected coins")
    void addCollectedCoinsWorks() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.addCollectedCoins(3);

        assertEquals(3, attempt.getCoinsCollected());
    }

    @Test
    /**
     * addKilledSnails() test case for valid input.
     */
    @DisplayName("addKilledSnails() increases killed snails")
    void addKilledSnailsWorks() {

        final Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.addKilledSnails(4);

        assertEquals(4, attempt.getSnailsKilled());
    }

    @Test
    /**
     * addKilledSlimes() test case for valid input.
     */
    @DisplayName("addKilledSlimes() increases killed slimes")
    void addKilledSlimesWorks() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.addKilledSlimes(2);

        assertEquals(2, attempt.getSlimesKilled());
    }

    @Test
    /**
     * addBrokenBoxes() test case for valid input.
     */
    @DisplayName("addBrokenBoxes() increases broken boxes")
    void addBrokenBoxesWorks() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.addBrokenBoxes(5);

        assertEquals(5, attempt.getBoxesBroken());
    }

    @Test
    /**
     * addCollectedCoins() test case when amount is negative.
     */
    @DisplayName("addCollectedCoins() throws when amount is negative")
    void addCollectedCoinsThrowsOnNegativeAmount() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.addCollectedCoins(-1));
    }

    @Test
    /**
     * addKilledSnails() test case when amount is negative.
     */
    @DisplayName("addKilledSnails() throws when amount is negative")
    void addKilledSnailsThrowsOnNegativeAmount() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSnails(-1));
    }

    @Test
    /**
     * addKilledSlimes() test case when amount is negative.
     */
    @DisplayName("addKilledSlimes() throws when amount is negative")
    void addKilledSlimesThrowsOnNegativeAmount() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.addKilledSlimes(-1));
    }

    @Test
    /**
     * addBrokenBoxes() test case when amount is negative.
     */
    @DisplayName("addBrokenBoxes() throws when amount is negative")
    void addBrokenBoxesThrowsOnNegativeAmount() {

        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.addBrokenBoxes(-1));
    }
}