package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

public class Attempt {

    private final Long id;
    private final String userId;
    private final Long levelId;
    private boolean completed;
    private final LocalDateTime startedAt;

    private Optional<LocalDateTime> endedAt;

    /// Creates a new Attempt with all fields, including an optional end time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new attempt with the provided fields
    /// @param id        the unique identifier for this attempt, must be > 0
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must be > 0
    /// @param completed whether the attempt has been completed; if true, endedAt must be present
    /// @param startedAt the time the attempt started
    /// @param endedAt   an Optional containing the end time, or Optional.empty()
    /// @throws IllegalArgumentException if id or levelId are <= 0,
    ///                                  if userId is blank,
    ///                                  if endedAt is present and not strictly after startedAt,
    ///                                  or if completed is true and endedAt is empty
    ///
    public Attempt(Long id, String userId, Long levelId, boolean completed,
                   LocalDateTime startedAt, Optional<LocalDateTime> endedAt) {
        this.id = validateId(id);
        this.userId = validateUserId(userId);
        this.levelId = validateLevelId(levelId);
        this.startedAt = startedAt;
        this.endedAt = validateEndedAt(endedAt, startedAt);
        this.completed = validateCompleted(completed, endedAt);
    }

    /// Creates a new in-progress Attempt with no end time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new in-progress attempt with completed=false and no endedAt
    /// @param id        the unique identifier for this attempt, must be > 0
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must be > 0
    /// @param startedAt the time the attempt started
    /// @throws IllegalArgumentException if id or levelId are <= 0, or if userId is blank
    ///
    public Attempt(Long id, String userId, Long levelId, LocalDateTime startedAt) {
        this(id, userId, levelId, false, startedAt, Optional.empty());
    }

    /// Marks this attempt as completed at the given end time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects sets this.completed to true and this.endedAt to Optional.of(endedAt)
    /// @param endedAt the time the attempt was completed, must be strictly after startedAt
    /// @throws IllegalArgumentException if endedAt is not strictly after startedAt
    ///
    public void complete(LocalDateTime endedAt) {
        if (!endedAt.isAfter(this.startedAt)) {
            throw new IllegalArgumentException("endedAt must be strictly after startedAt");
        }
        this.endedAt = Optional.of(endedAt);
        this.completed = true;
    }

    /// Returns the id of this attempt.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the id of this attempt
    /// @return the attempt id
    ///
    public Long getId() {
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
    public Long getLevelId() {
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

    /// Returns an Optional containing the end time, or Optional.empty() if still in progress.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the end time of this attempt, if present
    /// @return an Optional<LocalDateTime>
    ///
    public Optional<LocalDateTime> getEndedAt() {
        return endedAt;
    }

    /// Returns a string representation of this Attempt.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of this attempt
    /// @return a string containing the attempt id, userId, levelId, startedAt, and status
    ///
    @Override
    public String toString() {
        String status = completed
                ? "completed at " + endedAt.get()
                : "in progress";
        return "Attempt{id=" + id
                + ", userId=" + userId
                + ", levelId=" + levelId
                + ", startedAt=" + startedAt
                + ", " + status + "}";
    }

    /// Compares this Attempt with another object for equality.
    /// Two Attempts are equal if and only if they have the same id.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the given object is an Attempt with the same id
    /// @param o the object to compare with
    /// @return true if the objects represent the same attempt
    ///
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Attempt other)) return false;
        return id.equals(other.id);
    }

    /// Returns a hash code based on the attempt id.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects computes the hash code based on the id
    /// @return the hash code of this attempt
    ///
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /// Validates an attempt id.
    ///
    /// @param id the id to validate
    /// @return the same id if valid
    /// @throws IllegalArgumentException if id is <= 0
    ///
    private static Long validateId(Long id) {
        if (id <= 0) throw new IllegalArgumentException("id must be > 0");
        return id;
    }

    /// Validates a user id.
    ///
    /// @param userId the userId to validate
    /// @return the same userId if valid
    /// @throws IllegalArgumentException if userId is blank
    ///
    private static String validateUserId(String userId) {
        if (userId.isBlank()) throw new IllegalArgumentException("userId must not be blank");
        return userId;
    }

    /// Validates a level id.
    ///
    /// @param levelId the levelId to validate
    /// @return the same levelId if valid
    /// @throws IllegalArgumentException if levelId is <= 0
    ///
    private static Long validateLevelId(Long levelId) {
        if (levelId <= 0) throw new IllegalArgumentException("levelId must be > 0");
        return levelId;
    }

    /// Validates an endedAt value against the startedAt time.
    ///
    /// @param endedAt   the Optional end time to validate
    /// @param startedAt the start time to compare against
    /// @return the same endedAt if valid
    /// @throws IllegalArgumentException if endedAt is present and not strictly after startedAt
    ///
    private static Optional<LocalDateTime> validateEndedAt(Optional<LocalDateTime> endedAt, LocalDateTime startedAt) {
        if (endedAt.isPresent() && !endedAt.get().isAfter(startedAt)) {
            throw new IllegalArgumentException("endedAt must be strictly after startedAt");
        }
        return endedAt;
    }

    /// Validates the completed flag against the endedAt value.
    ///
    /// @param completed whether the attempt is completed
    /// @param endedAt   the Optional end time
    /// @return the same completed value if valid
    /// @throws IllegalArgumentException if completed is true and endedAt is empty
    ///
    private static boolean validateCompleted(boolean completed, Optional<LocalDateTime> endedAt) {
        if (completed && endedAt.isEmpty()) {
            throw new IllegalArgumentException("endedAt must be present if completed is true");
        }
        if (!completed && endedAt.isPresent()) {
            throw new IllegalArgumentException("endedAt must be empty if completed is false");
        }
        return completed;
    }
}