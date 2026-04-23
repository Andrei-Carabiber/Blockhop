package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for the Level model class.
 */
@DisplayName("In the Level class")
class LevelTest { /* default */

    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        // This test ensures the class is not considered to have zero tests
        assertNotNull(new Object(), "Mock test to prevent 0 tests warning");
    }

    /**
     * Tests for the constructor.
     */
    @Nested
    @DisplayName("the constructor")
    class ConstructorTest { /* default */

        String title;
        String creatorSwitchId;
        String description;
        WorldLayer worldLayer;
        ObjectLayer objectLayer;
        ClearCondition clearCondition;

        @BeforeEach
        void setUp() {
            title = "Level 1";
            creatorSwitchId = "UserId1";
            description = "Description of level 1";
            worldLayer = new WorldLayer();
            objectLayer = new ObjectLayer();
            clearCondition = new ClearCondition();
        }

        @Test
        @DisplayName("works as expected with valid input")
        void validConstructorTest() {
            final Level level = new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition);

            assertAll(
                () -> assertEquals(title, level.getTitle()),
                () -> assertEquals(worldLayer, level.getWorldLayer()),
                () -> assertEquals(objectLayer, level.getObjectLayer()),
                () -> assertEquals(clearCondition, level.getClearCondition()),
                () -> assertFalse(level.isPublished()),
                () -> assertEquals(creatorSwitchId, level.getCreatorSwitchId()),
                () -> assertEquals(description, level.getDescription()),
                () -> assertEquals("", level.getThumbnailUrl())
            );
        }

        @Test
        @DisplayName("Throws when title is empty string")
        void constructorThrowsInvalidInputOnEmptyName() {
            title = "";
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition));
        }

        @Test
        @DisplayName("Throws when title contains only whitespace")
        void constructorThrowsOnWhitespaceName() {
            final String whitespaceName = "   ";
            assertThrows(IllegalArgumentException.class,
                    () -> new Level(whitespaceName, creatorSwitchId, description, worldLayer, objectLayer,
                            clearCondition));
        }
    }

    /**
     * Tests for the getter methods.
     */
    @Nested
    @DisplayName("the getters")
    class ImmutableTest { /* default */

        @Test
        @DisplayName("getWorldLayer returns a copy")
        void testGetObjectAtetWorldLayerReturnsCopy() {
            final WorldLayer worldLayer = new WorldLayer();
            final Level level = new Level("Title", "Creator", "Desc", worldLayer, new ObjectLayer(), new ClearCondition());
            assertNotSame(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("getObjectLayer returns a copy")
        void testGetObjectLayerReturnsCopy() {
            final ObjectLayer objectLayer = new ObjectLayer();
            final Level level = new Level("Title", "Creator", "Desc", new WorldLayer(), objectLayer, new ClearCondition());
            assertNotSame(objectLayer, level.getObjectLayer());
        }

        @Test
        @DisplayName("getClearCondition returns a copy")
        void testGetClearConditionReturnsCopy() {
            final ClearCondition clearCondition = new ClearCondition();
            final Level level = new Level("Title", "Creator", "Desc", new WorldLayer(), new ObjectLayer(), clearCondition);
            assertNotSame(clearCondition, level.getClearCondition());
        }

    }

    /**
     * Tests for the setter methods.
     */
    @DisplayName("The setter")
    @Nested
    class SetterTest { /* default */

        Level level;

        @BeforeEach
        void setUp() {
            level = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
        }

        @Test
        @DisplayName("for name works as expected")
        void nameSetter() {
            level.setTitle("Level2");
            assertEquals("Level2", level.getTitle());
        }


        @Test
        @DisplayName("for worldLayer works as expected")
        void worldLayerSetter() {
            final WorldLayer worldLayer = new WorldLayer();
            worldLayer.setTile(0,0, 2);
            level.setWorldLayer(worldLayer);
            assertEquals(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("for clearCondition works as expected")
        void clearConditionSetter() {
            final ClearCondition clearCondition = new ClearCondition();
            clearCondition.setType(ClearConditionType.KILL_ENEMIES);
            level.setClearCondition(clearCondition);
            assertEquals(clearCondition, level.getClearCondition());
        }

        @Test
        @DisplayName("for objectLayer works as expected")
        void objectLayerSetter() {
            final ObjectLayer objectLayer = new ObjectLayer();
            final ObjectLayer original = level.getObjectLayer();
            level.setObjectLayer(objectLayer);

            assertAll(
                () -> assertEquals(objectLayer, level.getObjectLayer()),
                () -> assertNotSame(original, level.getObjectLayer())
            );
        }

        @Test
        @DisplayName("for description works as expected")
        void descriptionSetter() {
            level.setDescription("New description");
            assertEquals("New description", level.getDescription());
        }

        @Test
        @DisplayName("for published works as expected")
        void publishedSetter() {
            level.setPublished(true);
            assertTrue(level.isPublished());
        }

        @Test
        @DisplayName("for thumbnailURL works as expected")
        void thumbnailURLSetter() {
            level.setThumbnailUrl("TestURL");
            assertEquals("TestURL", level.getThumbnailUrl());
        }


        @Test
        @DisplayName("for name throws when name is empty string")
        void nameSetterThrowsInvalidInputOnEmptyName() {
            assertThrows(IllegalArgumentException.class, () -> level.setTitle(""));
        }
    }

    /**
     * Utility functions.
     */
    @Nested
    @DisplayName("utility function")
    class UtilityMethodTests { /* default */

        Level level;

        @BeforeEach
        void setUp() {
            level = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
        }


        @Test
        @DisplayName("toString() works as expected")
        void testToString() {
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
        void equalsTest() {
            final WorldLayer world = new WorldLayer();
            final ObjectLayer obj = new ObjectLayer();
            final ClearCondition cond = new ClearCondition();

            final Level level1 = new Level("Level1", "creatorId", "description", world, obj, cond);
            final Level level2 = new Level("Level1", "creatorId", "description", world, obj, cond);
            final Level levelDiff = new Level("Level2", "creatorId", "description", world, obj, cond);
            final Object object = new Object();

            assertAll(
                () -> assertEquals(level1, level1),
    
                () -> assertEquals(level1, level2),
                () -> assertEquals(level2, level1),
    
                () -> assertNotEquals(level1, levelDiff),
                () -> assertNotEquals(level1, object),
    
                () -> assertNotEquals(null, level1),
                () -> assertNotEquals("A String", level1)
            );
        }

        @Test
        @DisplayName("hashCode stays consistent if object doesn't change")
        void consistentHashCodeTest() {
            final int initialHash = level.hashCode();

            assertEquals(initialHash, level.hashCode());
        }

        @Test
        @DisplayName("hashCode is the same for 2 identical objects")
        void sameHashCodeForIdenticalObjects() {
            final Level level1 = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
            final Level level2 = new Level("Level1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            if (level1.equals(level2)) {
                assertEquals(level1.hashCode(), level2.hashCode());
            }
        }

        @Test
        @DisplayName("hashCode is different for 2 different objects")
        void differentHashCodeForDifferentObjects() {
            final Level level1 = new Level("1", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
            final Level level2 = new Level("2", "creatorId", "description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            assertNotEquals(level1.hashCode(), level2.hashCode());
        }
    }
}