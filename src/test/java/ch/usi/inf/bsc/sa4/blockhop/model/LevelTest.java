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
    @Nested
    public class SetterTest {

        Level level;

        @BeforeEach
        public void setUp(){
            level = new Level(1234L, "Level1", new WorldLayer(), new ObjectLayer(), new ClearCondition());
        }

        @Test
        @DisplayName("for id works as expected")
        public void idSetter() {
            level.setId(1L);
            assertEquals(1L, level.getId());
        }

        @Test
        @DisplayName("for name works as expected")
        public void nameSetter() {
            level.setName("Level2");
            assertEquals("Level2", level.getName());
        }


        //TODO: Modify test after WorldLayer implementation is complete
        @Test
        @DisplayName("for worldLayer works as expected")
        public void worldLayerSetter() {
            WorldLayer worldLayer = new WorldLayer();
            level.setWorldLayer(worldLayer);
            assertEquals(worldLayer, level.getWorldLayer());
        }

        //TODO: Modify test after ClearCondition implementation is complete
        @Test
        @DisplayName("for clearCondition works as expected")
        public void clearConditionSetter() {
            ClearCondition clearCondition = new ClearCondition();
            level.setClearCondition(clearCondition);
            assertEquals(clearCondition, level.getClearCondition());
        }

        //TODO: Modify test after ObjectLayer implementation is complete
        @Test
        @DisplayName("for objectLayer works as expected")
        public void objectLayerSetter() {
            ObjectLayer objectLayer = new ObjectLayer();
            level.setObjectLayer(objectLayer);
            assertEquals(objectLayer, level.getObjectLayer());
        }

        @Test
        @DisplayName("for id throws when id is null")
        @SuppressWarnings("NullAway")
        public void idSetterThrowsInvalidInputOnNullID() {
            assertThrows(IllegalArgumentException.class, () -> level.setId(null));
        }

        @Test
        @DisplayName("for name throws when name is null")
        @SuppressWarnings("NullAway")
        public void nameSetterThrowsInvalidInputOnNullName() {
            assertThrows(IllegalArgumentException.class, () -> level.setName(null));
        }

        @Test
        @DisplayName("for name throws when name is empty string")
        @SuppressWarnings("NullAway")
        public void nameSetterThrowsInvalidInputOnEmptyName() {
            assertThrows(IllegalArgumentException.class, () -> level.setName(""));
        }

        @Test
        @DisplayName("for worldLayer throws when worldLayer is null")
        @SuppressWarnings("NullAway")
        public void worldLayerSetterThrowsInvalidInputOnNullWorldLayer() {
            assertThrows(IllegalArgumentException.class, () -> level.setWorldLayer(null));
        }

        @Test
        @DisplayName("for objectLayer throws when objectLayer is null")
        @SuppressWarnings("NullAway")
        public void objectLayerSetterThrowsInvalidInputOnNullObjectLayer() {
            assertThrows(IllegalArgumentException.class, () -> level.setObjectLayer(null));
        }

        @Test
        @DisplayName("for clearCondition throws when clearCondition is null")
        @SuppressWarnings("NullAway")
        public void clearConditionSetterThrowsInvalidInputOnNullClearCondition() {
            assertThrows(IllegalArgumentException.class, () -> level.setClearCondition(null));
        }
    }
}