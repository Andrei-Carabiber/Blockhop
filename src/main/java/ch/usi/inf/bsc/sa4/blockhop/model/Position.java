package ch.usi.inf.bsc.sa4.blockhop.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

public class Position {

    private final int x;
    private final int y;


    /* CONSTRUCTORS */

    /// Creates an initial position at coordinates (0, 0).
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a Position object with x == 0 and y == 0
    ///
    public Position() {
        this(0, 0);
    }

    /// Creates a position with the given coordinates x and y.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a Position object with the given coordinates
    /// @param x the x coordinate
    /// @param y the y coordinate
    /// @throws IllegalArgumentException if x < 0 or y < 0
    ///
    @JsonCreator
    public Position(@JsonProperty("x") int x, @JsonProperty("y") int y) {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("x and y can't be negative.");
        }
        this.x = x;
        this.y = y;
    }

    /// Creates a copy of the given position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a Position object with the same coordinates as other
    /// @param other the position to copy
    ///
    public Position(Position other) {
        this(other.getX(), other.getY());
    }


    /* OBSERVERS */

    /// Returns the x coordinate of this position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the x coordinate of this Position object
    /// @return the x coordinate
    ///
    public int getX() {
        return x;
    }

    /// Returns the y coordinate of this position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the y coordinate of this Position object
    /// @return the y coordinate
    ///
    public int getY() {
        return y;
    }


    /* OVERRIDDEN METHODS */

    /// Returns a string describing this position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string representing this Position through its x and y coordinates
    /// @return a string representation of this position
    ///
    @Override
    public String toString() {
        return "Position{x=" + x + ", y=" + y + "}";
    }

    /// Checks if this position is equal to another object.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if obj is a Position with the same x and y coordinates
    /// @param obj the object to compare with this position
    /// @return true if this position and obj are equal, false otherwise
    ///
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Position other)) return false;
        return this.x == other.x && this.y == other.y;
    }

    /// Returns the hash code of this position.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the same hash code for two Position objects that are equal
    /// @return the hash code of this position
    ///
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}