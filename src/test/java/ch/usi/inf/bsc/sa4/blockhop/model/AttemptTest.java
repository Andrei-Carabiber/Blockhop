package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the Attempt class")
class AttemptTest {

    private static final Long VALID_ID       = 1L;
    private static final Long VALID_USER_ID  = 2L;
    private static final Long VALID_LEVEL_ID = 3L;

    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    @Nested
    @DisplayName("the constructor")
    class ConstructorTest {

        @Test
        @DisplayName("works as expected with valid in-progress input")
        void validConvenienceConstructorTest() {
            Attempt attempt = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, START);

            assertEquals(VALID_ID, attempt.getId());
            assertEquals(VALID_USER_ID, attempt.getUserId());
            assertEquals(VALID_LEVEL_ID, attempt.getLevelId());
            assertEquals(START, attempt.getStartedAt());
            assertFalse(attempt.isCompleted());
            assertTrue(attempt.getEndedAt().isEmpty());
        }

        @Test
        @DisplayName("works as expected with valid completed input")
        void validFullConstructorCompletedTest() {
            Attempt attempt = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));

            assertEquals(VALID_ID, attempt.getId());
            assertEquals(VALID_USER_ID, attempt.getUserId());
            assertEquals(VALID_LEVEL_ID, attempt.getLevelId());
            assertEquals(START, attempt.getStartedAt());
            assertTrue(attempt.isCompleted());
            assertEquals(Optional.of(END), attempt.getEndedAt());
        }

        @Test
        @DisplayName("accepts boundary value id = 1")
        void boundaryIdOne() {
            assertDoesNotThrow(() -> new Attempt(1L, VALID_USER_ID, VALID_LEVEL_ID, START));
        }

        @Test
        @DisplayName("accepts boundary value userId = 1")
        void boundaryUserIdOne() {
            assertDoesNotThrow(() -> new Attempt(VALID_ID, 1L, VALID_LEVEL_ID, START));
        }

        @Test
        @DisplayName("accepts boundary value levelId = 1")
        void boundaryLevelIdOne() {
            assertDoesNotThrow(() -> new Attempt(VALID_ID, VALID_USER_ID, 1L, START));
        }

        @Test
        @DisplayName("accepts endedAt one nanosecond after startedAt")
        void boundaryEndedAtOneNanoAfterStart() {
            assertDoesNotThrow(() ->
                new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.plusNanos(1))));
        }

        @Test
        @DisplayName("throws when id is zero")
        void throwsOnIdZero() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(0L, VALID_USER_ID, VALID_LEVEL_ID, START));

            assertEquals("id must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when id is negative")
        void throwsOnIdNegative() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(-1L, VALID_USER_ID, VALID_LEVEL_ID, START));

            assertEquals("id must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when userId is zero")
        void throwsOnUserIdZero() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, 0L, VALID_LEVEL_ID, START));

            assertEquals("userId must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when userId is negative")
        void throwsOnUserIdNegative() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, -1L, VALID_LEVEL_ID, START));

            assertEquals("userId must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when levelId is zero")
        void throwsOnLevelIdZero() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, VALID_USER_ID, 0L, START));

            assertEquals("levelId must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when levelId is negative")
        void throwsOnLevelIdNegative() {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, VALID_USER_ID, -1L, START));

            assertEquals("levelId must be > 0", exception.getMessage());
        }

        @Test
        @DisplayName("throws when endedAt equals startedAt")
        void throwsOnEndedAtEqualToStartedAt() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START)));
        }

        @Test
        @DisplayName("throws when endedAt is before startedAt")
        void throwsOnEndedAtBeforeStartedAt() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(START.minusSeconds(1))));
        }

        @Test
        @DisplayName("throws when completed is true and endedAt is empty")
        void throwsOnCompletedTrueWithEmptyEndedAt() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.empty()));
        }
    }

    @Nested
    @DisplayName("the complete method")
    class CompleteTest {

        Attempt attempt;

        @BeforeEach
        void setUp() {
            attempt = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, START);
        }

        @Test
        @DisplayName("works as expected with a valid endedAt")
        void completeValidEndedAt() {
            attempt.complete(END);

            assertTrue(attempt.isCompleted());
            assertEquals(Optional.of(END), attempt.getEndedAt());
        }

        @Test
        @DisplayName("accepts endedAt one nanosecond after startedAt")
        void completeBoundaryOneNanoAfterStart() {
            assertDoesNotThrow(() -> attempt.complete(START.plusNanos(1)));
            assertTrue(attempt.isCompleted());
        }

        @Test
        @DisplayName("throws when endedAt equals startedAt")
        void throwsOnEndedAtEqualToStartedAt() {
            assertThrows(IllegalArgumentException.class, () -> attempt.complete(START));

            assertFalse(attempt.isCompleted());
            assertTrue(attempt.getEndedAt().isEmpty());
        }

        @Test
        @DisplayName("throws when endedAt is before startedAt")
        void throwsOnEndedAtBeforeStartedAt() {
            assertThrows(IllegalArgumentException.class, () -> attempt.complete(START.minusMinutes(1)));

            assertFalse(attempt.isCompleted());
            assertTrue(attempt.getEndedAt().isEmpty());
        }
    }

    @Nested
    @DisplayName("utility functions")
    class UtilityTest {

        Attempt attempt;

        @BeforeEach
        void setUp() {
            attempt = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, START);
        }

        @Test
        @DisplayName("toString contains key fields for an in-progress attempt")
        void toStringInProgress() {
            String result = attempt.toString();

            assertTrue(result.contains(VALID_ID.toString()));
            assertTrue(result.contains(VALID_USER_ID.toString()));
            assertTrue(result.contains(VALID_LEVEL_ID.toString()));
            assertTrue(result.contains(START.toString()));
            assertTrue(result.contains("in progress"));
        }

        @Test
        @DisplayName("toString contains completed and endedAt for a completed attempt")
        void toStringCompleted() {
            Attempt completed = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, true, START, Optional.of(END));
            String result = completed.toString();

            assertTrue(result.contains("completed"));
            assertTrue(result.contains(END.toString()));
        }

        @Test
        @DisplayName("equals returns true for the same object")
        void equalsReturnsTrueForSameObject() {
            assertEquals(attempt, attempt);
        }

        @Test
        @DisplayName("equals returns true for attempts with the same id")
        void equalsReturnsTrueForSameId() {
            Attempt other = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, START);

            assertEquals(attempt, other);
            assertEquals(other, attempt);
        }

        @Test
        @DisplayName("equals returns false for attempts with different ids")
        void equalsReturnsFalseForDifferentId() {
            Attempt other = new Attempt(99L, VALID_USER_ID, VALID_LEVEL_ID, START);

            assertNotEquals(attempt, other);
        }

        @Test
        @DisplayName("equals returns false when comparing to null")
        void equalsReturnsFalseForNull() {
            assertNotEquals(null, attempt);
        }

        @Test
        @DisplayName("equals returns false when comparing to a different type")
        void equalsReturnsFalseForDifferentType() {
            assertNotEquals("not an Attempt", attempt);
        }

        @Test
        @DisplayName("hashCode is consistent if the object does not change")
        void consistentHashCode() {
            int initialHash = attempt.hashCode();

            assertEquals(initialHash, attempt.hashCode());
        }

        @Test
        @DisplayName("hashCode is the same for two attempts with the same id")
        void sameHashCodeForEqualAttempts() {
            Attempt other = new Attempt(VALID_ID, VALID_USER_ID, VALID_LEVEL_ID, START);

            if (attempt.equals(other)) {
                assertEquals(attempt.hashCode(), other.hashCode());
            }
        }

        @Test
        @DisplayName("hashCode is different for two attempts with different ids")
        void differentHashCodeForDifferentAttempts() {
            Attempt other = new Attempt(99L, VALID_USER_ID, VALID_LEVEL_ID, START);

            assertNotEquals(attempt.hashCode(), other.hashCode());
        }
    }
}