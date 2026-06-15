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