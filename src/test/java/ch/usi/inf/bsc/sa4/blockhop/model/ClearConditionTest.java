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
}