package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;
import java.util.Optional;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;

/// Data Transfer Object representing an attempt on a level.
///
/// @param id                the unique identifier of the attempt, if persisted
/// @param userId            the ID of the user making the attempt
/// @param levelId           the ID of the level being attempted
/// @param completed         whether the attempt has been completed
/// @param startedAt         the time the attempt started
/// @param endedAt           the time the attempt ended, if completed
/// @param coinsCollected    the number of coins collected during the attempt
/// @param snailsKilled      the number of snails killed during the attempt
/// @param slimesKilled      the number of slimes killed during the attempt
/// @param boxesBroken       the number of boxes broken during the attempt
/// @param metClearCondition whether the clear condition was met during the attempt
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides attempt data for API responses
///
public record AttemptDto(
        Optional<String> id,
        String userId,
        String levelId,
        boolean completed,
        LocalDateTime startedAt,
        Optional<LocalDateTime> endedAt,
        int coinsCollected,
        int snailsKilled,
        int slimesKilled,
        int boxesBroken,
        boolean metClearCondition
) {
    /// Creates an AttemptDto from an Attempt domain model.
    ///
    /// @param attempt          the attempt to map
    /// @param metClearCondition whether the clear condition was met
    /// @return the corresponding AttemptDto
    ///
    public static AttemptDto from(final Attempt attempt, final boolean metClearCondition) {
        return new AttemptDto(
                Optional.ofNullable(attempt.getId()),
                attempt.getUserId(),
                attempt.getLevelId(),
                attempt.isCompleted(),
                attempt.getStartedAt(),
                attempt.getEndedAt(),
                attempt.getCoinsCollected(),
                attempt.getSnailsKilled(),
                attempt.getSlimesKilled(),
                attempt.getBoxesBroken(),
                metClearCondition
        );
    }
}