package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSearchCriteriaDTO;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;


///
/// Tests for the LevelSearchService class.
///
@SpringBootTest
@DisplayName("In the Level Service class")
public class LevelSearchServiceTest {


    ///
    /// The LevelRepository instance.
    ///
    @MockitoBean
    private LevelRepository levelRepository;

    ///
    /// The LevelSearchService instance.
    ///
    @Autowired
    private LevelSearchService levelSearchService;


    /// A sample user ID used throughout the test suites.
    private static final String USER_ID = "User1";

    /// level with theme ground
    private Level groundLevel;
    /// level with theme snow
    private Level snowLevel;
    /// level with theme dirt
    private Level dirtLevel;

    // Mock Database
    @BeforeEach
    void setUp() {
        groundLevel = new Level("Ground Level", USER_ID, "A ground level", new WorldLayer(), new ObjectLayer(), new ClearCondition(), List.of());
        snowLevel   = new Level("Snow Level",   USER_ID, "A snow level",   new WorldLayer(), new ObjectLayer(), new ClearCondition(),  List.of());
        dirtLevel   = new Level("Dirt Level",   USER_ID, "A dirt level",   new WorldLayer(), new ObjectLayer(), new ClearCondition(),  List.of());

        groundLevel.setTheme("GROUND");
        snowLevel.setTheme("SNOW");
        dirtLevel.setTheme("DIRT");
    }

    ///
    /// Test class for searchLevels(LevelSearchCriteriaDTO)
    /// and pickRandomMatch(LevelSearchCriteriaDTO, long)
    ///
    @Nested
    @DisplayName("When searching levels")
    class WhenSearchingLevels {




        @Test
        @DisplayName("it should return all levels when no filter is active")
        void itShouldReturnAllLevelsWithDefaultCriteria() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel, snowLevel, dirtLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND, LevelTheme.SNOW, LevelTheme.DIRT),
                    "", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertEquals(3, result.size());
        }

        @Test
        @DisplayName("it should filter levels by theme")
        void itShouldFilterByTheme() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel, snowLevel, dirtLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(1, result.size()),
                    () -> Assertions.assertEquals("GROUND", result.getFirst().getTheme()));
        }

        @Test
        @DisplayName("it should return empty list when no levels match the theme")
        void itShouldReturnEmptyWhenNoThemeMatches() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel, snowLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.DIRT),
                    "", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("it should use '.*' regex when query is blank")
        void itShouldUseMatchAllRegexWhenQueryIsBlank() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.eq(".*"),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "  ", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertEquals(1, result.size());
            Mockito.verify(levelRepository).getLevelsBySearchCriteria(
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.eq(".*"),
                    ArgumentMatchers.anyInt());
        }

        @Test
        @DisplayName("it should pass query string to repository when not blank")
        void itShouldPassQueryToRepositoryWhenNotBlank() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.eq("ground"),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "ground", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertEquals(1, result.size());
            Mockito.verify(levelRepository).getLevelsBySearchCriteria(
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.eq("ground"),
                    ArgumentMatchers.anyInt());
        }

        @Test
        @DisplayName("it should return empty list when repository returns empty")
        void itShouldReturnEmptyWhenRepositoryReturnsEmpty() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of());

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 200);

            final List<Level> result = levelSearchService.searchLevels(criteria);

            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("it should respect maxResult parameter")
        void itShouldRespectMaxResult() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.eq(1)))
                    .thenReturn(List.of(groundLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 1);

            levelSearchService.searchLevels(criteria);

            Mockito.verify(levelRepository).getLevelsBySearchCriteria(
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyDouble(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.anyLong(),
                    ArgumentMatchers.anyString(),
                    ArgumentMatchers.eq(1));
        }

        @Test
        @DisplayName("it should throw when minClearRate is negative")
        void itShouldThrowWhenMinClearRateIsNegative() {
            Assertions.assertThrows(IllegalArgumentException.class, () ->
                    levelSearchService.searchLevels(new LevelSearchCriteriaDTO(
                            -0.1, 1.0, 0, Long.MAX_VALUE,
                            List.of(LevelTheme.GROUND), "", 200)));
        }

        @Test
        @DisplayName("it should throw when maxClearRate is greater than 1")
        void itShouldThrowWhenMaxClearRateIsGreaterThanOne() {
            Assertions.assertThrows(IllegalArgumentException.class, () ->
                    levelSearchService.searchLevels(new LevelSearchCriteriaDTO(
                            0.0, 1.1, 0, Long.MAX_VALUE,
                            List.of(LevelTheme.GROUND), "", 200)));
        }

        @Test
        @DisplayName("it should throw when minAttempts is negative")
        void itShouldThrowWhenMinAttemptsIsNegative() {
            Assertions.assertThrows(IllegalArgumentException.class, () ->
                    levelSearchService.searchLevels(new LevelSearchCriteriaDTO(
                            0.0, 1.0, -1, Long.MAX_VALUE,
                            List.of(LevelTheme.GROUND), "", 200)));
        }

        @Test
        @DisplayName("it should throw when maxResult is less than or equal to 0")
        void itShouldThrowWhenMaxResultIsNotPositive() {
            Assertions.assertThrows(IllegalArgumentException.class, () ->
                    levelSearchService.searchLevels(new LevelSearchCriteriaDTO(
                            0.0, 1.0, 0, Long.MAX_VALUE,
                            List.of(LevelTheme.GROUND), "", 0)));
        }



        @Test
        @DisplayName("it should return empty when no levels match")
        void itShouldReturnEmptyOptionalWhenNoMatch() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of());

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 200);

            final Optional<Level> result = levelSearchService.pickRandomMatch(criteria, 42L);

            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("it should return a level when matches exist")
        void itShouldReturnLevelWhenMatchesExist() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 200);

            final Optional<Level> result = levelSearchService.pickRandomMatch(criteria, 42L);

            Assertions.assertTrue(result.isPresent());
        }

        @Test
        @DisplayName("it should return the same level for the same seed")
        void itShouldReturnSameLevelForSameSeed() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel, snowLevel, dirtLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND, LevelTheme.SNOW, LevelTheme.DIRT),
                    "", 200);

            final Optional<Level> first  = levelSearchService.pickRandomMatch(criteria, 99L);
            final Optional<Level> second = levelSearchService.pickRandomMatch(criteria, 99L);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(first.isPresent()),
                    () -> Assertions.assertTrue(second.isPresent()),
                    () -> Assertions.assertEquals(first.get().getTitle(), second.get().getTitle()));
        }

        @Test
        @DisplayName("it should return a level that belongs to the result list")
        void itShouldReturnLevelFromResultList() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel, snowLevel, dirtLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND, LevelTheme.SNOW, LevelTheme.DIRT),
                    "", 200);

            final Optional<Level> result = levelSearchService.pickRandomMatch(criteria, 7L);

            Assertions.assertTrue(
                    List.of("Ground Level", "Snow Level", "Dirt Level")
                            .contains(result.get().getTitle()));
        }

        @Test
        @DisplayName("it should return the only level when list has one element")
        void itShouldReturnOnlyLevelWhenListHasOneElement() {
            Mockito.when(levelRepository.getLevelsBySearchCriteria(
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyDouble(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyLong(),
                            ArgumentMatchers.anyString(),
                            ArgumentMatchers.anyInt()))
                    .thenReturn(List.of(groundLevel));

            final LevelSearchCriteriaDTO criteria = new LevelSearchCriteriaDTO(
                    0.0, 1.0, 0, Long.MAX_VALUE,
                    List.of(LevelTheme.GROUND),
                    "", 200);

            final Optional<Level> result = levelSearchService.pickRandomMatch(criteria, 0L);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.isPresent()),
                    () -> Assertions.assertEquals("Ground Level", result.get().getTitle()));
        }
    }
}
