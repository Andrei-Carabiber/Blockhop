package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.Objects;

/// Data Transfer Object for deleting a tile from the world layer
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides tile coordinate for delete operations
///
public class WorldTileDeleteDTO {

    private int x;
    private int y;

    /// Default constructor.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects initializes the DTO with default values
    ///
    public WorldTileDeleteDTO() {
        this.x = 0;
        this.y = 0;
    }

    /// Constructor with specific coordinates.
    ///
    /// @param x the x-coordinate of the tile
    /// @param y the y-coordinate of the tile
    /// @spec.requires x and y are integers
    /// @spec.modifies this
    /// @spec.effects initializes the DTO with the given coordinates
    ///
    public WorldTileDeleteDTO(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /// Returns the x coordinate.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the x coordinate of the tile to delete
    /// @return the x coordinate
    ///
    public int getX() {
        return x;
    }

    /// Sets the x coordinate.
    ///
    /// @spec.requires x >= 0
    /// @spec.modifies this.x
    /// @spec.effects updates the x coordinate of the tile to delete
    /// @param x the new x coordinate
    ///
    public void setX(int x) {
        this.x = x;
    }

    /// Returns the y coordinate.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the y coordinate of the tile to delete
    /// @return the y coordinate
    ///
    public int getY() {
        return y;
    }

    /// Sets the y coordinate.
    ///
    /// @spec.requires y >= 0
    /// @spec.modifies this.y
    /// @spec.effects updates the y coordinate of the tile to delete
    /// @param y the new y coordinate
    ///
    public void setY(int y) {
        this.y = y;
    }

    /// Returns a string representation of this DTO.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string with the x and y coordinates
    /// @return string representation of this DTO
    ///
    @Override
    public String toString() {
        return "WorldTileDeleteDTO{x=" + x + ", y=" + y + "}";
    }

    /// Checks equality based on x and y coordinates.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if obj is identical
    /// @param obj the object to compare
    /// @return true if equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        final boolean result;
        if (this == obj) {
            result = true;
        } else if (!(obj instanceof WorldTileDeleteDTO other)) {
            result = false;
        } else {
            result = this.x == other.x && this.y == other.y;
        }
        return result;
    }

    /// Returns a hash code based on x and y.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a hash code consistent with equals
    /// @return the hash code
    ///
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}