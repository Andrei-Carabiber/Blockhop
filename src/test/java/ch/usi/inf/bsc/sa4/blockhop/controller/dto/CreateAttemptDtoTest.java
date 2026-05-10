package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/// Tests for CreateAttemptDto.
@DisplayName("In the CreateAttemptDto class")
class CreateAttemptDtoTest {

    @Test
    @DisplayName("stores the provided checkpoint index")
    void storesCheckpointIndex() {
        final CreateAttemptDto dto = new CreateAttemptDto(2);
        Assertions.assertEquals(Integer.valueOf(2), dto.startedFromCheckpoint());
    }

    @Test
    @DisplayName("accepts null to represent spawn")
    void acceptsNullCheckpoint() {
        final CreateAttemptDto dto = new CreateAttemptDto(null);
        Assertions.assertNull(dto.startedFromCheckpoint());
    }

    @Test
    @DisplayName("two DTOs with the same value are equal")
    void equalDtosAreEqual() {
        final CreateAttemptDto a = new CreateAttemptDto(0);
        final CreateAttemptDto b = new CreateAttemptDto(0);
        Assertions.assertAll(
                () -> Assertions.assertEquals(a, b),
                () -> Assertions.assertEquals(a.hashCode(), b.hashCode())
        );
    }
}
