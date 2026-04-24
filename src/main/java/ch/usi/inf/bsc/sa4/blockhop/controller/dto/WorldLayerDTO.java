package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.Arrays;

/// Data Transfer Object for world layer information
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides world layer tiles data for API responses
///
public record WorldLayerDTO(
    int[][] tiles
) {

    /// Checks equality using deep array comparison.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the other object is a WorldLayerDTO with identical tile content
    /// @return true if equal, false otherwise
    ///
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof WorldLayerDTO other)) return false;
        return Arrays.deepEquals(this.tiles, other.tiles);
    }

    /// Returns a hash code based on deep array content.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a hash code consistent with deep array equality
    /// @return the hash code
    ///
    @Override
    public int hashCode() {
        return Arrays.deepHashCode(tiles);
    }

    /// Returns a string representation including full tile grid content.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a string with the tiles array deeply printed
    /// @return string representation of this DTO
    ///
    @Override
    public String toString() {
        return "WorldLayerDTO{tiles=" + Arrays.deepToString(tiles) + "}";
    }
}
