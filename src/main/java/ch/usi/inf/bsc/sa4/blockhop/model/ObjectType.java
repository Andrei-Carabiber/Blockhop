package ch.usi.inf.bsc.sa4.blockhop.model;

public enum ObjectType {
    NONE,
    COIN_BRONZE,
    COIN_SILVER,
    COIN_GOLD,
    ENEMY_SLIME,
    ENEMY_SNAIL,
    DECORATION,
    DECORATION_2,
    DECORATION_3,
    BOX,
    KEY,
    EXIT,
    SPAWN;

    /// Returns whether this object type is a coin.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if this type is COIN_BRONZE, COIN_SILVER, or COIN_GOLD
    /// @return true if this is a coin type, false otherwise
    ///
    public boolean isCoin() {
        return this == COIN_BRONZE || this == COIN_SILVER || this == COIN_GOLD;
    }
}