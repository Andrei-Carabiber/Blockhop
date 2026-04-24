package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Objects;

public class PlacedObject {

    private final ObjectType type;
    private final ObjectType content;


    /* HELPERS */

    /// Returns true if the given object type is a coin.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if objectType is valid
    /// @param objectType the object type to check
    /// @return true if the given object type is a coin, false otherwise
    ///
    private static boolean isCoin(ObjectType objectType) {
        return objectType.isCoin();
    }

    /// Returns true if the given type-content pair is valid.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if a box contains either a coin or NONE,
    ///               or if a non-box object contains NONE
    /// @param type    the object type to check
    /// @param content the content to check
    /// @return true if the type-content pair is valid, false otherwise
    ///
    private static boolean isValidContentForType(ObjectType type, ObjectType content) {
        if (type == ObjectType.BOX) {
            return content == ObjectType.NONE || isCoin(content);
        }
        return content == ObjectType.NONE;
    }


    /* CONSTRUCTORS */

    /// Creates a placed object with the given type and content.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a PlacedObject with the given type and content
    /// @param type    the type of the placed object
    /// @param content the content of the placed object
    /// @throws IllegalArgumentException if type is BOX and content != coin or NONE,
    ///                                  or if type != BOX and content != NONE
    ///
    public PlacedObject(ObjectType type, ObjectType content) {
        if (!isValidContentForType(type, content)) {
            throw new IllegalArgumentException("Invalid content for the given object type.");
        }
        this.type = type;
        this.content = content;
    }

    /// Creates a copy of the given placed object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a PlacedObject with the same type and content as other
    /// @param other the placed object to copy
    ///
    public PlacedObject(PlacedObject other) {
        this(other.getType(), other.getContent());
    }


    /* OBSERVERS */

    /// Returns the type of this placed object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the type of this PlacedObject
    /// @return the type of this placed object
    ///
    public ObjectType getType() {
        return type;
    }

    /// Returns the content of this placed object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the content of this PlacedObject
    /// @return the content of this placed object
    ///
    public ObjectType getContent() {
        return content;
    }


    /* OVERRIDDEN METHODS */

    /// Returns a string representation of this placed object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string representing this PlacedObject
    /// @return a string representation of this placed object
    ///
    @Override
    public String toString() {
        return "PlacedObject{type=" + type + ", content=" + content + "}";
    }

    /// Checks whether this placed object is equal to another object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if obj is an identical PlacedObject 
    /// @param obj the object to compare with this placed object
    /// @return true if this placed object and obj are equal, false otherwise
    ///
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlacedObject other)) return false;
        return this.type == other.type && this.content == other.content;
    }

    /// Returns the hash code of this placed object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the same hash code for two identical PlacedObject
    /// @return the hash code of this placed object
    ///
    @Override
    public int hashCode() {
        return Objects.hash(type, content);
    }
}