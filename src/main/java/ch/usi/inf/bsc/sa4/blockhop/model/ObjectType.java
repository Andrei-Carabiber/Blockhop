package ch.usi.inf.bsc.sa4.blockhop.model;

///
/// Defines the types of objects that can be placed in the object layer of a level.
///
public enum ObjectType {

    /// No object.
    NONE,

    /// A bronze coin collectible.
    COIN_BRONZE,

    /// A silver coin collectible.
    COIN_SILVER,

    /// A gold coin collectible.
    COIN_GOLD,

    /// A slime enemy.
    ENEMY_SLIME,

    /// A snail enemy.
    ENEMY_SNAIL,

    /// A decoration object.
    DECORATION,

    /// A second decoration variant.
    DECORATION_2,

    /// A third decoration variant.
    DECORATION_3,

    /// A breakable box.
    BOX,

    /// A key collectible.
    KEY,

    /// The exit gate.
    EXIT,

    /// The player spawn point.
    SPAWN;

    ///
    /// Returns whether this object type is a coin.
    ///
    /// @return true if this is a coin type, false otherwise
    ///
    public boolean isCoin() {
        return this == COIN_BRONZE || this == COIN_SILVER || this == COIN_GOLD;
    }
}