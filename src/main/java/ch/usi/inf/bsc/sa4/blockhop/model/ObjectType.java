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