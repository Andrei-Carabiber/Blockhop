package ch.usi.inf.bsc.sa4.blockhop.model;

///
/// Represents the type of condition required to clear a level.
///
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
    /// @spec.effects returns true if type is a ClearConditionType
    /// @return true if this is an enemy condition type, false otherwise
    ///
    public boolean isEnemyType() {
        return this == KILL_SNAILS || this == KILL_SLIMES || this == KILL_ENEMIES;
    }
}