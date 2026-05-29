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