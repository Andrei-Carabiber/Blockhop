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