package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClearConditionTest {

    @Test
    @DisplayName("Setting type NONE should reset value to 0")
    public void testNoneTypeResetsValue() {
        ClearCondition condition = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
        condition.setType(ClearConditionType.NONE);
        
        assertEquals(ClearConditionType.NONE, condition.getType(), "Type should be NONE after update.");
        assertEquals(0, condition.getValue(), "Value should be reset to 0 when type is NONE.");
    }

    @Test
    @DisplayName("Tests the default constructor for normal behavior.")
    public void testDefaultConstructorSuccess() {
        assertDoesNotThrow(() -> {
            new ClearCondition();
        }, "Default constructor should create an object without throwing exceptions.");
    }

    @Test
    @DisplayName("Tests the parameterized constructor with valid inputs (Positive Value).")
    public void testParameterizedConstructorValidPositive() {
        assertDoesNotThrow(() -> {
            new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
        }, "Constructor should accept a valid type and a positive value.");
    }

    @Test
    @DisplayName("Tests the parameterized constructor with a valid Boundary Value (0).")
    void testParameterizedConstructorValidBoundary() {
        assertDoesNotThrow(() -> {
            new ClearCondition(ClearConditionType.KILL_SLIMES, 0);
        }, "Constructor should accept a valid type and a boundary value of 0.");
    }

    @Test
    @DisplayName("Tests Exceptional Behavior: Negative value.")
    void testParameterizedConstructorThrowsOnNegativeValue() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ClearCondition(ClearConditionType.BREAK_BOXES, -1)
        );
        assertEquals("Clear condition value cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Tests the getters and setters with normal, valid positive values.")
    void testSetAndGetValidPositive() {
        ClearCondition condition = new ClearCondition();
        condition.setType(ClearConditionType.COLLECT_COINS);
        condition.setValue(10);

        assertEquals(ClearConditionType.COLLECT_COINS, condition.getType(), "getType should return the updated type.");
        assertEquals(10, condition.getValue(), "getValue should return the updated positive value.");
    }

    @Test
    @DisplayName("Tests the getters and setters with normal, valid and type values.")
    void testSetAndGetValidTypeValues() {
        ClearCondition condition = new ClearCondition();
        condition.setType(ClearConditionType.COLLECT_COINS);
        condition.setValue(10);

        condition.setType(ClearConditionType.KILL_SNAILS);
        condition.setValue(5);

        assertEquals(ClearConditionType.KILL_SNAILS, condition.getType(), "getType should return the updated type.");
        assertEquals(5, condition.getValue(), "getValue should return the updated positive value.");
    }

    @Test
    @DisplayName("Tests the setter with a valid Boundary Value (0).")
    void testSetValueValidBoundary() {
        ClearCondition condition = new ClearCondition(ClearConditionType.KILL_SNAILS, 5);
        condition.setValue(0);

        assertEquals(0, condition.getValue(), "getValue should return the updated boundary value 0.");
    }

    /// The specification says it should throw IllegalArgumentException.
    @Test
    @DisplayName("Tests Exceptional Behavior: Setting a negative value.")
    void testSetValueThrowsOnNegativeValue() {
        ClearCondition condition = new ClearCondition(ClearConditionType.BREAK_BOXES, 5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> condition.setValue(-5)
        );

        assertEquals("Clear condition value cannot be negative.", exception.getMessage());

        assertEquals(5, condition.getValue(), "The value should remain unchanged after a failed update attempt.");
    }

    @Test
    @DisplayName("Tests on `toString`")
    void testToString() {
        ClearCondition condition = new ClearCondition(ClearConditionType.BREAK_BOXES, 42);
        String expected = "ClearCondition{type=BREAK_BOXES, value=42}";

        assertEquals(expected, condition.toString(), "toString should correctly format the type and value.");
    }

    @Test
    @DisplayName("Tests on `equals()`")
    void testEquals() {
        ClearCondition baseCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);

        // 1. Equality: Same type and same value
        ClearCondition sameCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
        assertEquals(baseCondition, sameCondition, "Objects with the exact same type and value should be equal.");

        // 2. Inequality: Different type
        ClearCondition differentType = new ClearCondition(ClearConditionType.KILL_SLIMES, 10);
        assertNotEquals(baseCondition, differentType, "Objects with different types should NOT be equal.");

        // 3. Inequality: Different value
        ClearCondition differentValue = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
        assertNotEquals(baseCondition, differentValue, "Objects with different values should NOT be equal.");
    }

    @Test
    @DisplayName("Tests on `equals()` and `hashCode`")
    void testEqualsAndHashCode() {
        ClearCondition condition1 = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
        ClearCondition condition2 = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
        ClearCondition condition3 = new ClearCondition(ClearConditionType.KILL_SLIMES, 10);
        ClearCondition condition4 = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);

        // Reflexivity
        assertEquals(condition1, condition1, "An object should be equal to itself.");

        // Symmetry and Equality
        assertEquals(condition1, condition2, "Two objects with the same type and value should be equal.");
        assertEquals(condition1.hashCode(), condition2.hashCode(), "Equal objects must have the same hash code.");

        // Inequality
        assertNotEquals(condition1, condition3, "Objects with different types should not be equal.");
        assertNotEquals(condition1, condition4, "Objects with different values should not be equal.");
        assertNotEquals(new Object(), condition1, "Object should not be equal to a different class type.");
    }

    @Test
    @DisplayName("Tests for copy constructor")
    void testCopyConstructorSuccess() {
        ClearCondition original = new ClearCondition(ClearConditionType.KILL_SLIMES, 15);
        ClearCondition copy = new ClearCondition(original);

        assertEquals(original.getType(), copy.getType(), "Copy should have the same type.");
        assertEquals(original.getValue(), copy.getValue(), "Copy should have the same value.");
        assertNotSame(original, copy, "Copy should be a distinct memory instance.");
    }

    @Test
    @DisplayName("Test for Target Valid Boundary")
    void testEnemyTargetValidBoundary() {
        // Testing the exact maximum allowed boundary (100)
        assertDoesNotThrow(() -> {
            new ClearCondition(ClearConditionType.KILL_SLIMES, ClearCondition.MAX_ENEMIES_TARGET);
        }, "Constructor should accept the exact maximum allowed enemy target.");
    }

    @Test
    @DisplayName("Tests for target value too high")
    void testEnemyTargetThrowsOnTooHighValue() {
        // Testing just above the boundary (101)
        IllegalArgumentException exceptionBoundary = assertThrows(
                IllegalArgumentException.class,
                () -> new ClearCondition(ClearConditionType.KILL_SLIMES, ClearCondition.MAX_ENEMIES_TARGET + 1)
        );
        assertNotNull(exceptionBoundary.getMessage());
        assertTrue(exceptionBoundary.getMessage().contains("too high"), "Should reject values just over the limit.");

        // Testing the creator's extreme case (300)
        IllegalArgumentException exceptionExtreme = assertThrows(
                IllegalArgumentException.class,
                () -> new ClearCondition(ClearConditionType.KILL_SLIMES, 300)
        );
        assertNotNull(exceptionExtreme.getMessage());
        assertTrue(exceptionExtreme.getMessage().contains("too high"), "Should reject extreme values like 300.");
    }

    @Test
    @DisplayName("Tests for consistency between NONE type and a set value")
    void testConsistencyThrowsInConstructor() {
        // Trying to create a NONE condition with a value of 5
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new ClearCondition(ClearConditionType.NONE, 5)
        );
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("Inconsistent"));
    }

    @Test
    @DisplayName("Tests for consistency on setValue")
    void testConsistencyThrowsInSetValue() {
        ClearCondition condition = new ClearCondition();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> condition.setValue(5)
        );
        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("Inconsistent"));

        assertEquals(0, condition.getValue());
    }

}