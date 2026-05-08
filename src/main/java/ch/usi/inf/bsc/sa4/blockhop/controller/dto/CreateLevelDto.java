package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.List;

import org.jspecify.annotations.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;

public record CreateLevelDto(
    @Nullable String id,
    String title,
    String description,
    ClearConditionDto clearCondition,
    @Nullable String theme,
    @Nullable List<CheckpointPosition> checkpoints
) {}
