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

import java.util.Objects;

///
/// Represents the clear condition of a level,
///  defining the objective a player must complete.
///
public final class ClearCondition {

    /// The maximum number of enemies a creator can require the player to kill,
    /// restricted because the map size is limited to 14x256.
    public static final int MAX_ENEMIES_TARGET = 100;

    /// The type of objective the player must complete.
    private ClearConditionType type;

    /// The target amount the player must reach to complete the condition.
    private int value;

    ///
    /// Default constructor that sets safe, non-null default values.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects initializes the condition with NONE type and a value of 0
    ///
    public ClearCondition() {
        this.type = ClearConditionType.NONE;
        this.value = 0;
    }

    ///
    /// Copy constructor. Defensive copy to prevent representation exposure.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new ClearCondition with the same type and value as other
    /// @param other the ClearCondition to copy
    ///
    public ClearCondition(final ClearCondition other) {
        this.type = other.type;
        this.value = other.value;
    }

    ///
    /// Creates a new clear condition with a specific type and target value.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new ClearCondition with the given type and value
    /// @param type  the type of objective (e.g., COLLECT_COINS)
    /// @param value the target amount to reach
    /// @throws IllegalArgumentException if value is negative
    ///
    public ClearCondition(final ClearConditionType type, final int value) {
        this.type = type;
        setValue(value);
    }

    ///
    /// Gets the type of the clear condition.
    ///
    /// @return the condition type
    ///
    public ClearConditionType getType() {
        return type;
    }

    ///
    /// Gets the target value of the clear condition.
    ///
    /// @return the target value
    ///
    public int getValue() {
        return value;
    }

    ///
    /// Gets the max enemy target value.
    ///
    /// @return the max target value
    ///
    public int getMaxEnemyTarget() {
        return MAX_ENEMIES_TARGET;
    }

    ///
    /// Sets the type of the clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the condition type; resets value to 0 if type is NONE
    /// @param type the new condition type
    /// @throws IllegalArgumentException if current value is too high
    ///
    public void setType(final ClearConditionType type) {
        if (isEnemyType(type) && this.value > MAX_ENEMIES_TARGET) {
            throw new IllegalArgumentException(
                    "Target value is too high for enemy condition (Max: " + MAX_ENEMIES_TARGET + ").");
        }
        if (type == ClearConditionType.NONE) {
            this.value = 0;
        }
        this.type = type;
    }

    ///
    /// Sets the target value of the clear condition.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the target value
    /// @param value the new target value
    /// @throws IllegalArgumentException if value is negative
    /// @throws IllegalArgumentException if value is non-zero for a NONE condition
    /// @throws IllegalArgumentException if value is too high for an enemy condition
    ///
    public final void setValue(final int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Clear condition value cannot be negative.");
        }
        if (this.type == ClearConditionType.NONE && value != 0) {
            throw new IllegalArgumentException("Inconsistent: Cannot set a non-zero value when type is NONE.");
        }
        if (isEnemyType(this.type) && value > MAX_ENEMIES_TARGET) {
            throw new IllegalArgumentException(
                    "Target value is too high for enemy conditions (Max: " + MAX_ENEMIES_TARGET + ").");
        }
        this.value = value;
    }

    ///
    /// Returns a string representation of the clear condition.
    ///
    /// @return a string detailing the type and value
    ///
    @Override
    public String toString() {
        return "ClearCondition{" +
                "type=" + type +
                ", value=" + value +
                '}';
    }

    ///
    /// Compares this condition to another object for equality.
    ///
    /// @param o the object to compare with
    /// @return true if the objects are equivalent, false otherwise
    ///
    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof ClearCondition that
                && value == that.value && type == that.type);
    }

    ///
    /// Generates a hash code for this clear condition.
    ///
    /// @return the hash code based on type and value
    ///
    @Override
    public int hashCode() {
        return Objects.hash(type, value);
    }

    ///
    /// Checks if the given type is an enemy-related condition.
    ///
    /// @param type the condition type to check
    /// @return true if the type is KILL_SNAILS, KILL_SLIMES, or KILL_ENEMIES
    ///
    private static boolean isEnemyType(final ClearConditionType type) {
        return type.isEnemyType();
    }
}