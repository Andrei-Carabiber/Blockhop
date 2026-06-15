/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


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
