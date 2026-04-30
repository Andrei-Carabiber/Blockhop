package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Objects;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

///
/// Tests for the ClearCondition class.
///
@DisplayName("In the ClearCondition class")
class ClearConditionTest { /* default */

    ///
    /// The ClearCondition object to get MAX_ENEMIES_TARGET.
    ///
    private final ClearCondition clearCondition = new ClearCondition();

    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        // This test ensures the class is not considered to have zero tests
        Assertions.assertNotNull(new Object(), "Mock test to prevent 0 tests warning");
    }

    ///
    /// Tests for the ClearCondition constructor.
    ///
    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests { /* default */
        @Test
        @DisplayName("Setting type NONE should reset value to 0")
        void testNoneTypeResetsValue() {
            final ClearCondition condition = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
            condition.setType(ClearConditionType.NONE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(ClearConditionType.NONE, condition.getType(), "Type should be NONE after update."),
                    () -> Assertions.assertEquals(0, condition.getValue(), "Value should be reset to 0 when type is NONE.")
            );
        }

        @Test
        @DisplayName("Tests the default constructor for normal behavior.")
        void testDefaultConstructorSuccess() {
            Assertions.assertDoesNotThrow((Executable) ClearCondition::new, "Default constructor should create an object without throwing exceptions.");
        }


        @Test
        @DisplayName("Tests the parameterized constructor with valid inputs (Positive Value).")
        void testParameterizedConstructorValidPositive() {
            Assertions.assertDoesNotThrow(() -> new ClearCondition(ClearConditionType.COLLECT_COINS, 5),
                    "Constructor should accept a valid type and a positive value.");
        }

        @Test
        @DisplayName("Tests the parameterized constructor with a valid Boundary Value (0).")
        void testParameterizedConstructorValidBoundary() {
            Assertions.assertDoesNotThrow(() -> new ClearCondition(ClearConditionType.KILL_SLIMES, 0),
                    "Constructor should accept a valid type and a boundary value of 0.");
        }

        @Test
        @DisplayName("Tests Exceptional Behavior: Negative value.")
        void testParameterizedConstructorThrowsOnNegativeValue() {
            final IllegalArgumentException exception = Assertions.assertThrows(
                    IllegalArgumentException.class,
                    () -> new ClearCondition(ClearConditionType.BREAK_BOXES, -1)
            );
            Assertions.assertEquals("Clear condition value cannot be negative.", exception.getMessage());
        }

        @Test
        @DisplayName("Test for Target Valid Boundary")
        void testEnemyTargetValidBoundary() {
            // Testing the exact maximum allowed boundary (100)
            Assertions.assertDoesNotThrow(() -> new ClearCondition(ClearConditionType.KILL_SLIMES, clearCondition.getMaxEnemyTarget()),
                    "Constructor should accept the exact maximum allowed enemy target.");
        }

        @Test
        @DisplayName("Tests for target value too high")
        void testEnemyTargetThrowsOnTooHighValue() {

            Assertions.assertAll(
                () -> {
                    // Testing just above the boundary (101)
                    final IllegalArgumentException exceptionBoundary = Assertions.assertThrows(
                            IllegalArgumentException.class,
                            () -> {
                                ClearCondition _ = new ClearCondition(ClearConditionType.KILL_SLIMES, clearCondition.getMaxEnemyTarget() + 1);
                            } 
                    );
               
                    final String message = Objects.requireNonNull(
                            exceptionBoundary.getMessage(),
                            "Message should not be null"
                    );
        
                    Assertions.assertTrue(message.contains("too high"), "Should reject values just over the limit.");
                }
            );

        }

        @Test
        @DisplayName("Tests for target value extremely high")
        void testEnemyTargetThrowsOnExtremelyHighValue() {

            Assertions.assertAll(
                () -> {
                    // Testing the creator's extreme case (300)
                    final IllegalArgumentException exceptionExtreme = Assertions.assertThrows(
                            IllegalArgumentException.class,
                            () -> {
                                ClearCondition _ = new ClearCondition(ClearConditionType.KILL_SLIMES, 300);
                            }
                    );
                    
                    final String message = Objects.requireNonNull(
                        exceptionExtreme.getMessage(),
                        "Message should not be null"
                    );
                    
                    Assertions.assertTrue(message.contains("too high"), "Should reject extreme values like 300.");
                }
            );
        }

        @Test
        @DisplayName("Tests for consistency between NONE type and a set value")
        void testConsistencyThrowsInConstructor() {

            Assertions.assertAll(
                () -> {
                    // Trying to create a NONE condition with a value of 5
                    final IllegalArgumentException exception = Assertions.assertThrows(
                            IllegalArgumentException.class,
                            () -> {
                                ClearCondition _ = new ClearCondition(ClearConditionType.NONE, 5);
                            }
                    );
        
                    final String message = Optional.ofNullable(exception.getMessage()).orElse("");
        
                    Assertions.assertAll(
                            () -> Assertions.assertNotNull(message, "Message should not be null"),
                            () -> Assertions.assertTrue(message.contains("Inconsistent"))
                    );
                }
            );
        }

        @Test
        @DisplayName("Tests for copy constructor")
        void testCopyConstructorSuccess() {
            final ClearCondition original = new ClearCondition(ClearConditionType.KILL_SLIMES, 15);
            final ClearCondition copy = new ClearCondition(original);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(original.getType(), copy.getType(), "Copy should have the same type."),
                    () -> Assertions.assertEquals(original.getValue(), copy.getValue(), "Copy should have the same value."),
                    () -> Assertions.assertNotSame(original, copy, "Copy should be a distinct memory instance.")
            );
        }
    }

    /**
     * Tests for the ClearCondition getter and setter methods.
     */
    @Nested
    @DisplayName("Getter and Setter Tests")
    class GetterSetterTests { /* default */

        @Test
        @DisplayName("Tests the getters and setters with normal, valid positive values.")
        void testSetAndGetValidPositive() {
            final ClearCondition condition = new ClearCondition();
            condition.setType(ClearConditionType.COLLECT_COINS);
            condition.setValue(10);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(ClearConditionType.COLLECT_COINS, condition.getType(), "getType should return the updated type."),
                    () -> Assertions.assertEquals(10, condition.getValue(), "getValue should return the updated positive value.")
            );
        }

        @Test
        @DisplayName("Tests the setter with a valid Boundary Value (0).")
        void testSetValueValidBoundary() {
            final ClearCondition condition = new ClearCondition(ClearConditionType.KILL_SNAILS, 5);
            condition.setValue(0);

            Assertions.assertEquals(0, condition.getValue(), "getValue should return the updated boundary value 0.");
        }

        /// The specification says it should throw IllegalArgumentException.
        @Test
        @DisplayName("Tests Exceptional Behavior: Setting a negative value.")
        void testSetValueThrowsOnNegativeValue() {
            final ClearCondition condition = new ClearCondition(ClearConditionType.BREAK_BOXES, 5);

            Assertions.assertAll(
                () -> {
                    final IllegalArgumentException exception = Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> condition.setValue(-5)
                    );

                    Assertions.assertEquals("Clear condition value cannot be negative.", exception.getMessage());
                    Assertions.assertEquals(5, condition.getValue(), "The value should remain unchanged after a failed update attempt.");
                }
            );
        }

        @Test
        @DisplayName("Tests for consistency on setValue")
        void testConsistencyThrowsInSetValue() {
            final ClearCondition condition = new ClearCondition();

            Assertions.assertAll("Consistency checks",
                () -> {
                    final IllegalArgumentException exception = Assertions.assertThrows(
                        IllegalArgumentException.class,
                        () -> condition.setValue(5)
                    );
                    final String message = Optional.ofNullable(exception.getMessage()).orElse("");
                    Assertions.assertTrue(message.contains("Inconsistent"), "Message should contain 'Inconsistent'");
                },
                () -> Assertions.assertEquals(0, condition.getValue(), "Value should remain 0")
            );
        }
    }

    ///
    /// Tests for the utility methods.
    ///
    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests { /* default */

        @Test
        @DisplayName("Test on `equals()` for equality")
        void testEquals() {
            final ClearCondition baseCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);

            // Equality: Same type and same value
            final ClearCondition sameCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
            Assertions.assertEquals(baseCondition, sameCondition, "Objects with the exact same type and value should be equal.");

        }

        @Test
        @DisplayName("Test on `equals()` for inequality by type")
        void testInequalityByType() {
            final ClearCondition baseCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);

            // Inequality: Different type
            final ClearCondition differentType = new ClearCondition(ClearConditionType.KILL_SLIMES, 10);
            Assertions.assertNotEquals(baseCondition, differentType, "Objects with different types should NOT be equal.");

        }

        @Test
        @DisplayName("Test on `equals()` for inequality by value")
        void testInequalityByValue() {
            final ClearCondition baseCondition = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);

            // Inequality: Different value
            final ClearCondition differentValue = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);
            Assertions.assertNotEquals(baseCondition, differentValue, "Objects with different values should NOT be equal.");
        }

        @Test
        @DisplayName("Tests on `equals()` and `hashCode`")
        void testEqualsAndHashCode() {
            final ClearCondition condition1 = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
            final ClearCondition condition2 = new ClearCondition(ClearConditionType.COLLECT_COINS, 10);
            final ClearCondition condition3 = new ClearCondition(ClearConditionType.KILL_SLIMES, 10);
            final ClearCondition condition4 = new ClearCondition(ClearConditionType.COLLECT_COINS, 5);

            Assertions.assertAll(
                    // Reflexivity
                    () -> Assertions.assertEquals(condition1, condition1, "An object should be equal to itself."),

                    // Symmetry and Equality
                    () -> Assertions.assertEquals(condition1, condition2, "Two objects with the same type and value should be equal."),
                    () -> Assertions.assertEquals(condition1.hashCode(), condition2.hashCode(), "Equal objects must have the same hash code."),

                    // Inequality
                    () -> Assertions.assertNotEquals(condition1, condition3, "Objects with different types should not be equal."),
                    () -> Assertions.assertNotEquals(condition1, condition4, "Objects with different values should not be equal."),
                    () -> Assertions.assertNotEquals(new Object(), condition1, "Object should not be equal to a different class type.")
            );
        }

        @Test
        @DisplayName("Tests on `toString`")
        void testToString() {
            final ClearCondition condition = new ClearCondition(ClearConditionType.BREAK_BOXES, 42);
            final String expected = "ClearCondition{type=BREAK_BOXES, value=42}";

            Assertions.assertEquals(expected, condition.toString(), "toString should correctly format the type and value.");
        }
    }
}