package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;
import java.util.Optional;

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
) {}