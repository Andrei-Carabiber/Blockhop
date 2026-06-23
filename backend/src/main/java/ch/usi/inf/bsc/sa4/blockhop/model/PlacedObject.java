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

import java.util.Objects;

///
/// Represents an object placed at a
/// specific position in the object layer of a level.
///
public final class PlacedObject {

    /// The type of this placed object.
    private final ObjectType type;

    /// The content contained within this placed object (relevant for boxes).
    private final ObjectType content;


    /* HELPERS */

    ///
    /// Returns true if the given object type is a coin.
    ///
    /// @param objectType the object type to check
    /// @return true if the given object type is a coin, false otherwise
    ///
    private static boolean isCoin(final ObjectType objectType) {
        return objectType.isCoin();
    }

    ///
    /// Returns true if the given type-content pair is valid.
    ///
    /// @param type    the object type to check
    /// @param content the content to check
    /// @return true if the type-content pair is valid, false otherwise
    ///
    private static boolean isValidContentForType(final ObjectType type, final ObjectType content) {
        final boolean result;
        if (type == ObjectType.BOX) {
            result = content == ObjectType.NONE || isCoin(content);
        } else {
            result = content == ObjectType.NONE;
        }
        return result;
    }


    /* CONSTRUCTORS */

    ///
    /// Creates a placed object with the given type and content.
    ///
    /// @param type    the type of the placed object
    /// @param content the content of the placed object
    /// @throws IllegalArgumentException if the type-content pair is invalid
    ///
    public PlacedObject(final ObjectType type, final ObjectType content) {
        if (!isValidContentForType(type, content)) {
            throw new IllegalArgumentException("Invalid content for the given object type.");
        }
        this.type = type;
        this.content = content;
    }

    ///
    /// Creates a copy of the given placed object.
    ///
    /// @param other the placed object to copy
    ///
    public PlacedObject(final PlacedObject other) {
        this(other.getType(), other.getContent());
    }


    /* OBSERVERS */

    ///
    /// Returns the type of this placed object.
    ///
    /// @return the type of this placed object
    ///
    public ObjectType getType() {
        return type;
    }

    ///
    /// Returns the content of this placed object.
    ///
    /// @return the content of this placed object
    ///
    public ObjectType getContent() {
        return content;
    }


    /* OVERRIDDEN METHODS */

    ///
    /// Returns a string representation of this placed object.
    ///
    /// @return a string representation of this placed object
    ///
    @Override
    public String toString() {
        return "PlacedObject{type=" + type + ", content=" + content + "}";
    }

    ///
    /// Checks whether this placed object is equal to another object.
    ///
    /// @param obj the object to compare with this placed object
    /// @return true if this placed object and obj are equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof PlacedObject other
                && this.type == other.type && this.content == other.content);
    }

    ///
    /// Returns the hash code of this placed object.
    ///
    /// @return the hash code of this placed object
    ///
    @Override
    public int hashCode() {
        return Objects.hash(type, content);
    }
}