package ch.usi.inf.bsc.sa4.blockhop.model;

public class ClearCondition {

    private ClearConditionType type;
    private int value;

    /// Default constructor that sets safe, non NULL default values.
    ///
    /// @spec.effects Initializes the condition with NONE type and a value of 0.
    public ClearCondition() {
        this.type = ClearConditionType.NONE;
        this.value = 0;
    }

    /// Copy constructor for ClearCondition
    ///
    /// @spec.requires other to be not null
    /// @spec.effects creates a new ClearCondition with the same type and value as the provided ClearCondition
    /// 
    public ClearCondition(ClearCondition other) {
        if (other != null) {
            this.type = other.type;
            this.value = other.value;
        } else {
            this.type = ClearConditionType.NONE;
            this.value = 0;
        }
    }

    /// Creates a new clear condition with a specific type and target value.
    ///
    /// @spec.requires `value >= 0`.
    /// @param type The type of objective (e.g., COLLECT_COINS).
    /// @param value The target amount to reach.
    /// @throws IllegalArgumentException if value is negative.
    public ClearCondition(ClearConditionType type, int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Clear condition value cannot be negative.");
        }

        this.type = type;
        this.value = value;
    }

    /// Gets the type of the clear condition.
    /// @return The condition type.
    public ClearConditionType getType() {
        return type;
    }

    /// Gets the target value of the clear condition.
    /// @return The target value.
    public int getValue() {
        return value;
    }

    /// Sets the type of the clear condition.
    /// @spec.modifies this
    /// @param type The new condition type.
    public void setType(ClearConditionType type) {
        this.type = type;
    
        if (type == ClearConditionType.NONE) {
            this.value = 0;
        }
    }

    /// Sets the target value of the clear condition.
    /// @spec.requires value >= 0
    /// @spec.modifies this
    /// @param value The new target value.
    /// @throws IllegalArgumentException if value is negative.
    public void setValue(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Clear condition value cannot be negative.");
        }
        this.value = value;
    }

    /// Returns a string representation of the clear condition.
    /// @return A string detailing the type and value.
    @Override
    public String toString() {
        return "ClearCondition{" +
                "type=" + type +
                ", value=" + value +
                '}';
    }

    /// Compares this condition to another object for equality.
    /// Two conditions are equal if they have the same type and value.
    /// @param o The object to compare with.
    /// @return true if the objects are equivalent, false otherwise.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (getClass() != o.getClass()) return false;
        ClearCondition that = (ClearCondition) o;
        return value == that.value && type == that.type;
    }

    /// Generates a hash code for this clear condition.
    /// @return The hash code based on type and value.
    @Override
    public int hashCode() {
        return java.util.Objects.hash(type, value);
    }
}