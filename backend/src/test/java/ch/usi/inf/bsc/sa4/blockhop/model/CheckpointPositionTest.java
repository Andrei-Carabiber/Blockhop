package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Assertions;

import java.util.stream.Stream;

///
/// Tests for the CheckpointPosition class.
/// 
@DisplayName("In the CheckpointPosition class")
class CheckpointPositionTest {
    
    ///
    /// Provide test data for the CheckpointPosition(int x, int y) constructor.
    ///
    private static Stream<Arguments> constructorTestProvider() {
        return Stream.of(
                Arguments.of(-10,0),
                Arguments.of(1,-10),
                Arguments.of(-1,-1)
                );
    }

    @ParameterizedTest(name = "the constructor should throw an IllegalArgumentException with the negative coordinates x={0}, y={1}")
    @MethodSource("constructorTestProvider")
    void testConstructor(final int x, final int y) {
        Assertions.assertThrows(IllegalArgumentException.class, () -> createCheckpointPosition(x, y));
    }

    private void createCheckpointPosition(final int x, final int y) {
        final CheckpointPosition checkpoint = new CheckpointPosition(x, y);
        Assertions.assertNotNull(checkpoint);
    }

    @Test
    @DisplayName("the copy constructor should modify this with the x and y of the other CheckpointPosition.")
    void testCopyConstructor() {
        final CheckpointPosition other = new CheckpointPosition(1, 2);
        final CheckpointPosition checkpointPosition = new CheckpointPosition(other);
        
        Assertions.assertAll(
            () -> Assertions.assertEquals(1, checkpointPosition.x()),
            () -> Assertions.assertEquals(2, checkpointPosition.y())
        );
    }
}

