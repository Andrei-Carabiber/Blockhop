package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;

/// Tests for UpdateLevelPropertiesDto.
@DisplayName("In the UpdateLevelPropertiesDto class")
class UpdateLevelPropertiesDtoTest {

    private UpdateLevelPropertiesDto createUpdateLevelPropertiesDto(final List<CheckpointPosition> checkpoints) {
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
}