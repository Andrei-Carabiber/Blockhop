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

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.SequencedSet;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

/// Represents a registered user identified by their Nintendo Switch ID.
@Document("users")
public final class User {

    /// The Nintendo Switch identifier of this user.
    @Id
    @MongoId(FieldType.STRING)
    private final String switchId;

    /// The display username of this user.
    private String username;

    /// The set of level IDs marked as favorites by this user. Insertion order
    /// reflects the chronology of additions (oldest first, most recent last);
    /// the public accessor exposes it reversed so callers see most-recent first.
    private final SequencedSet<String> favorites = new LinkedHashSet<>();

    /// Constructs a new User.
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new user with the provided SWITCH id and username
    /// @param switchId the SWITCH identifier of the user, must not be blank
    /// @param username the username of the user, must not be blank
    /// @throws IllegalArgumentException if switchId or username are blank
    public User(final String switchId, final String username) {
        this.switchId = validateSwitchId(switchId);
        this.username = validateUsername(username);
    }

    /// Returns the SWITCH identifier of this user.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the unique SWITCH identifier of this user
    /// @return the SWITCH identifier
    public String getSwitchId() {
        return switchId;
    }

    /// Returns the username of this user.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the username associated with this user
    /// @return the username
    public String getUsername() {
        return username;
    }

    /// Updates the username of this user.
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the username of this user
    /// @param username the new username, must not be blank
    /// @throws IllegalArgumentException if username is blank
    public void setUsername(final String username) {
        this.username = validateUsername(username);
    }

    /// Returns an unmodifiable list of favorite level IDs.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns favorite level IDs ordered from most recent to oldest
    /// @return an unmodifiable list of the favorites, most-recent first
    public List<String> getFavorites() {
        final List<String> ordered = new ArrayList<>(favorites);
        Collections.reverse(ordered);
        return Collections.unmodifiableList(ordered);
    }

    /// Adds a level ID to the favorites.
    /// @spec.requires levelId is not null
    /// @spec.modifies this
    /// @spec.effects ensures levelId is present and marks it as the most recent
    ///     addition (subsequent calls with the same id refresh its position)
    /// @param levelId the identifier of the favorite level
    public void addFavorite(final String levelId) {
        favorites.remove(levelId);
        favorites.add(levelId);
    }

    /// Removes a level ID from this user's favorites.
    /// @spec.requires levelId is not null
    /// @spec.modifies this
    /// @spec.effects if levelId is present in favorites, removes it from the list;
    ///     otherwise the list is left unchanged
    /// @param levelId the identifier of the level to remove from favorites
    public void removeFavorite(final String levelId) {
        favorites.remove(levelId);
    }

    /// Returns a string representation of this user.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of the user
    /// @return a string containing the SWITCH id and username and favorites
    @Override
    public String toString() {
        return "User{" + "switchId='" + switchId + '\''
                + ", username='" + username + '\''
                + ", favorites=" + favorites + '}';
    }

    /// Compares this user with another object for equality.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the given object is a User with the
    ///     same SWITCH identifier
    /// @param obj the object to compare with
    /// @return true if the objects represent the same user
    @Override
    public boolean equals(final Object obj) {
        return this == obj
                || (obj instanceof User other
                && switchId.equals(other.switchId));
    }

    /// Returns a hash code.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects computes the hash code based on the SWITCH identifier
    /// @return the hash code of this user
    @Override
    public int hashCode() {
        return Objects.hash(switchId);
    }

    /// Validates a SWITCH identifier.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a validated switchId
    /// @param switchId the identifier to validate
    /// @return the validated identifier
    /// @throws IllegalArgumentException if switchId is blank
    private static String validateSwitchId(final String switchId) {
        if ( switchId.isBlank()) {
            throw new IllegalArgumentException("switchId must not be empty");
        }
        return switchId;
    }

    /// Validates a username.
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a validated username
    /// @param username the username to validate
    /// @return the validated username
    /// @throws IllegalArgumentException if username is blank
    private static String validateUsername(final String username) {
        if (username.isBlank()) {
            throw new IllegalArgumentException("username must not be empty");
        }
        return username;
    }

    /// Resolves a display name from the user's username.
    ///
    /// @return a display-friendly name
    public String getDisplayName() {
        String displayName = this.switchId;

        if (this.username != null) {
            if (this.username.contains("@")) {
                displayName = this.username.substring(0, this.username.indexOf('@'));
            } else {
                displayName = this.username;
            }
        }

        return displayName;
    }
}