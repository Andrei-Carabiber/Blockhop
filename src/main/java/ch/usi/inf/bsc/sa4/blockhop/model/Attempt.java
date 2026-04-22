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

@Document("attempts")
public class Attempt {

    @Id
    @MongoId(FieldType.STRING)
    private final @Nullable String id;
    private final String userId;
    private final String levelId;
    private boolean completed;
    private final LocalDateTime startedAt;
    private @Nullable LocalDateTime endedAt;
    private int coinsCollected;
    private int snailsKilled;
    private int slimesKilled;
    private int boxesBroken;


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
        this.endedAt = validateEndedAt(endedAt, startedAt).orElse(null);
        this.completed = validateCompleted(completed, endedAt);
        this.coinsCollected = 0;
        this.snailsKilled = 0;
        this.slimesKilled = 0;
        this.boxesBroken = 0;
    }

    /// Creates a new Attempt with all fields, including an optional end time. (Used to rebuild object from MongoDB)
    ///
    /// @param id            the id of the attempt, must not be null
    /// @param userId        the id of the user making the attempt, must not be blank
    /// @param levelId       the id of the level being attempted, must not be blank
    /// @param completed     whether the attempt has been completed; if true, endedAt must be present
    /// @param startedAt     the time the attempt started
    /// @param endedAt       an Optional containing the end time, or Optional.empty()
    /// @param coinsCollected the number of coins collected
    /// @param snailsKilled  the number of snails killed
    /// @param slimesKilled  the number of slimes killed
    /// @param boxesBroken   the number of boxes broken
    ///
    @PersistenceCreator
    private Attempt(String id, String userId, String levelId, boolean completed,
                    LocalDateTime startedAt, @Nullable LocalDateTime endedAt,
                    int coinsCollected, int snailsKilled, int slimesKilled, int boxesBroken) {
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
    /// @spec.effects sets this.completed to true and this.endedAt to endedAt
    /// @param endedAt        the time the attempt was completed, must be strictly after startedAt
    /// @param reachedEndGate whether the user has reached the end gate
    /// @throws IllegalArgumentException if endedAt is not strictly after startedAt
    /// @throws IllegalStateException    if the user has not reached the end gate
    ///
    public void complete(LocalDateTime endedAt, boolean reachedEndGate) {
        if (!endedAt.isAfter(this.startedAt)) {
            throw new IllegalArgumentException("endedAt must be strictly after startedAt");
        }
        if (!reachedEndGate) {
            throw new IllegalStateException("User must have reached the end gate");
        }
        this.endedAt = endedAt;
        this.completed = true;
    }

    /// Adds a given amount to the number of coins collected in this attempt.
    ///
    /// @spec.requires amount >= 0
    /// @spec.modifies this
    /// @spec.effects increases coinsCollected by the given amount
    /// @param amount the number of coins to add
    /// @throws IllegalArgumentException if amount is negative
    ///
    public void addCollectedCoins(int amount) {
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
    public void addKilledSnails(int amount) {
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
    public void addKilledSlimes(int amount) {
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
    public void addBrokenBoxes(int amount) {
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

    /// Returns an Optional containing the end time, or Optional.empty() if still in progress.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the end time of this attempt, if present
    /// @return an Optional containing the end time, or empty if still in progress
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


    /* OVERRIDDEN METHODS */

    /// Returns a string representation of this Attempt.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of this attempt
    /// @return a string containing the attempt id, userId, levelId, startedAt, status,
    ///         coinsCollected, slimesKilled, snailsKilled and boxesBroken
    ///
    @Override
    public String toString() {
        String status = completed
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
                && Objects.equals(endedAt, other.endedAt)
                && coinsCollected == other.coinsCollected
                && snailsKilled == other.snailsKilled
                && slimesKilled == other.slimesKilled
                && boxesBroken == other.boxesBroken;
    }

    /// Returns a hash code consistent with equals().
    /// When id is null, all fields are used; when id is present, only id is used.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects computes the hash code consistent with equals()
    /// @return the hash code of this attempt
    ///
    @Override
    public int hashCode() {
        if (id != null) {
            return Objects.hash(id);
        }
        return Objects.hash(userId, levelId, completed, startedAt, endedAt,
                coinsCollected, snailsKilled, slimesKilled, boxesBroken);
    }


    /* VALIDATORS */

    /// Validates a user id.
    ///
    /// @spec.requires nothing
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
    /// @spec.requires nothing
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

    /// Validates that an amount is non-negative.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects throws if amount is negative
    /// @param amount the amount to validate
    /// @throws IllegalArgumentException if amount is negative
    ///
    private static void validateAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be a positive value or zero");
        }
    }
}