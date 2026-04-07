package ch.usi.inf.bsc.sa4.blockhop.model;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

public class Position {

    private final int x;
    private final int y;

    /* CONSTRUCTORS */

    /// Creates an initial position at coordinates (0, 0).
    /// @spec.requires nothing.
    /// @spec.effects Creates a `Position` object with coordinate `x == 0` and coordinate `y == 0`.
    public Position(){
        this(0, 0);
    }

    /// Creates a position with the given coordinates x and y.
    /// @spec.requires nothing.
    /// @spec.effects Creates a `Position` object given two coordinates `x` and `y`.
    /// @param x the x coordinate.
    /// @param y the y coordinate.
    /// @throws IllegalArgumentException if `x < 0` or `y < 0`.
    @JsonCreator
    public Position(@JsonProperty("x") int x, @JsonProperty("y") int y){
        if(x < 0 || y < 0){
            throw new IllegalArgumentException("x and y can't be negative.");
        }
        this.x = x;
        this.y = y;
    }

    /// Creates a copy of the given position
    /// @spec.requires nothing.
    /// @spec.effects Creates a `Position` object with the same coordinates as `other`.
    /// @param other the position to copy
    public Position(Position other){
        this(other.getX(), other.getY());
    }

    /* GETTERS */

    /// Returns the x coordinate of this specific position.
    /// @spec.requires nothing.
    /// @spec.effects Returns the coordinate `x` of this `Position` object.
    /// @return the coordinate `x`.
    public int getX(){
        return x;
    }

    /// Returns the y coordinate of this specific position.
    /// @spec.requires nothing.
    /// @spec.effects Returns the coordinate `y` of this `Position` object.
    /// @return the coordinate `y`.
    public int getY(){
        return y;
    }

    /* METHOD: toString() */

    /// Returns a string describing this specific position.
    /// @spec.requires nothing.
    /// @spec.effects Returns a string representing this `Position` through its `x` and `y` coordinates.
    /// @return a string representation of this specific position.
    @Override
    public String toString(){
        return "Position{x=" + x + ", y=" + y + "}";
    }

    /* METHOD: equals() */

    /// Checks if this position is equal to another position.
    /// @spec.requires nothing.
    /// @spec.effects Returns `true` if `obj` is a `Position` object and its `x` and `y` coordinates are equal to the ones of this
    /// `Position` object, otherwise it returns `false`.
    /// @param obj the object that's compared with this position.
    /// @return `true` if this position and `obj` are equal, `false` otherwise.
    @Override
    public boolean equals(Object obj){
        if(this == obj){
            return true;
        }
        if(!(obj instanceof Position)){
            return false;
        }
        Position other = (Position) obj; // Casting `obj` from an Object type to a Position type
        return this.x == other.x && this.y == other.y;
    }

    /* METHOD: hashCode()*/

    /// Returns the hash code of this position.
    /// @spec.requires nothing.
    /// @spec.effects Returns the same hash code for two `Position` objects that are equal according to `equals()`.
    /// @return the hash code of this position.
    @Override
    public int hashCode(){
        return Objects.hash(x, y);
    }
}