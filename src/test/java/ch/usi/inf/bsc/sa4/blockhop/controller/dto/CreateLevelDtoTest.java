package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;

/// Tests for CreateLevelDto.
@DisplayName("In the CreateLevelDto class")
class CreateLevelDtoTest {

    private CreateLevelDto createLevelDto(final ClearConditionDto clearCondition, @Nullable final List<CheckpointPosition> checkpoints) {
        return new CreateLevelDto(null, "Title", "Description", clearCondition, "Theme", checkpoints);
    }

    @Test
    @DisplayName("should throw an IllegalArgumentException when the level has checkpoints and a clear condition")
    void checkpointsAndClearCondition() {
        final List<CheckpointPosition> checkpoints = new ArrayList<>(1);
        checkpoints.add(new CheckpointPosition(0, 0));
        final ClearConditionDto clearCondition = new ClearConditionDto("COINS", 10);
        Assertions.assertThrows(IllegalArgumentException.class, () -> createLevelDto(clearCondition, checkpoints));
    }

    @Test
    @DisplayName("should accept null checkpoints")
    void nullCheckpoints() {
        final ClearConditionDto clearCondition = new ClearConditionDto("NONE", 0);
        Assertions.assertDoesNotThrow(() -> createLevelDto(clearCondition, null));
    }

    @Test
    @DisplayName("should accept empty checkpoints with a clear condition")
    void emptyCheckpointsWithClearCondition() {
        final ClearConditionDto clearCondition = new ClearConditionDto("COLLECT_COINS", 10);
        Assertions.assertDoesNotThrow(() -> createLevelDto(clearCondition, new ArrayList<>()));
    }

    @Test
    @DisplayName("should accept checkpoints with a NONE clear condition")
    void checkpointsWithNoneClearCondition() {
        final List<CheckpointPosition> checkpoints = new ArrayList<>();
        checkpoints.add(new CheckpointPosition(0, 0));
        final ClearConditionDto clearCondition = new ClearConditionDto("NONE", 0);
        Assertions.assertDoesNotThrow(() -> createLevelDto(clearCondition, checkpoints));
    }

    @Test
    @DisplayName("should accept lowercase clear condition type")
    void lowercaseClearConditionType() {
        final List<CheckpointPosition> checkpoints = new ArrayList<>();
        checkpoints.add(new CheckpointPosition(0, 0));
        final ClearConditionDto clearCondition = new ClearConditionDto("collect_coins", 10);
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> createLevelDto(clearCondition, checkpoints));
    }
}