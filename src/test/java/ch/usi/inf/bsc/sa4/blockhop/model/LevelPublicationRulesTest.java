package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/// Tests for level publication rule helpers.
@DisplayName("Level publication rules")
class LevelPublicationRulesTest { /* default */

    /// A sample thumbnail URL.
    private static final String THUMBNAIL_URL = "https://example.com/level.png";

    /// A sample thumbnail public ID.
    private static final String THUMBNAIL_PUBLIC_ID = "levels/example";

    /// A sample user id.
    private static final String USER_ID = "user-1";

    /// A sample level id.
    private static final String LEVEL_ID = "level-1";

    /// The attempt start time used by these tests.
    private static final LocalDateTime STARTED_AT = LocalDateTime.of(2026, 5, 14, 10, 0);

    /// The attempt end time used by these tests.
    private static final LocalDateTime ENDED_AT = STARTED_AT.plusMinutes(1);

    @Test
    @DisplayName("returns true when only the spawn attempt is required and completed")
    /* default */ void returnsTrueForSpawnOnlyLevelCompletion() {
        final boolean canPublish = LevelPublicationRules.canPublish(
                false,
                false,
                THUMBNAIL_URL,
                THUMBNAIL_PUBLIC_ID,
                List.of(),
                List.of(completedSpawnAttempt()));

        Assertions.assertTrue(canPublish);
    }

    /// Tests basic flags and thumbnail data needed before publication.
    @Nested
    @DisplayName("when checking basic publishability")
    class BasicPublishability { /* default */

        @Test
        @DisplayName("returns true when the level is ready and has a thumbnail")
        /* default */ void returnsTrueForReadyLevelWithThumbnail() {
            Assertions.assertTrue(LevelPublicationRules.isPublishable(
                    false,
                    false,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID));
        }

        @Test
        @DisplayName("returns false when the level is already published")
        /* default */ void returnsFalseForPublishedLevel() {
            Assertions.assertFalse(LevelPublicationRules.isPublishable(
                    true,
                    false,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID));
        }

        @Test
        @DisplayName("returns false when recompletion is still needed")
        /* default */ void returnsFalseWhenRecompletionIsNeeded() {
            Assertions.assertFalse(LevelPublicationRules.isPublishable(
                    false,
                    true,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID));
        }

        @Test
        @DisplayName("returns false when the thumbnail data is missing")
        /* default */ void returnsFalseWhenThumbnailDataIsMissing() {
            Assertions.assertAll(
                    () -> Assertions.assertFalse(LevelPublicationRules.isPublishable(
                            false,
                            false,
                            "",
                            THUMBNAIL_PUBLIC_ID)),
                    () -> Assertions.assertFalse(LevelPublicationRules.isPublishable(
                            false,
                            false,
                            THUMBNAIL_URL,
                            "")));
        }
    }

    /// Tests the completion attempts required before publication.
    @Nested
    @DisplayName("when checking attempt completion")
    class AttemptCompletion { /* default */

        @Test
        @DisplayName("returns true when spawn and every checkpoint were completed")
        /* default */ void returnsTrueWhenSpawnAndCheckpointsWereCompleted() {
            final List<CheckpointPosition> checkpoints = List.of(
                    new CheckpointPosition(1, 1),
                    new CheckpointPosition(2, 2));

            final boolean canPublish = LevelPublicationRules.canPublish(
                    false,
                    false,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID,
                    checkpoints,
                    List.of(
                            completedSpawnAttempt(),
                            completedCheckpointAttempt(0),
                            completedCheckpointAttempt(1)));

            Assertions.assertTrue(canPublish);
        }

        @Test
        @DisplayName("returns false when the spawn completion is missing")
        /* default */ void returnsFalseWhenSpawnCompletionIsMissing() {
            final boolean canPublish = LevelPublicationRules.canPublish(
                    false,
                    false,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID,
                    List.of(new CheckpointPosition(1, 1)),
                    List.of(completedCheckpointAttempt(0)));

            Assertions.assertFalse(canPublish);
        }

        @Test
        @DisplayName("returns false when one checkpoint completion is missing")
        /* default */ void returnsFalseWhenCheckpointCompletionIsMissing() {
            final List<CheckpointPosition> checkpoints = List.of(
                    new CheckpointPosition(1, 1),
                    new CheckpointPosition(2, 2));

            final boolean canPublish = LevelPublicationRules.canPublish(
                    false,
                    false,
                    THUMBNAIL_URL,
                    THUMBNAIL_PUBLIC_ID,
                    checkpoints,
                    List.of(completedSpawnAttempt(), completedCheckpointAttempt(0)));

            Assertions.assertFalse(canPublish);
        }
    }

    private static Attempt completedSpawnAttempt() {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, STARTED_AT, null);
        attempt.complete(ENDED_AT, true);
        return attempt;
    }

    private static Attempt completedCheckpointAttempt(final int startedFromCheckpoint) {
        final Attempt attempt = new Attempt(USER_ID, LEVEL_ID, STARTED_AT, startedFromCheckpoint);
        attempt.complete(ENDED_AT, true);
        return attempt;
    }
}
