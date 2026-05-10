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
