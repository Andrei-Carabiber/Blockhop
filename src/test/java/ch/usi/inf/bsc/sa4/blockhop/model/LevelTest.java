package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("In the Level class")
public class LevelTest {

    @Nested
    @DisplayName("the constructor")
    public class ConstructorTest {

        String title;
        String creatorSwitchId;
        String description;
        WorldLayer worldLayer;
        ObjectLayer objectLayer;
        ClearCondition clearCondition;

        @BeforeEach
        public void setUp() {
            title = "Level 1";
            creatorSwitchId = "UserId1";
            description = "Description of level 1";
            worldLayer = new WorldLayer();
            objectLayer = new ObjectLayer();
            clearCondition = new ClearCondition();
        }

        @Test
        @DisplayName("works as expected with valid input")
        public void validConstructorTest() {
            Level level = new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition);

            assertEquals(title, level.getTitle());
            assertEquals(worldLayer, level.getWorldLayer());
            assertEquals(objectLayer, level.getObjectLayer());
            assertEquals(clearCondition, level.getClearCondition());
            assertFalse(level.isPublished());
            assertEquals(creatorSwitchId, level.getCreatorSwitchId());
            assertEquals(description, level.getDescription());
            assertEquals("", level.getThumbnailUrl());
        }

        @Test
        @DisplayName("Throws when title is empty string")
        public void constructorThrowsInvalidInputOnEmptyName() {
            title = "";
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @DisplayName("Throws when title contains only whitespace")
        public void constructorThrowsOnWhitespaceName() {
            String whitespaceName = "   ";
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(whitespaceName, creatorSwitchId, description, worldLayer, objectLayer,
                            clearCondition));
        }
    }

    @Nested
    @DisplayName("the getters")
    public class ImmutableTest {

        @Test
        @DisplayName("getWorldLayer returns a copy")
        public void getWorldLayerReturnsCopy() {
            WorldLayer worldLayer = new WorldLayer();
            Level level = new Level("Title", "Creator", "Desc", worldLayer, new ObjectLayer(), new ClearCondition());
            assertNotSame(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("getObjectLayer returns a copy")
        public void getObjectLayerReturnsCopy() {
            ObjectLayer objectLayer = new ObjectLayer();
            Level level = new Level("Title", "Creator", "Desc", new WorldLayer(), objectLayer, new ClearCondition());
            assertNotSame(objectLayer, level.getObjectLayer());
        }

        @Test
        @DisplayName("getClearCondition returns a copy")
        public void getClearConditionReturnsCopy() {
            ClearCondition clearCondition = new ClearCondition();
            Level level = new Level("Title", "Creator", "Desc", new WorldLayer(), new ObjectLayer(), clearCondition);
            assertNotSame(clearCondition, level.getClearCondition());
        }

    }

    @DisplayName("The setter")
    @Nested
    public class SetterTest {

        Level level;

        @BeforeEach
        public void setUp() {
            level = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
        }

        @Test
        @DisplayName("for name works as expected")
        public void nameSetter() {
            level.setTitle("Level2");
            assertEquals("Level2", level.getTitle());
        }


        @Test
        @DisplayName("for worldLayer works as expected")
        public void worldLayerSetter() {
            WorldLayer worldLayer = new WorldLayer();
            worldLayer.setTile(0,0, 2);
            level.setWorldLayer(worldLayer);
            assertEquals(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("for clearCondition works as expected")
        public void clearConditionSetter() {
            ClearCondition clearCondition = new ClearCondition();
            clearCondition.setType(ClearConditionType.KILL_ENEMIES);
            level.setClearCondition(clearCondition);
            assertEquals(clearCondition, level.getClearCondition());
        }

        @Test
        @DisplayName("for objectLayer works as expected")
        public void objectLayerSetter() {
            ObjectLayer objectLayer = new ObjectLayer();
            ObjectLayer original = level.getObjectLayer();
            level.setObjectLayer(objectLayer);
            assertEquals(objectLayer, level.getObjectLayer());
            assertNotSame(original, level.getObjectLayer());
        }

        @Test
        @DisplayName("for description works as expected")
        public void descriptionSetter() {
            level.setDescription("New description");
            assertEquals("New description", level.getDescription());
        }

        @Test
        @DisplayName("for published works as expected")
        public void publishedSetter() {
            level.setPublished(true);
            assertTrue(level.isPublished());
        }

        @Test
        @DisplayName("for thumbnailURL works as expected")
        public void thumbnailURLSetter() {
            level.setThumbnailUrl("TestURL");
            assertEquals("TestURL", level.getThumbnailUrl());
        }


        @Test
        @DisplayName("for name throws when name is empty string")
        public void nameSetterThrowsInvalidInputOnEmptyName() {
            assertThrows(IllegalArgumentException.class, () -> level.setTitle(""));
        }
    }

    @Nested
    @DisplayName("utility function")
    public class otherMethodsTest {

        Level level;

        @BeforeEach
        public void setUp() {
            level = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
        }

        @Test
        @DisplayName("toString() works as expected")
        public void toStringTest() {
            String expected = "Level{id=" + level.getId() +
                    ", title=" + level.getTitle() +
                    ", creatorSwitchId=" + level.getCreatorSwitchId() +
                    ", description=" + level.getDescription() +
                    ", worldLayer=" + level.getWorldLayer().toString() +
                    ", objectLayer=" + level.getObjectLayer().toString() +
                    ", clearCondition=" + level.getClearCondition().toString() +
                    ", published=" + level.isPublished() +
                    ", needsRecompletionBeforePublish=" + level.needsRecompletionBeforePublish() +'}';

            assertEquals(expected, level.toString());
        }

        @Test
        @DisplayName("equals works as expected")
        public void equalsTest() {
            WorldLayer world = new WorldLayer();
            ObjectLayer obj = new ObjectLayer();
            ClearCondition cond = new ClearCondition();

            Level level1 = new Level("Level1", "creatorId", "description", world, obj, cond);
            Level level2 = new Level("Level1", "creatorId", "description", world, obj, cond);
            Level levelDiff = new Level("Level2", "creatorId", "description", world, obj, cond);
            Object object = new Object();

            assertEquals(level1, level1);

            assertEquals(level1, level2);
            assertEquals(level2, level1);

            assertNotEquals(level1, levelDiff);
            assertNotEquals(level1, object);

            assertNotEquals(null, level1);
            assertNotEquals("A String", level1);
        }

        @Test
        @DisplayName("hashCode stays consistent if object doesn't change")
        public void consistentHashCodeTest() {
            int initialHash = level.hashCode();

            assertEquals(initialHash, level.hashCode());
        }

        @Test
        @DisplayName("hashCode is the same for 2 identical objects")
        public void sameHashCodeForIdenticalObjects() {
            Level level1 = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
            Level level2 = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            if (level1.equals(level2)) {
                assertEquals(level1.hashCode(), level2.hashCode());
            }
        }

        @Test
        @DisplayName("hashCode is different for 2 different objects")
        public void differentHashCodeForDifferentObjects() {
            Level level1 = new Level("1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
            Level level2 = new Level("2", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            assertNotEquals(level1.hashCode(), level2.hashCode());
        }
    }
}