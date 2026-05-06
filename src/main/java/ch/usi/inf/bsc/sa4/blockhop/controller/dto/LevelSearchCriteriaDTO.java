package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;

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
        int minClearRate,
        int maxClearRate,
        int minAttempts,
        int maxAttempts,
        LevelTheme theme,
        String q,
        int maxResult
) {
}
