package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object for deleting a tile from the world layer
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides tile coordinate data for delete operations in API requests
///

public class WorldTileDeleteDTO {
    private int x;
    private int y;


    /// Default constructor.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates an empty DTO with default coordinates (0,0)
    ///
    public WorldTileDeleteDTO() {}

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
}
