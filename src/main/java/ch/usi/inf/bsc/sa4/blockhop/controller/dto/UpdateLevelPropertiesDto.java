package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import com.mongodb.lang.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import java.util.List;

public record UpdateLevelPropertiesDto(
        String newTitle,
        String newDescription,
        ClearConditionDto newCondition,
        @Nullable String theme,
        @Nullable List<CheckpointPosition> checkpoints
) {
    public UpdateLevelPropertiesDto {
        if (checkpoints != null) {
            if (checkpoints.size() > 3) {
                throw new IllegalArgumentException("Level cannot have more than 3 checkpoints.");
            }
            for (CheckpointPosition checkpoint : checkpoints) {
                if (checkpoint.x() < 0 || checkpoint.y() < 0) {
                    throw new IllegalArgumentException("Checkpoint position coordinates cannot be negative.");
                }
            }
        }
    }
}