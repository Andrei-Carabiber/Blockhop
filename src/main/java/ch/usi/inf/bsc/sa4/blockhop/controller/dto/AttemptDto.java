package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.time.LocalDateTime;

public record AttemptDto(
        String id,
        String userId,
        String levelId,
        boolean completed,
        LocalDateTime startedAt,
        LocalDateTime endedAt
) {}
