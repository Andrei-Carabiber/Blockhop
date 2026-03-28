package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;

public record CompleteAttemptDto(
        String levelId,
        LocalDateTime endedAt,
        boolean reachedEndGate,
        int coinsCollected,
        int snailsKilled,
        int slimesKilled,
        int boxesBroken
) {}