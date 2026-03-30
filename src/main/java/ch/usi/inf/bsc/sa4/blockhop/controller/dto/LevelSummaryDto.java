package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

public record LevelSummaryDto(
    String id,
    String title,
    String creatorName,
    boolean published,
    int playersPlayed,
    int playersCompleted,
    double clearRate,
    String thumbnailUrl
) {}