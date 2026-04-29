package ch.usi.inf.bsc.sa4.blockhop.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

///
/// Represents a two-dimensional position with non-negative x and y coordinates.
///
public final class Position {

    /// The x-coordinate of this position.
    private final int x;

    /// The y-coordinate of this position.
    private final int y;

    /* CONSTRUCTORS */

    ///
    /// Creates an initial position at coordinates (0, 0).
    ///
    public Position() {
        this(0, 0);
    }

    ///
    /// Creates a position with the given coordinates x and y.
    ///
    /// @param x the x coordinate
    /// @param y the y coordinate
    /// @throws IllegalArgumentException if x &lt; 0 or y &lt; 0
    ///
    @JsonCreator
    public Position(@JsonProperty("x") final int x, @JsonProperty("y") final int y) {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("x and y can't be negative.");
        }
        this.x = x;
        this.y = y;
    }

    ///
    /// Creates a copy of the given position.
    ///
    /// @param other the position to copy
    ///
    public Position(final Position other) {
        this(other.getX(), other.getY());
    }

    /* OBSERVERS */

    ///
    /// Returns the x coordinate of this position.
    ///
    /// @return the x coordinate
    ///
    public int getX() {
        return x;
    }

    ///
    /// Returns the y coordinate of this position.
    ///
    /// @return the y coordinate
    ///
    public int getY() {
        return y;
    }

    /* OVERRIDDEN METHODS */

    ///
    /// Returns a string describing this position.
    ///
    /// @return a string representation of this position
    ///
    @Override
    public String toString() {
        return "Position{x=" + x + ", y=" + y + "}";
    }

    ///
    /// Checks if this position is equal to another object.
    ///
    /// @param obj the object to compare with this position
    /// @return true if this position and obj are equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof Position other
                && this.x == other.x && this.y == other.y);
    }

    ///
    /// Returns the hash code of this position.
    ///
    /// @return the hash code of this position
    ///
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}