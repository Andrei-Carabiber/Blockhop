package ch.usi.inf.bsc.sa4.blockhop.model;
import java.util.Objects;

public class Position {

    private int x;
    private int y;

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
    public Position(int x, int y){
        if(x < 0 || y < 0){
            throw new IllegalArgumentException("x and y can't be negative.");
        }
        this.x = x;
        this.y = y;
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

    /* SETTERS */

    /// Sets the x coordinate of this specific position.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Sets the x coordinate of this `Position` object to `x`.
    /// @param x the new x coordinate.
    /// @throws IllegalArgumentException if `x < 0`.
    public void setX(int x){
        if(x < 0){
            throw new IllegalArgumentException("x can't be negative.");
        }
        this.x = x;
    }

    /// Sets the y coordinate of this specific position.
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects Sets the y coordinate of this `Position` object to `y`.
    /// @param y the new y coordinate.
    /// @throws IllegalArgumentException if `y < 0`.
    public void setY(int y){
        if(y < 0){
            throw new IllegalArgumentException("y can't be negative.");
        }
        this.y = y;
    }

    /* METHOD: toString() */

    /// Returns a string describing this specific position.
    /// @spec.requires nothing.
    /// @spec.effects Returns a string representing this `Position` through its `x` and `y` coordinates.
    /// @return a string representation of this specific position.
    @Override
    public String toString(){
        return "Position{x =" + x + ", y =" + y + "}";
    }

    /* METHOD: equals() */

    /// Checks if this position is equal to another position.
    /// @spec.requires nothing.
    /// @spec.effects Returns `true` if `obj` is a `Position` object and its `x` and `y` coordinates are equal to the ones of sthis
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