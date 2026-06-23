package ch.usi.inf.bsc.sa4.blockhop.utils;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/// Tests for LevelValidationUtils.
@DisplayName("In the LevelValidationUtils class")
class LevelValidationUtilsTest {

    @Test
    @DisplayName("createClearCondition should throw when type is null")
    @SuppressWarnings("NullAway")
    void createClearConditionThrowsOnNullType() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> LevelValidationUtils.createClearCondition(null, 10));
    }

    @Test
    @DisplayName("createClearCondition should throw when type is unknown")
    void createClearConditionThrowsOnUnknownType() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> LevelValidationUtils.createClearCondition("NOT_A_TYPE", 10));
    }

    @Test
    @DisplayName("createClearCondition should accept lowercase type names")
    void createClearConditionAcceptsLowercase() {
        final ClearCondition cc = LevelValidationUtils.createClearCondition("none", 0);
        Assertions.assertEquals(ClearConditionType.NONE, cc.getType());
    }

    @Test
    @DisplayName("createClearCondition should accept uppercase type names")
    void createClearConditionAcceptsUppercase() {
        final ClearCondition cc = LevelValidationUtils.createClearCondition("NONE", 0);
        Assertions.assertEquals(ClearConditionType.NONE, cc.getType());
    }

    @Test
    @DisplayName("validateTheme should not throw on a valid theme")
    void validateThemeAcceptsValidTheme() {
        Assertions.assertDoesNotThrow(
                () -> LevelValidationUtils.validateTheme("GROUND"));
    }

    @Test
    @DisplayName("validateTheme should throw on an unknown theme")
    void validateThemeThrowsOnUnknownTheme() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> LevelValidationUtils.validateTheme("NOT_A_THEME"));
    }
}
