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

@DisplayName("In the Attempt class")
public class AttemptTest {

    private static final String VALID_USER_ID  = "user-123";
    private static final Long   VALID_LEVEL_ID = 3L;

    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);


    /* CONSTRUCTOR TESTS */

    @Test
    @DisplayName("convenience constructor works as expected with valid in-progress input")
    public void validConvenienceConstructorTest() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertEquals(VALID_USER_ID, attempt.getUserId());
        assertEquals(VALID_LEVEL_ID, attempt.getLevelId());
        assertEquals(START, attempt.getStartedAt());
        assertFalse(attempt.isCompleted());
        assertTrue(attempt.getEndedAt().isEmpty());
    }

    @Test
    @DisplayName("full constructor works as expected with valid completed input")
    public void validFullConstructorCompletedTest() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));

        assertEquals(VALID_USER_ID, attempt.getUserId());
        assertEquals(VALID_LEVEL_ID, attempt.getLevelId());
        assertEquals(START, attempt.getStartedAt());
        assertTrue(attempt.isCompleted());
        assertEquals(Optional.of(END), attempt.getEndedAt());
    }

    @Test
    @DisplayName("constructor accepts boundary value levelId = 1")
    public void boundaryLevelIdOne() {
        assertDoesNotThrow(() -> new Attempt(VALID_USER_ID, 1L, START));
    }

    @Test
    @DisplayName("constructor accepts endedAt one nanosecond after startedAt")
    public void boundaryEndedAtOneNanoAfterStart() {
        assertDoesNotThrow(() ->
            new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.plusNanos(1))));
    }

    public static Stream<Arguments> invalidConstructorInputProvider() {
        return Stream.of(
                Arguments.of("   ", 3L, "userId must not be blank"),
                Arguments.of("",   3L, "userId must not be blank"),
                Arguments.of(VALID_USER_ID, 0L,  "levelId must be > 0"),
                Arguments.of(VALID_USER_ID, -1L, "levelId must be > 0")
        );
    }

    @ParameterizedTest(name = "constructor throws when userId={0} levelId={1}: expects \"{2}\"")
    @MethodSource("invalidConstructorInputProvider")
    public void constructorThrowsOnInvalidInput(String userId, Long levelId, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Attempt(userId, levelId, START));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    @DisplayName("constructor throws when endedAt equals startedAt")
    public void throwsOnEndedAtEqualToStartedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START)));
    }

    @Test
    @DisplayName("constructor throws when endedAt is before startedAt")
    public void throwsOnEndedAtBeforeStartedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.minusSeconds(1))));
    }

    @Test
    @DisplayName("constructor throws when completed is true and endedAt is empty")
    public void throwsOnCompletedTrueWithEmptyEndedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.empty()));
    }

    @Test
    @DisplayName("constructor throws when completed is false and endedAt is present")
    public void throwsOnCompletedFalseWithPresentEndedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(VALID_USER_ID, VALID_LEVEL_ID, false, START, Optional.of(END)));
    }


    /* COMPLETE METHOD TESTS */

    @Test
    @DisplayName("complete() works as expected with a valid endedAt")
    public void completeValidEndedAt() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        attempt.complete(END);

        assertTrue(attempt.isCompleted());
        assertEquals(Optional.of(END), attempt.getEndedAt());
    }

    @Test
    @DisplayName("complete() accepts endedAt one nanosecond after startedAt")
    public void completeBoundaryOneNanoAfterStart() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertDoesNotThrow(() -> attempt.complete(START.plusNanos(1)));
        assertTrue(attempt.isCompleted());
    }

    @Test
    @DisplayName("complete() throws when endedAt equals startedAt and does not modify state")
    public void completeThrowsOnEndedAtEqualToStartedAt() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.complete(START));

        assertFalse(attempt.isCompleted());
        assertTrue(attempt.getEndedAt().isEmpty());
    }

    @Test
    @DisplayName("complete() throws when endedAt is before startedAt and does not modify state")
    public void completeThrowsOnEndedAtBeforeStartedAt() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class, () -> attempt.complete(START.minusMinutes(1)));

        assertFalse(attempt.isCompleted());
        assertTrue(attempt.getEndedAt().isEmpty());
    }


    /* UTILITY METHOD TESTS */

    @Test
    @DisplayName("toString() contains key fields for an in-progress attempt")
    public void toStringInProgress() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        String result = attempt.toString();

        assertTrue(result.contains(VALID_USER_ID));
        assertTrue(result.contains(VALID_LEVEL_ID.toString()));
        assertTrue(result.contains(START.toString()));
        assertTrue(result.contains("in progress"));
    }

    @Test
    @DisplayName("toString() contains completed and endedAt for a completed attempt")
    public void toStringCompleted() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));

        String result = attempt.toString();

        assertTrue(result.contains("completed"));
        assertTrue(result.contains(END.toString()));
    }

    public static Stream<Arguments> equalsProvider() {
        Attempt base = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt same = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt diff = new Attempt(VALID_USER_ID, 99L, START);

        return Stream.of(
                Arguments.of(base, base,              true,  "same object"),
                Arguments.of(base, same,              true,  "two in-progress attempts with same fields"),
                Arguments.of(base, diff,              false, "attempts with different levelIds"),
                Arguments.of(base, null,              false, "attempt compared to null"),
                Arguments.of(base, "not an Attempt",  false, "attempt compared to a different type")
        );
    }

    @ParameterizedTest(name = "equals() should return {2} for {3}")
    @MethodSource("equalsProvider")
    public void testEquals(Attempt attempt, Object other, boolean expected, String description) {
        assertEquals(expected, attempt.equals(other));
    }

    @Test
    @DisplayName("hashCode() is consistent if the object does not change")
    public void consistentHashCode() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        assertEquals(attempt.hashCode(), attempt.hashCode());
    }

    @Test
    @DisplayName("hashCode() is the same for two attempts with the same fields")
    public void sameHashCodeForEqualAttempts() {
        Attempt attempt = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);
        Attempt other  = new Attempt(VALID_USER_ID, VALID_LEVEL_ID, START);

        if (attempt.equals(other)) {
            assertEquals(attempt.hashCode(), other.hashCode());
        }
    }
}