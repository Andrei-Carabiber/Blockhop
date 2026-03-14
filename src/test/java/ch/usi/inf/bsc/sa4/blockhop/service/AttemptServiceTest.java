package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the AttemptService class")
public class AttemptServiceTest {

    private static final String USER_ID  = "user-123";
    private static final Long   LEVEL_ID = 1L;

    private static final LocalDateTime START = LocalDateTime.of(2024, 1, 1, 10, 0, 0);
    private static final LocalDateTime END   = LocalDateTime.of(2024, 1, 1, 11, 0, 0);

    private AttemptService attemptService;
    private Level publishedLevel;
    private Level unpublishedLevel;

    @BeforeEach
    public void setUp() {
        AttemptRepository attemptRepository = Mockito.mock(AttemptRepository.class);
        attemptService = new AttemptService(attemptRepository);

        // Level constructor: (String title, String creatorSwitchId, String description,
        //                     WorldLayer, ObjectLayer, ClearCondition)
        // Level sets id = "" by default (assigned by MongoDB later)
        publishedLevel = new Level("Test Level", USER_ID, "A test level",
                new WorldLayer(), new ObjectLayer(), new ClearCondition());
        publishedLevel.setPublished(true);

        unpublishedLevel = new Level("Unpublished Level", USER_ID, "Not published",
                new WorldLayer(), new ObjectLayer(), new ClearCondition());
        // published defaults to false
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
        publishedLevel.setClearCondition(clearCondition);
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
    @DisplayName("validateAttempt() throws when the level is not published")
    public void testValidateAttemptUnpublished() {
        Attempt attempt = new Attempt(USER_ID, LEVEL_ID, START);

        assertThrows(IllegalArgumentException.class,
                () -> attemptService.validateAttempt(attempt, unpublishedLevel));
    }

    @Test
    @DisplayName("validateAttempt() throws when levelId does not match level id")
    public void testValidateAttemptWrongLevelId() {
        Attempt attempt = new Attempt(USER_ID, 99L, START);

        assertThrows(IllegalArgumentException.class,
                () -> attemptService.validateAttempt(attempt, publishedLevel));
    }
}