package ch.usi.inf.bsc.sa4.blockhop.utils;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;

import java.util.Locale;

/// Utility class for level validation and creation helpers
public final class LevelValidationUtils {

    /// Private constructor to prevent instantiation
    private LevelValidationUtils() {
        // Utility class
    }

    /// Create a clearCondition from type and value
    ///
    /// @param type  the type of the clearCondition
    /// @param value the value of the clearCondition
    /// @return the corresponding ClearCondition object
    /// @throws IllegalArgumentException when type is not valid clearConditionType
    public static ClearCondition createClearCondition(final String type, final int value) {
        if (type == null) {
            throw new IllegalArgumentException("Clear condition type cannot be null");
        }
        try {
            final ClearConditionType clearConditionType = ClearConditionType.valueOf(type.toUpperCase(Locale.ENGLISH));
            return new ClearCondition(clearConditionType, value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid clear condition type: " + type, e);
        }
    }

    /// Validates that the given theme string matches a known LevelTheme value.
    ///
    /// @param theme the theme string to validate
    /// @throws IllegalArgumentException if the theme is not valid
    public static void validateTheme(final String theme) {
        try {
            LevelTheme.valueOf(theme);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid theme: " + theme, e);
        }
    }
}