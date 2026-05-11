package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.List;

import org.jspecify.annotations.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;

public record CreateLevelDto(
    @Nullable String id,
    String title,
    String description,
    ClearConditionDto clearCondition,
    @Nullable String theme,
    @Nullable List<CheckpointPosition> checkpoints
) {
    public CreateLevelDto {
        if (checkpoints != null) {
            checkpoints = List.copyOf(checkpoints);
        }
        if (checkpoints != null && !checkpoints.isEmpty()
                && clearCondition != null
                && clearCondition.type() != null
                && ClearConditionType.valueOf(clearCondition.type().toUpperCase()) != ClearConditionType.NONE) {
            throw new IllegalArgumentException("Level cannot have checkpoints if it has a ClearCondition.");
        }
    }
}
