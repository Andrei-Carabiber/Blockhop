package ch.usi.inf.bsc.sa4.blockhop.model;

public enum ClearConditionType {
    NONE,
    COLLECT_COINS,
    KILL_SNAILS,
    KILL_SLIMES,
    BREAK_BOXES,
    KILL_ENEMIES;

    /// Returns whether this condition type is enemy-related.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if this type is KILL_SNAILS, KILL_SLIMES, or KILL_ENEMIES
    /// @return true if this is an enemy condition type, false otherwise
    ///
    public boolean isEnemyType() {
        return this == KILL_SNAILS || this == KILL_SLIMES || this == KILL_ENEMIES;
    }
}