package ch.usi.inf.bsc.sa4.blockhop.model;

public class ClearCondition {

    /// The maximum number of enemies a creator can require the player to kill,
    /// restricted because the map size is limited to 14x256.
    public static final int MAX_ENEMIES_TARGET = 100;

    private ClearConditionType type;
    private int value;

    /// Default constructor that sets safe, non NULL default values.
    ///
    /// @spec.effects Initializes the condition with NONE type and a value of 0.
    public ClearCondition() {
        this.type = ClearConditionType.NONE;
        this.value = 0;
    }

    /// Copy constructor. Defensive copy to prevent representation exposure.
    public ClearCondition(ClearCondition other) {
        this.type = other.type;
        this.value = other.value;
    }

    /// Creates a new clear condition with a specific type and target value.
    ///
    /// @param type  The type of objective (e.g., COLLECT_COINS).
    /// @param value The target amount to reach.
    /// @throws IllegalArgumentException if value is negative.
    public ClearCondition(ClearConditionType type, int value) {

        this.type = type;
        setValue(value);
    }

    /// Gets the type of the clear condition.
    /// 
    /// @return The condition type.
    public ClearConditionType getType() {
        return type;
    }

    /// Gets the target value of the clear condition.
    /// 
    /// @return The target value.
    public int getValue() {
        return value;
    }

    /// Gets the max enemy target value.
    /// 
    /// @spec.requires nothing.
    /// @spec.effects nothing.
    /// @return The max target value.
    public int getMaxEnemyTarget() {
        return MAX_ENEMIES_TARGET;
    }

    /// Sets the type of the clear condition.
    /// 
    /// @spec.modifies this
    /// @param type The new condition type.
    /// @throws IllegalArgumentException if value is too high for enemy condition.
    public void setType(ClearConditionType type) {

        if (isEnemyType(type) && this.value > MAX_ENEMIES_TARGET) {
            throw new IllegalArgumentException(
                    "Target value is too high for enemy condition (Max: " + MAX_ENEMIES_TARGET + ").");
        }
        if (type == ClearConditionType.NONE) {
            this.value = 0;
        }

        this.type = type;
    }

    /// Sets the target value of the clear condition.
    /// 
    /// @spec.modifies this
    /// @param value The new target value.
    /// @throws IllegalArgumentException if value is negative
    /// @throws IllegalArgumentException if value is non-zero for a NONE condition
    /// @throws IllegalArgumentException if value is too high for enemy condition
    public void setValue(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Clear condition value cannot be negative.");
        }
        if (this.type == ClearConditionType.NONE && value != 0) {
            throw new IllegalArgumentException("Inconsistent: Cannot set a non-zero value when type is NONE.");
        }
        // Prevent creators from setting impossible enemy targets for a 14x256 map
        if (isEnemyType(this.type) && value > MAX_ENEMIES_TARGET) {
            throw new IllegalArgumentException(
                    "Target value is too high for enemy conditions (Max: " + MAX_ENEMIES_TARGET + ").");
        }

        this.value = value;
    }

    /// Helper method to check if the current type is an enemy-related condition
    private boolean isEnemyType(ClearConditionType type) {
        return type == ClearConditionType.KILL_SNAILS ||
                type == ClearConditionType.KILL_SLIMES ||
                type == ClearConditionType.KILL_ENEMIES;
    }

    /// Returns a string representation of the clear condition.
    /// 
    /// @return A string detailing the type and value.
    @Override
    public String toString() {
        return "ClearCondition{" +
                "type=" + type +
                ", value=" + value +
                '}';
    }

    /// Compares this condition to another object for equality. Two conditions are
    /// equal if they have the same type and value.
    /// 
    /// @param o The object to compare with.
    /// @return true if the objects are equivalent, false otherwise.
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (getClass() != o.getClass())
            return false;
        ClearCondition that = (ClearCondition) o;
        return value == that.value && type == that.type;
    }

    /// Generates a hash code for this clear condition.
    /// 
    /// @return The hash code based on type and value.
    @Override
    public int hashCode() {
        return java.util.Objects.hash(type, value);
    }
}