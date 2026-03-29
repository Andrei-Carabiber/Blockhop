package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

public record UserStatsDto(
    String userId,
    int levelsPlayed, 
    int levelsCompleted
) {}