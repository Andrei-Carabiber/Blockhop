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

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

///
/// Represents the visual theme of a level.
///

public enum LevelTheme {
    GROUND,
    DIRT,
    SAND,
    SNOW,
    STONE,
    CASTLE;

    /// converts a comma separated string of themes into a list of LevelTheme
    ///
    /// @param  value a string containing the comma separated themes
    ///
    /// @spec.requires nothing
    /// @spec.effects nothing
    /// @return a list of LevelTheme representing the themes in the string,
    ///         if empty the list will contain all themes
    /// @throws IllegalArgumentException if a theme in the string is not a valid theme
    public static List<LevelTheme> fromCommaSeparated(final String value) {

        return value == null || value.isBlank()
                ?  List.of(values())
                : Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(LevelTheme::valueOf)
                .collect(Collectors.toList());
    }
}