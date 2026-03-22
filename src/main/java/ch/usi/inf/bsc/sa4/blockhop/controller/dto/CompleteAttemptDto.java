package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;

public record CompleteAttemptDto(
        String userId,
        String levelId,
        LocalDateTime endedAt
) {
}

