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
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;
import com.mongodb.lang.Nullable;

/// Represents a user's reaction to a level.
@Document("levelreactions")
public final class LevelReaction {

    /// The unique identifier of this reaction.
    @Id
    @MongoId(FieldType.STRING)
    private final @Nullable String id;

    /// The id of the user reacting to the level.
    private final String userId;

    /// The id of the level being reacted to.
    private final String levelId;

    /// The type of reaction.
    private final ReactionType type;

    /// The time the reaction occurred.
    private final LocalDateTime reactionTime;


    /* CONSTRUCTORS */

    /// Creates a new LevelReaction with all fields.
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new reaction with the provided fields
    /// @param userId       the id of the user reacting, must not be blank
    /// @param levelId      the id of the level being reacted to, must not be blank
    /// @param type         the type of reaction, must not be null
    /// @param reactionTime the time the reaction occurred, must not be null
    /// @throws IllegalArgumentException if userId or levelId is blank, or type is null
    public LevelReaction(final String userId, final String levelId,
                         final ReactionType type, final LocalDateTime reactionTime) {
        this.id = null;
        this.userId = validateUserId(userId);
        this.levelId = validateLevelId(levelId);
        this.type = validateType(type);
        this.reactionTime = reactionTime;
    }

    /// Creates a new LevelReaction from persisted data (used to rebuild from MongoDB).
    /// @param id           the id of the reaction
    /// @param userId       the id of the user reacting
    /// @param levelId      the id of the level being reacted to
    /// @param type         the type of reaction
    /// @param reactionTime the time the reaction occurred
    @PersistenceCreator
    /* default */ LevelReaction(final String id, final String userId, final String levelId,
                          final ReactionType type, final LocalDateTime reactionTime) {
        this.id = id;
        this.userId = userId;
        this.levelId = levelId;
        this.type = type;
        this.reactionTime = reactionTime;
    }


    /* OBSERVERS */

    /// Returns the id of this reaction.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the id of this reaction
    /// @return the reaction id, or null if not yet persisted
    public @Nullable String getId() {
        return id;
    }

    /// Returns the userId associated with this reaction.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the userId of this reaction
    /// @return the user id
    public String getUserId() {
        return userId;
    }

    /// Returns the levelId associated with this reaction.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the levelId of this reaction
    /// @return the level id
    public String getLevelId() {
        return levelId;
    }

    /// Returns the type of this reaction.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the type of this reaction
    /// @return the reaction type
    public ReactionType getType() {
        return type;
    }

    /// Returns the time this reaction occurred.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the reaction time of this reaction
    /// @return the reactionTime LocalDateTime
    public LocalDateTime getReactionTime() {
        return reactionTime;
    }


    /* OVERRIDDEN METHODS */

    /// Returns a string representation of this LevelReaction.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of this reaction
    /// @return a string with id, userId, levelId, type and reactionTime
    @Override
    public String toString() {
        return "LevelReaction{id=" + id
                + ", userId=" + userId
                + ", levelId=" + levelId
                + ", type=" + type
                + ", reactionTime=" + reactionTime + "}";
    }

    /// Compares this LevelReaction with another object for equality.
    @Override
    public boolean equals(final Object o) {
        final boolean result;
        if (this == o) {
            result = true;
        } else if (o instanceof LevelReaction other) {
            if (id != null && other.id != null) {
                result = Objects.equals(id, other.id);
            } else {
                result = Objects.equals(id, other.id)
                        && Objects.equals(userId, other.userId)
                        && Objects.equals(levelId, other.levelId)
                        && type == other.type
                        && Objects.equals(reactionTime, other.reactionTime);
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
                : Objects.hash(userId, levelId, type, reactionTime);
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

    private static ReactionType validateType(final ReactionType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        return type;
    }
}