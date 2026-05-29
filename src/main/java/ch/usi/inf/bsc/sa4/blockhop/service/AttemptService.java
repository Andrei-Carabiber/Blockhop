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


package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CompleteAttemptDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.stereotype.Service;
import org.jspecify.annotations.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;

/// Service for managing and manipulating attempts
/// provides functionalities to add, delete, update and retrieve attempts
/// @author  Thamid
///
@Service
public class AttemptService {

    /// repository for operations on attempts
    private final AttemptRepository attemptRepository;
    /// repository for operations on levels
    private final LevelRepository levelRepository;


    /// Constructs an AttemptService with the required dependencies.
    ///
    /// @param attemptRepository the repository for attempt data
    /// @param levelRepository the repository for level data
    public AttemptService(final AttemptRepository attemptRepository, final LevelRepository levelRepository) {
        this.attemptRepository = attemptRepository;
        this.levelRepository = levelRepository;
    }

    /// Creates a new in-progress attempt for a user on a specific level.
    /// The level must be published, unless the user is the creator of the level,
    /// in which case they may attempt their own unpublished level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new in-progress attempt for
    ///               the given user and level
    /// @param userId the id of the user starting the attempt
    /// @param level  the level being attempted
    /// @return the newly created and saved attempt
    /// @throws IllegalArgumentException if the level is not published
    ///                                  and the user is not the creator
    public Attempt startAttempt(final String userId, final Level level) {
        return startAttempt(userId, level, null);
    }

    /// Creates a new in-progress attempt for a user on a specific level.
    /// The level must be published, unless the user is the creator of the level,
    /// in which case they may attempt their own unpublished level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new in-progress attempt for
    ///               the given user and level
    /// @param userId the id of the user starting the attempt
    /// @param level  the level being attempted
    /// @param startedFromCheckpoint the checkpoint index from which the attempt started
    /// @return the newly created and saved attempt
    /// @throws IllegalArgumentException if the level is not published
    ///                                  and the user is not the creator
    public Attempt startAttempt(final String userId, final Level level, final @Nullable Integer startedFromCheckpoint) {
        if (!level.isPublished() && !userId.equals(level.getCreatorSwitchId())) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
        if (startedFromCheckpoint != null) {
            final int checkpointCount = level.getCheckpoints().size();
            if (startedFromCheckpoint < 0 || startedFromCheckpoint >= checkpointCount) {
                throw new IllegalArgumentException("Invalid checkpoint index: " + startedFromCheckpoint);
            }
        }
        final Attempt attempt = new Attempt(userId, level.getId(), LocalDateTime.now(ZoneOffset.UTC), startedFromCheckpoint);
        return attemptRepository.save(attempt);
    }

    /// Marks an attempt as completed and evaluates whether it
    /// satisfies the level's clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies the attempt with the given id,
    ///                and level's recompletion flag
    /// @spec.effects sets the attempt as completed, persists it,
    ///               and updates level's needsRecompletionBeforePublish flag
    ///               if the creator completed it successfully
    /// @param attemptId      the id of the attempt to complete
    /// @param level          the level associated with the attempt
    /// @param dto            the dto containing all information
    /// @return the updated attempt
    /// @throws NoSuchElementException   if the attempt is not found
    /// @throws IllegalArgumentException if the attempt does not belong to
    ///                                  the given level
    public Attempt completeAttempt(final String attemptId, final Level level, final CompleteAttemptDto dto) {
        final Attempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new NoSuchElementException("Attempt not found"));

        if (!attempt.getLevelId().equals(level.getId())) {
            throw new IllegalArgumentException("Attempt does not belong to this level");
        }

        attempt.addCollectedCoins(dto.coinsCollected());
        attempt.addKilledSnails(dto.snailsKilled());
        attempt.addKilledSlimes(dto.slimesKilled());
        attempt.addBrokenBoxes(dto.boxesBroken());
        attempt.complete(dto.endedAt(), dto.reachedEndGate());

        if (attempt.getUserId().equals(level.getCreatorSwitchId()) && isSuccessful(attempt, level)) {
            level.setNeedsRecompletionBeforePublish(false);
            levelRepository.save(level);
        }

        return attemptRepository.save(attempt);
    }

    /// Retrieves all attempts of a user on a specific level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all attempts by the given user on the given level
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @return a list of attempts by the user on the level
    ///
    public List<Attempt> getAttemptsForUserAndLevel(final String userId, final String levelId) {
        return attemptRepository.findAllByUserIdAndLevelId(userId, levelId);
    }

    /// Verifies whether the creator has successfully completed the current version
    /// of the level from scratch. This is determined by whether the level's
    /// needsRecompletionBeforePublish flag is false.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the creator has
    ///               completed the current version of the level
    /// @param level the level to check
    /// @return true if the creator has completed
    ///         the current version from scratch,
    ///         false otherwise
    public boolean hasCreatorCompletedLevelFromScratch(final Level level) {
        return !level.needsRecompletionBeforePublish();
    }

    /// Determines whether an attempt is successful by fetching the associated level
    /// from the repository. This avoids controllers orchestrating level lookups.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the attempt is completed
    ///               and satisfies the level's clear condition
    /// @param attempt the attempt to evaluate
    /// @return true if the attempt is completed and
    ///         matches the level's clear condition,
    ///         false otherwise
    /// @throws NoSuchElementException if the level associated
    ///                                with the attempt is not found
    public boolean isSuccessful(final Attempt attempt) {
        final Level level = levelRepository.findById(attempt.getLevelId())
                .orElseThrow(() -> new NoSuchElementException("Level not found"));
        return isSuccessful(attempt, level);
    }

    /// Determines whether an attempt is successful against a given level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the attempt is completed
    ///               and satisfies the level's clear condition
    /// @param attempt the attempt to evaluate
    /// @param level   the level the attempt belongs to
    /// @return true if the attempt is completed and matches
    ///         the level's clear condition, false otherwise
    public boolean isSuccessful(final Attempt attempt, final Level level) {
        return attempt.isCompleted() && matchesClearCondition(attempt, level.getClearCondition());
    }

    /// Checks whether the attempt satisfies the given clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the attempt satisfies the clear condition
    /// @param attempt        the attempt to check
    /// @param clearCondition the clear condition to match against
    /// @return true if the attempt matches the clear condition, false otherwise
    ///
    public boolean matchesClearCondition(final Attempt attempt, final ClearCondition clearCondition) {
        final ClearConditionType type = clearCondition.getType();
        final int targetValue = clearCondition.getValue();

        return switch (type) {
            case NONE -> true;
            case COLLECT_COINS -> attempt.getCoinsCollected() >= targetValue;
            case BREAK_BOXES -> attempt.getBoxesBroken() >= targetValue;
            case KILL_SNAILS -> attempt.getSnailsKilled() >= targetValue;
            case KILL_SLIMES -> attempt.getSlimesKilled() >= targetValue;
            case KILL_ENEMIES -> attempt.getSnailsKilled() + attempt.getSlimesKilled() >= targetValue;
        };
    }

    /// Validates that a user can attempt the given level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if the user cannot attempt the level
    /// @param userId the id of the user
    /// @param level  the level to validate
    /// @throws IllegalArgumentException if the level is not published and
    ///                                  the user is not the creator
    public void validateAttempt(final String userId, final Level level) {
        if (!level.isPublished() && !userId.equals(level.getCreatorSwitchId())) {
            throw new IllegalArgumentException("Cannot attempt an unpublished level");
        }
    }

    /// Retrieves the number of distinct levels played by a given user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the count of distinct levels played by the given user
    /// @param userId the id of the user
    /// @return the number of distinct levels played by the user, or 0 if none
    ///
    public int getLevelsPlayedByUserId(final String userId) {
        return attemptRepository.countDistinctLevelsByUserId(userId).orElse(0);
    }

    /// Retrieves the number of distinct levels completed by a given user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the count of distinct levels completed by the given user
    /// @param userId the id of the user
    /// @return the number of distinct levels completed by the user, or 0 if none
    ///
    public int getLevelsCompletedByUserId(final String userId) {
        return attemptRepository.countDistinctLevelsByUserIdAndCompletedTrue(userId).orElse(0);
    }



    /// Retrieves all attempts for a level by its creator.
    ///
    /// @param level the level
    /// @return list of attempts by the creator on the level
    public List<Attempt> getCreatorAttempts(final Level level) {
        return attemptRepository.findAllByUserIdAndLevelId(
                level.getCreatorSwitchId(), level.getId());
    }


    /// Deletes all attempts by a user on a level.
    ///
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    public void deleteAttemptsByUserAndLevel(final String userId, final String levelId) {
        attemptRepository.deleteByUserIdAndLevelId(userId, levelId);
    }




    /// Counts distinct players, completions and total attempts for a level
    /// since it was last published.
    ///
    /// @param level the level
    /// @return a record with players, completions and total attempts
    public LevelAttemptStats getStatsForLevel(final Level level) {
        final LocalDateTime startOfTime = level.getLastPublishedAt() != null
                ? level.getLastPublishedAt()
                : LocalDateTime.of(2000, 1, 1, 0, 0);
        final LocalDateTime endOfTime = LocalDateTime.now(ZoneOffset.UTC);

        final Integer players = attemptRepository.countDistinctPlayersByLevelInPeriod(
                level.getId(), startOfTime, endOfTime);
        final Integer completed = attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                level.getId(), startOfTime, endOfTime);
        final long total = attemptRepository.countAttemptsByLevelInPeriod(
                level.getId(), startOfTime, endOfTime);

        return new LevelAttemptStats(
                players != null ? players : 0,
                completed != null ? completed : 0,
                total);
    }

    public record LevelAttemptStats(int players, int completed, long totalAttempts) {}

    /// Returns whether the creator has completed all required paths
    /// (spawn + every checkpoint) for the given level.
    ///
    /// @param level the level to check
    /// @return true if all paths are completed
    public boolean isCreatorReadyToPublish(final Level level) {
        final List<Attempt> attempts = getCreatorAttempts(level);

        final boolean spawnComplete = attempts.stream()
                .filter(Attempt::isCompleted)
                .anyMatch(a -> a.getStartedFromCheckpoint() == null);

        boolean allCheckpointsComplete = true;
        if (spawnComplete) {
            final List<CheckpointPosition> checkpoints = level.getCheckpoints();
            for (int i = 0; i < checkpoints.size(); i++) {
                final int idx = i;
                final boolean cpDone = attempts.stream()
                        .filter(Attempt::isCompleted)
                        .anyMatch(a -> a.getStartedFromCheckpoint() != null
                                && a.getStartedFromCheckpoint().equals(idx));
                if (!cpDone) {
                    allCheckpointsComplete = false;
                    break;
                }
            }
        }
        return spawnComplete
                && allCheckpointsComplete;
    }







}