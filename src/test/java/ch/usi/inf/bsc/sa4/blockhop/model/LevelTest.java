package ch.usi.inf.bsc.sa4.blockhop.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("In the Level class")
public class LevelTest {

    @Nested
    @DisplayName("the constructor")
    public class ConstructorTest {

        Long id;
        String name;
        WorldLayer worldLayer;
        ObjectLayer objectLayer;
        ClearCondition clearCondition;

        @BeforeEach
        public void setUp() {
            id = 1L;
            name = "Level 1";
            worldLayer = new WorldLayer();
            objectLayer = new ObjectLayer();
            clearCondition = new ClearCondition();
        }

        @Test
        @DisplayName("works as expected with valid input")
        public void validConstructorTest() {
            Level level = new Level(id, name, worldLayer, objectLayer, clearCondition);

            assertEquals(id, level.getId());
            assertEquals(name, level.getName());
            assertSame(worldLayer, level.getWorldLayer());
            assertSame(objectLayer, level.getObjectLayer());
            assertSame(clearCondition, level.getClearCondition());
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when id is null")
        public void constructorThrowsInvalidInputOnNullID() {
            id = null;
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when Name is null")
        public void constructorThrowsInvalidInputOnNullName() {
            name = null;
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when Name is empty string")
        public void constructorThrowsInvalidInputOnEmptyName() {
            name = "";
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when WorldLayer is null")
        public void constructorThrowsInvalidInputOnNullWorldLayer() {
            worldLayer = null;
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when ObjectLayer is null")
        public void constructorThrowsInvalidInputOnNullObjectLayer() {
            objectLayer = null;
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @SuppressWarnings("NullAway")
        @DisplayName("Throws when ClearCondition is null")
        public void constructorThrowsInvalidInputOnNullClearCondition() {
            clearCondition = null;
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(id, name, worldLayer, objectLayer, clearCondition));
        }
    }

    @DisplayName("The setter")
    public class SetterTest {

        Level level;

        @BeforeEach
        public void setUp(){
            level = new Level(1234L, "Level1", new WorldLayer(), new ObjectLayer(), new ClearCondition());
        }
    }
}