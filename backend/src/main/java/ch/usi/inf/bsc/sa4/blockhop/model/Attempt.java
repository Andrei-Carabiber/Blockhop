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

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

/// Represents a player's attempt at completing a level.
@Document("attempts")
public final class Attempt {

    /// The unique identifier of this attempt.
    @Id
    @MongoId(FieldType.STRING)
    private final @Nullable String id;

    /// The id of the user making the attempt.
    private final String userId;

    /// The id of the level being attempted.
    private final String levelId;

    /// Whether the attempt has been completed.
    private boolean completed;

    /// The time the attempt started.
    private final LocalDateTime startedAt;

    /// The time the attempt ended, or null if still in progress.
    private @Nullable LocalDateTime endedAt;

    /// The number of coins collected during this attempt.
    private int coinsCollected;

    /// The number of snails killed during this attempt.
    private int snailsKilled;

    /// The number of slimes killed during this attempt.
    private int slimesKilled;

    /// The number of boxes broken during this attempt.
    private int boxesBroken;

    /// The checkpoint index from which the attempt started, or null if from spawn.
    /// Checkpoint indices are 0-based.
    private final @Nullable Integer startedFromCheckpoint;


    /* CONSTRUCTORS */

    /// Creates a new Attempt with all fields, including an optional end time.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new attempt with the provided fields
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must not be blank
    /// @param completed whether the attempt has been completed
    /// @param startedAt the time the attempt started
    /// @param endedAt   an Optional containing the end time, or empty
    /// @param startedFromCheckpoint the checkpoint index from which the attempt started
    /// @throws IllegalArgumentException if userId or levelId is blank,
    ///     if endedAt is present and not strictly after startedAt,
    ///     if completed is true and endedAt is empty,
    ///     if completed is false and endedAt is present
    /// 
    public Attempt(final String userId, final String levelId, final boolean completed,
                   final LocalDateTime startedAt, final Optional<LocalDateTime> endedAt, final @Nullable Integer startedFromCheckpoint) {
        this.id = null;
        this.userId = validateUserId(userId);
        this.levelId = validateLevelId(levelId);
        this.startedAt = startedAt;
        this.endedAt = validateEndedAt(endedAt, startedAt).orElse(null);
        this.completed = validateCompleted(completed, endedAt);
        this.coinsCollected = 0;
        this.snailsKilled = 0;
        this.slimesKilled = 0;
        this.boxesBroken = 0;
        this.startedFromCheckpoint = startedFromCheckpoint;
    }

    /// Creates a new Attempt from persisted data (used to rebuild from MongoDB).
    /// 
    /// @param id             the id of the attempt
    /// @param userId         the id of the user making the attempt
    /// @param levelId        the id of the level being attempted
    /// @param completed      whether the attempt has been completed
    /// @param startedAt      the time the attempt started
    /// @param endedAt        the end time, or null if still in progress
    /// @param coinsCollected the number of coins collected
    /// @param snailsKilled   the number of snails killed
    /// @param slimesKilled   the number of slimes killed
    /// @param boxesBroken    the number of boxes broken
    /// @param startedFromCheckpoint the checkpoint index 
    /// from which the attempt started, or null if from spawn
    /// 
    @PersistenceCreator
    private Attempt(final String id, final String userId, final String levelId, final boolean completed,
                    final LocalDateTime startedAt, final @Nullable LocalDateTime endedAt,
                    final int coinsCollected, final int snailsKilled,
                    final int slimesKilled, final int boxesBroken, final @Nullable Integer startedFromCheckpoint) {
        this.id = id;
        this.userId = userId;
        this.levelId = levelId;
        this.completed = completed;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.coinsCollected = coinsCollected;
        this.snailsKilled = snailsKilled;
        this.slimesKilled = slimesKilled;
        this.boxesBroken = boxesBroken;
        this.startedFromCheckpoint = startedFromCheckpoint;
    }

    /// Creates a new in-progress Attempt with no end time.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new attempt with completed=false and no endedAt
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must not be blank
    /// @param startedAt the time the attempt started
    /// @throws IllegalArgumentException if userId, levelId is blank
    /// 
    public Attempt(final String userId, final String levelId, final LocalDateTime startedAt, final @Nullable Integer startedFromCheckpoint) {
        this(userId, levelId, false, startedAt, Optional.empty(), startedFromCheckpoint);
    }


    /* MUTATORS */

    /// Finalises this attempt at the given end time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects sets endedAt to the given time; sets completed to reachedEndGate
    ///               (so death finalises the attempt but leaves completed=false).
    /// @param endedAt        the end time, must be strictly after startedAt
    /// @param reachedEndGate whether the user reached the end gate
    /// @throws IllegalArgumentException if endedAt is not strictly after startedAt
    ///
    public void complete(final LocalDateTime endedAt, final boolean reachedEndGate) {
        if (!endedAt.isAfter(this.startedAt)) {
            throw new IllegalArgumentException("endedAt must be strictly after startedAt");
        }
        this.endedAt = endedAt;
        this.completed = reachedEndGate;
    }

    /// Adds a given amount to the number of coins collected in this attempt.
    /// 
    /// @spec.requires amount >= 0
    /// @spec.modifies this
    /// @spec.effects increases coinsCollected by the given amount
    /// @param amount the number of coins to add
    /// @throws IllegalArgumentException if amount is negative
    /// 
    public void addCollectedCoins(final int amount) {
        validateAmount(amount);
        this.coinsCollected += amount;
    }

    /// Adds a given amount to the number of snails killed in this attempt.
    /// 
    /// @spec.requires amount >= 0
    /// @spec.modifies this
    /// @spec.effects increases snailsKilled by the given amount
    /// @param amount the number of snails to add
    /// @throws IllegalArgumentException if amount is negative
    /// 
    public void addKilledSnails(final int amount) {
        validateAmount(amount);
        this.snailsKilled += amount;
    }

    /// Adds a given amount to the number of slimes killed in this attempt.
    /// 
    /// @spec.requires amount >= 0
    /// @spec.modifies this
    /// @spec.effects increases slimesKilled by the given amount
    /// @param amount the number of slimes to add
    /// @throws IllegalArgumentException if amount is negative
    /// 
    public void addKilledSlimes(final int amount) {
        validateAmount(amount);
        this.slimesKilled += amount;
    }

    /// Adds a given amount to the number of boxes broken in this attempt.
    /// 
    /// @spec.requires amount >= 0
    /// @spec.modifies this
    /// @spec.effects increases boxesBroken by the given amount
    /// @param amount the number of boxes to add
    /// @throws IllegalArgumentException if amount is negative
    /// 
    public void addBrokenBoxes(final int amount) {
        validateAmount(amount);
        this.boxesBroken += amount;
    }


    /* OBSERVERS */

    /// Returns the id of this attempt.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the id of this attempt
    /// @return the attempt id, or null if not yet persisted
    /// 
    public @Nullable String getId() {
        return id;
    }

    /// Returns the userId associated with this attempt.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the userId of this attempt
    /// @return the user id
    /// 
    public String getUserId() {
        return userId;
    }

    /// Returns the levelId associated with this attempt.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the levelId of this attempt
    /// @return the level id
    /// 
    public String getLevelId() {
        return levelId;
    }

    /// Returns whether this attempt has been completed.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the completion status of this attempt
    /// @return true if the attempt is completed, false otherwise
    /// 
    public boolean isCompleted() {
        return completed;
    }

    /// Returns the time this attempt was started.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the start time of this attempt
    /// @return the startedAt LocalDateTime
    /// 
    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    /// Returns the end time, or empty if still in progress.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the end time of this attempt, if present
    /// @return an Optional containing the end time, or empty if in progress
    /// 
    public Optional<LocalDateTime> getEndedAt() {
        return Optional.ofNullable(endedAt);
    }

    /// Returns the number of coins collected by the player.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the number of coins collected by the player
    /// @return the number of collected coins
    /// 
    public int getCoinsCollected() {
        return coinsCollected;
    }

    /// Returns the number of snails killed by the player.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the number of snails killed by the player
    /// @return the number of killed snails
    /// 
    public int getSnailsKilled() {
        return snailsKilled;
    }

    /// Returns the number of slimes killed by the player.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the number of slimes killed by the player
    /// @return the number of killed slimes
    /// 
    public int getSlimesKilled() {
        return slimesKilled;
    }

    /// Returns the number of boxes broken by the player.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the number of boxes broken by the player
    /// @return the number of broken boxes
    /// 
    public int getBoxesBroken() {
        return boxesBroken;
    }

    /// Returns the checkpoint index from which this attempt started.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies nothing.
    /// @spec.effects nothing.
    /// @return the checkpoint index, or null if started from spawn.
    /// 
    public @Nullable Integer getStartedFromCheckpoint() {
        return startedFromCheckpoint;
    }


    /* OVERRIDDEN METHODS */

    /// Returns a string representation of this Attempt.
    /// 
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of this attempt
    /// @return a string with id, userId, levelId, startedAt, status and counters
    /// 
    @Override
    public String toString() {
        final String status = completed
                ? "completed at " + endedAt
                : "in progress";

        return "Attempt{id=" + id
                + ", userId=" + userId
                + ", levelId=" + levelId
                + ", startedAt=" + startedAt
                + ", coinsCollected=" + coinsCollected
                + ", snailsKilled=" + snailsKilled
                + ", slimesKilled=" + slimesKilled
                + ", boxesBroken=" + boxesBroken
                + ", startedFromCheckpoint=" + startedFromCheckpoint
                + ", status=" + status + "}";
    }

    /// Compares this Attempt with another object for equality.
    @Override
    public boolean equals(final Object o) {
        final boolean result;
        if (this == o) {
            result = true;
        } else if (o instanceof Attempt other) {
            if (id != null && other.id != null) {
                result = Objects.equals(id, other.id);
            } else {
                result = Objects.equals(id, other.id)
                        && Objects.equals(userId, other.userId)
                        && Objects.equals(levelId, other.levelId)
                        && completed == other.completed
                        && Objects.equals(startedAt, other.startedAt)
                        && Objects.equals(endedAt, other.endedAt)
                        && coinsCollected == other.coinsCollected
                        && snailsKilled == other.snailsKilled
                        && slimesKilled == other.slimesKilled
                        && boxesBroken == other.boxesBroken
                        && Objects.equals(startedFromCheckpoint, other.startedFromCheckpoint);
            }
        } else {
            result = false;
        }
        return result;
    }

    /// Returns a hash code consistent with equals().
    @Override
    public int hashCode() {
        return id != null
                ? Objects.hash(id)
                : Objects.hash(userId, levelId, completed, startedAt, endedAt,
                coinsCollected, snailsKilled, slimesKilled, boxesBroken, startedFromCheckpoint);
    }


    /* VALIDATORS */

    private static String validateUserId(final String userId) {
        if (userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be blank");
        }
        return userId;
    }

    private static String validateLevelId(final String levelId) {
        if (levelId.isBlank()) {
            throw new IllegalArgumentException("levelId must not be blank");
        }
        return levelId;
    }

    private static Optional<LocalDateTime> validateEndedAt(
            final Optional<LocalDateTime> endedAt, final LocalDateTime startedAt) {
        if (endedAt.isPresent() && !endedAt.get().isAfter(startedAt)) {
            throw new IllegalArgumentException("endedAt must be strictly after startedAt");
        }
        return endedAt;
    }

    private static boolean validateCompleted(
            final boolean completed, final Optional<LocalDateTime> endedAt) {
        if (completed && endedAt.isEmpty()) {
            throw new IllegalArgumentException("endedAt must be present if completed is true");
        }
        if (!completed && endedAt.isPresent()) {
            throw new IllegalArgumentException("endedAt must be empty if completed is false");
        }
        return completed;
    }

    private static void validateAmount(final int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be a positive value or zero");
        }
    }
}
