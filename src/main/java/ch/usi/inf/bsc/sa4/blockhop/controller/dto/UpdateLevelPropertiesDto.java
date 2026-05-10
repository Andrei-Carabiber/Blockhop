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
    /// The maximum number of checkpoints allowed in a level.
    /* default */static final int MAX_CHECKPOINTS = 3;

    public UpdateLevelPropertiesDto {
        if (checkpoints != null) {
            checkpoints = List.copyOf(checkpoints);
            if (checkpoints.size() > MAX_CHECKPOINTS) {
                throw new IllegalArgumentException("Level cannot have more than 3 checkpoints.");
            }
            for (final CheckpointPosition checkpoint : checkpoints) {
                if (checkpoint.x() < 0 || checkpoint.y() < 0) {
                    throw new IllegalArgumentException("Checkpoint position coordinates cannot be negative.");
                }
            }
        }
    }
}