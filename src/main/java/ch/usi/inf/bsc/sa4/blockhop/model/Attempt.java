package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("attempts")
public class Attempt {

    @Id
    private final @Nullable String id;
    private final String userId;
    private final String levelId;
    private boolean completed;
    private final LocalDateTime startedAt;
    private Optional<LocalDateTime> endedAt;


    /* CONSTRUCTORS */

    /// Creates a new Attempt with all fields, including an optional end time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new attempt with the provided fields
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must not be blank
    /// @param completed whether the attempt has been completed; if true, endedAt must be present
    /// @param startedAt the time the attempt started
    /// @param endedAt   an Optional containing the end time, or Optional.empty()
    /// @throws IllegalArgumentException if userId is blank,
    ///                                  if levelId is blank,
    ///                                  if endedAt is present and not strictly after startedAt,
    ///                                  if completed is true and endedAt is empty,
    ///                                  or if completed is false and endedAt is present
    ///
    public Attempt(String userId, String levelId, boolean completed,
                   LocalDateTime startedAt, Optional<LocalDateTime> endedAt) {
        this.id = null;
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
    /// @param userId    the id of the user making the attempt, must not be blank
    /// @param levelId   the id of the level being attempted, must not be blank
    /// @param startedAt the time the attempt started
    /// @throws IllegalArgumentException if userId is blank, or if levelId is blank
    ///
    public Attempt(String userId, String levelId, LocalDateTime startedAt) {
        this(userId, levelId, false, startedAt, Optional.empty());
    }


    /* MUTATORS */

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


    /* OVERRIDDEN METHODS */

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
    /// Two Attempts are equal if both have the same id (when persisted),
    /// or by all fields when id is null (not yet persisted).
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the given object is an Attempt equal to this one
    /// @param o the object to compare with
    /// @return true if the objects represent the same attempt
    ///
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Attempt other)) return false;

        if (id != null && other.id != null) {
            return Objects.equals(id, other.id);
        }

        return Objects.equals(id, other.id)
                && Objects.equals(userId, other.userId)
                && Objects.equals(levelId, other.levelId)
                && completed == other.completed
                && Objects.equals(startedAt, other.startedAt)
                && Objects.equals(endedAt, other.endedAt);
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


    /* VALIDATORS */

    /// Validates a user id.
    ///
    /// @spec.requires !userId.isBlank()
    /// @spec.modifies nothing
    /// @spec.effects returns a validated userId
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
    /// @spec.requires !levelId.isBlank()
    /// @spec.modifies nothing
    /// @spec.effects returns a validated levelId
    /// @param levelId the levelId to validate
    /// @return the same levelId if valid
    /// @throws IllegalArgumentException if levelId is blank
    ///
    private static String validateLevelId(String levelId) {
        if (levelId.isBlank()) throw new IllegalArgumentException("levelId must not be blank");
        return levelId;
    }

    /// Validates an endedAt value against the startedAt time.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a validated endedAt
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
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a validated completed flag
    /// @param completed whether the attempt is completed
    /// @param endedAt   the Optional end time
    /// @return the same completed value if valid
    /// @throws IllegalArgumentException if completed is true and endedAt is empty,
    ///                                  or if completed is false and endedAt is present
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