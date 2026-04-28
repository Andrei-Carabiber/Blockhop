package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.jspecify.annotations.Nullable;

public record CreateLevelDto(
    @Nullable String id,
    String title,
    String description,
    ClearConditionDto clearCondition,
    @Nullable String theme
) {}
