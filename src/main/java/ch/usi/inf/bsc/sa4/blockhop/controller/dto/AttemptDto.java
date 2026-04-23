package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;
import java.util.Optional;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;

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
}}