package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClearConditionTests {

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
}