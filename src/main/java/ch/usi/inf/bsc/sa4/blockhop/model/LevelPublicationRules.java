package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Collection;
import java.util.stream.IntStream;

/**
 * Publication rules for levels and their checkpoint completion attempts.
 */
/* default */ final class LevelPublicationRules {

    private LevelPublicationRules() {
    }

    /* default */ static boolean isPublishable(final boolean published, final boolean recompleteNeeded,
                                               final String thumbnailUrl, final String thumbnailPublicId) {
        return !published && !recompleteNeeded
                && !thumbnailUrl.isEmpty() && !thumbnailPublicId.isEmpty();
    }

    /* default */ static boolean canPublish(final boolean published, final boolean recompleteNeeded,
                                            final String thumbnailUrl, final String thumbnailPublicId,
                                            final Collection<CheckpointPosition> checkpoints,
                                            final Collection<Attempt> attempts) {
        return hasCompletedSpawnAttempt(attempts)
                && hasCompletedAllCheckpoints(checkpoints, attempts)
                && isPublishable(published, recompleteNeeded, thumbnailUrl, thumbnailPublicId);
    }

    private static boolean hasCompletedSpawnAttempt(final Collection<Attempt> attempts) {
        return attempts.stream()
                .filter(Attempt::isCompleted)
                .anyMatch(attempt -> attempt.getStartedFromCheckpoint() == null);
    }

    private static boolean hasCompletedAllCheckpoints(final Collection<CheckpointPosition> checkpoints,
                                                      final Collection<Attempt> attempts) {
        return IntStream.range(0, checkpoints.size())
                .allMatch(checkpointIndex -> hasCompletedCheckpointAttempt(attempts, checkpointIndex));
    }

    private static boolean hasCompletedCheckpointAttempt(final Collection<Attempt> attempts,
                                                        final int checkpointIndex) {
        return attempts.stream()
                .filter(Attempt::isCompleted)
                .anyMatch(attempt -> Integer.valueOf(checkpointIndex).equals(attempt.getStartedFromCheckpoint()));
    }
}
