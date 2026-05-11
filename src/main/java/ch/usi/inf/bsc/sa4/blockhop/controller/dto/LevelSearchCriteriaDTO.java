package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;

import java.util.List;

/// Data Transfer Object containing the data needed to play a level.
///
/// @param minClearRate   the minimum of the ratio of completions to attempts
/// @param maxClearRate   the maximum of the ratio of completions to attempts
/// @param minAttempts    the minimum attempts
/// @param maxAttempts    the maximum attempts
/// @param theme          the visual theme of the level
/// @param q              the free-text query for description
/// @param maxResult      the maximum number of levels to return
/// @spec.requires each min value to be less than or equal to
///                the respective max value, and non-negative
/// @spec.modifies nothing
/// @spec.effects  provides level search criteria data for API
///                /levels/search and /levels/search/random endpoints
public record LevelSearchCriteriaDTO(
        double minClearRate,
        double maxClearRate,
        long minAttempts,
        long maxAttempts,
        List<LevelTheme> theme,
        String q,
        int maxResult
) {

    /// maximum number of results
    private static final int MAX_RESULTS = 200;

    public LevelSearchCriteriaDTO {
        if (minClearRate < 0 || maxClearRate > 1){
            throw new IllegalArgumentException("Clear rate must be between 0 and 1");
        }
        if (minClearRate > maxClearRate) {
            throw new IllegalArgumentException("minClearRate must be <= maxClearRate");
        }
        if (minAttempts < 0) {
            throw new IllegalArgumentException("minAttempts must be non-negative");
        }
        if (minAttempts > maxAttempts) {
            throw new IllegalArgumentException("minAttempts must be <= maxAttempts");
        }
        if (maxResult <= 0) {
            throw new IllegalArgumentException("maxResult must be positive");
        }
        if (maxResult > MAX_RESULTS){
            maxResult = MAX_RESULTS;
        }

        // Defensive copy
        theme = theme != null ? List.copyOf(theme) : List.of();
    }

    /// method to retrieve strings from LevelTheme
    public List<String> themeNames() {
        return theme.stream().map(LevelTheme::name).toList();
    }
}
