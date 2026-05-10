package ch.usi.inf.bsc.sa4.blockhop.utils;

import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.MapDimensions;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

///
/// Tests for the LevelValidator class.
///
@SpringBootTest
@DisplayName("In the LevelValidator class")
class LevelValidatorTest {

    /// The validator to test.
    @Autowired
    private LevelValidator validator;

    @Test
    @DisplayName("accepts up to three checkpoints within bounds")
    void acceptsUpToThreeCheckpointsWithinBounds() {
        final List<CheckpointPosition> checkpoints = List.of(
                new CheckpointPosition(0, 0),
                new CheckpointPosition(1, 1),
                new CheckpointPosition(2, 2)
        );

        Assertions.assertDoesNotThrow(() -> validator.checkpointsAreValid(
                checkpoints,
                new ClearCondition(ClearConditionType.NONE, 0),
                new MapDimensions(10, 10)));
    }

    @Test
    @DisplayName("rejects more than three checkpoints")
    void rejectsMoreThanThreeCheckpoints() {
        final List<CheckpointPosition> checkpoints = List.of(
                new CheckpointPosition(0, 0),
                new CheckpointPosition(1, 1),
                new CheckpointPosition(2, 2),
                new CheckpointPosition(3, 3)
        );

        Assertions.assertThrows(IllegalArgumentException.class, () -> validator.checkpointsAreValid(
                checkpoints,
                new ClearCondition(ClearConditionType.NONE, 0),
                new MapDimensions(10, 10)));
    }

    @Test
    @DisplayName("rejects checkpoints when clear condition is set")
    void rejectsCheckpointsWhenClearConditionIsSet() {
        final List<CheckpointPosition> checkpoints = List.of(new CheckpointPosition(0, 0));

        Assertions.assertThrows(IllegalStateException.class, () -> validator.checkpointsAreValid(
                checkpoints,
                new ClearCondition(ClearConditionType.KILL_ENEMIES, 1),
                new MapDimensions(10, 10)));
    }

    @Test
    @DisplayName("rejects checkpoint positions outside map width")
    void rejectsCheckpointPositionOutsideMapWidth() {
        final List<CheckpointPosition> checkpoints = List.of(new CheckpointPosition(5, 0));

        Assertions.assertThrows(IllegalArgumentException.class, () -> validator.checkpointsAreValid(
                checkpoints,
                new ClearCondition(ClearConditionType.NONE, 0),
                new MapDimensions(5, 5)));
    }

    @Test
    @DisplayName("rejects checkpoint positions outside map height")
    void rejectsCheckpointPositionOutsideMapHeight() {
        final List<CheckpointPosition> checkpoints = List.of(new CheckpointPosition(0, 5));

        Assertions.assertThrows(IllegalArgumentException.class, () -> validator.checkpointsAreValid(
                checkpoints,
                new ClearCondition(ClearConditionType.NONE, 0),
                new MapDimensions(5, 5)));
    }
}
