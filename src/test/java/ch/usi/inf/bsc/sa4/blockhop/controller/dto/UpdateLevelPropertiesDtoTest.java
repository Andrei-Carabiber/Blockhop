package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Assertions;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;

/// Tests for UpdateLevelPropertiesDto.
@DisplayName("In the UpdateLevelPropertiesDto class")
class UpdateLevelPropertiesDtoTest {

    private UpdateLevelPropertiesDto createUpdateLevelPropertiesDto(@Nullable final List<CheckpointPosition> checkpoints) {
        return new UpdateLevelPropertiesDto(
                "title",
                "description",
                new ClearConditionDto("NONE", 0),
                null,
                checkpoints);
    }

    @Test
    @DisplayName("should throw an IllegalArgumentException when the number of checkpoints is greater than 3")
    void tooManyCheckpoints() {
        final List<CheckpointPosition> checkpoints = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            checkpoints.add(new CheckpointPosition(0, 0));
        }
        Assertions.assertThrows(IllegalArgumentException.class, () -> createUpdateLevelPropertiesDto(checkpoints));
    }

    @Test
    @DisplayName("should throw when a checkpoint has a negative x coordinate")
    void negativeXCoordinate() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            checkpoints.add(new CheckpointPosition(-1, 0));
            createUpdateLevelPropertiesDto(checkpoints);
        });
    }

    @Test
    @DisplayName("should throw when a checkpoint has a negative y coordinate")
    void negativeYCoordinate() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            checkpoints.add(new CheckpointPosition(0, -1));
            createUpdateLevelPropertiesDto(checkpoints);
        });
    }

    @Test
    @DisplayName("should accept null checkpoints")
    void nullCheckpoints() {
        Assertions.assertDoesNotThrow(() -> createUpdateLevelPropertiesDto(null));
    }

    @Test
    @DisplayName("should accept an empty checkpoints list")
    void emptyCheckpoints() {
        Assertions.assertDoesNotThrow(() -> createUpdateLevelPropertiesDto(new ArrayList<>()));
    }

    @Test
    @DisplayName("should accept up to 3 valid checkpoints")
    void exactlyThreeValidCheckpoints() {
        final List<CheckpointPosition> checkpoints = new ArrayList<>();
        checkpoints.add(new CheckpointPosition(0, 0));
        checkpoints.add(new CheckpointPosition(1, 1));
        checkpoints.add(new CheckpointPosition(2, 2));

        final UpdateLevelPropertiesDto dto = createUpdateLevelPropertiesDto(checkpoints);
        Assertions.assertEquals(3, Objects.requireNonNull(dto.checkpoints()).size());
    }
}