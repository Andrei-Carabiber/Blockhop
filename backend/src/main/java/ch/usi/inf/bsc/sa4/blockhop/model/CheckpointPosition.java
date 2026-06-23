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


package ch.usi.inf.bsc.sa4.blockhop.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/// A record representing the coordinates of a checkpoint. 
public record CheckpointPosition(
    @JsonProperty("x") int x, 
    @JsonProperty("y") int y
) {

    
    public CheckpointPosition {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Checkpoint position coordinates cannot be negative.");
        }
    }

    /// Constructs a new checkpoint position by
    /// copying the coordinates of another checkpoint position.
    /// 
    /// @spec.requires nothing.
    /// @spec.modifies this.
    /// @spec.effects this checkpoint position has
    /// the same coordinates as other.
    /// @param other the checkpoint position to copy.
    /// @throws IllegalArgumentException if x or y are negative.
    /// 
    public CheckpointPosition(final CheckpointPosition other) {
        this(other.x, other.y);
    }
}
