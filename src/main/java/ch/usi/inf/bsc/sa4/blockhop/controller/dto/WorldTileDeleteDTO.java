package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.Objects;

///
/// Data Transfer Object for deleting a tile from the world layer.
///
public class WorldTileDeleteDTO {

    /// The x-coordinate of the tile to delete.
    private int x;

    /// The y-coordinate of the tile to delete.
    private int y;

    ///
    /// Default constructor. Initializes the DTO with default values.
    ///
    public WorldTileDeleteDTO() {
        this.x = 0;
        this.y = 0;
    }

    ///
    /// Constructor with specific coordinates.
    ///
    /// @param x the x-coordinate of the tile
    /// @param y the y-coordinate of the tile
    ///
    public WorldTileDeleteDTO(final int x, final int y) {
        this.x = x;
        this.y = y;
    }

    ///
    /// Returns the x-coordinate.
    ///
    /// @return the x coordinate
    ///
    public int getX() {
        return x;
    }

    ///
    /// Sets the x-coordinate.
    ///
    /// @param x the new x coordinate
    ///
    public void setX(final int x) {
        this.x = x;
    }

    ///
    /// Returns the y-coordinate.
    ///
    /// @return the y coordinate
    ///
    public int getY() {
        return y;
    }

    ///
    /// Sets the y-coordinate.
    ///
    /// @param y the new y coordinate
    ///
    public void setY(final int y) {
        this.y = y;
    }

    ///
    /// Returns a string representation of this DTO.
    ///
    /// @return string representation of this DTO
    ///
    @Override
    public String toString() {
        return "WorldTileDeleteDTO{x=" + x + ", y=" + y + "}";
    }

    ///
    /// Checks equality based on x and y coordinates.
    ///
    /// @param obj the object to compare
    /// @return true if equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof WorldTileDeleteDTO other && this.x == other.x && this.y == other.y);
    }

    ///
    /// Returns a hash code based on x and y.
    ///
    /// @return the hash code
    ///
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}