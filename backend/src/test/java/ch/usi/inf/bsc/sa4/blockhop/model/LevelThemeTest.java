package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

///
/// Tests for the LevelTheme enum.
///
@DisplayName("In the LevelTheme enum")
class LevelThemeTest {

    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        Assertions.assertNotNull(LevelTheme.GROUND);
    }

    ///
    /// Tests for fromCommaSeparated(String).
    ///
    @Nested
    @DisplayName("fromCommaSeparated()")
    class FromCommaSeparated {

        @Test
        @DisplayName("returns all themes when value is blank")
        void returnsAllThemesWhenBlank() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("   ");
            Assertions.assertEquals(List.of(LevelTheme.values()), result);
        }

        @Test
        @DisplayName("returns all themes when value is empty string")
        void returnsAllThemesWhenEmpty() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("");
            Assertions.assertEquals(List.of(LevelTheme.values()), result);
        }

        @Test
        @DisplayName("returns a single theme when given one value")
        void returnsSingleTheme() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("GROUND");
            Assertions.assertEquals(List.of(LevelTheme.GROUND), result);
        }

        @Test
        @DisplayName("returns multiple themes when given comma separated values")
        void returnsMultipleThemes() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("GROUND,SNOW,DIRT");
            Assertions.assertEquals(List.of(LevelTheme.GROUND, LevelTheme.SNOW, LevelTheme.DIRT), result);
        }

        @Test
        @DisplayName("trims whitespace around theme names")
        void trimsWhitespace() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("GROUND , SNOW , DIRT");
            Assertions.assertEquals(List.of(LevelTheme.GROUND, LevelTheme.SNOW, LevelTheme.DIRT), result);
        }

        @Test
        @DisplayName("ignores empty entries from double commas")
        void ignoresEmptyEntries() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("GROUND,,SNOW");
            Assertions.assertEquals(List.of(LevelTheme.GROUND, LevelTheme.SNOW), result);
        }

        @Test
        @DisplayName("throws when a theme name is invalid")
        void throwsOnInvalidTheme() {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> LevelTheme.fromCommaSeparated("GROUND,INVALID"));
        }

        @Test
        @DisplayName("returns all 6 themes when given all values explicitly")
        void returnsAllSixThemesExplicitly() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("GROUND,DIRT,SAND,SNOW,STONE,CASTLE");
            Assertions.assertEquals(6, result.size());
        }

        @Test
        @DisplayName("result contains exactly the themes specified")
        void resultContainsExactlySpecifiedThemes() {
            final List<LevelTheme> result = LevelTheme.fromCommaSeparated("SAND,CASTLE");
            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.contains(LevelTheme.SAND)),
                    () -> Assertions.assertTrue(result.contains(LevelTheme.CASTLE)),
                    () -> Assertions.assertEquals(2, result.size()));
        }
    }
}