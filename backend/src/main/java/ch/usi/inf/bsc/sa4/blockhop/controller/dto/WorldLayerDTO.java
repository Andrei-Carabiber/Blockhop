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
    /// @spec.effects returns true if the other object is identical
    /// @return true if equal, false otherwise
    ///
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj instanceof WorldLayerDTO other && Arrays.deepEquals(this.tiles, other.tiles));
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
