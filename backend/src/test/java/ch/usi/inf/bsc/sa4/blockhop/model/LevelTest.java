package ch.usi.inf.bsc.sa4.blockhop.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

///
/// Tests for the Level class.
///
@DisplayName("In the Level class")
class LevelTest { /* default */

    /// A sample theme value used throughout the test suites.
    private static final String SAND = "SAND";

    /// A sample level title used throughout the test suites.
    private static final String LEVEL = "Level1";

    /// A sample creator id used throughout the test suites.
    private static final String CREATOR_ID = "creatorId";

    /// A sample description used throughout the test suites.
    private static final String DESCRIPTION = "description";

    /// A sample title used throughout the test suites.
    private static final String TITLE = "Title";

    /// A sample creator used throughout the test suites.
    private static final String CREATOR = "Creator";

    @Test
    @DisplayName("Mock test to prevent 0 tests warning when class only has nested tests")
    void mockTest() {
        // This test ensures the class is not considered to have zero tests
        Assertions.assertNotNull(new Object(), "Mock test to prevent 0 tests warning");
    }

    ///
    /// Tests for the constructor.
    ///
    @Nested
    @DisplayName("the constructor")
    class ConstructorTest { /* default */

        /// The title of the level under test.
        String title;

        /// The creator switch id of the level under test.
        String creatorSwitchId;

        /// The description of the level under test.
        String description;

        /// The world layer of the level under test.
        WorldLayer worldLayer;

        /// The object layer of the level under test.
        ObjectLayer objectLayer;

        /// The clear condition of the level under test.
        ClearCondition clearCondition;

        /// The checkpoints of the level under test.
        /* default */ List<CheckpointPosition> checkpoints;

        @BeforeEach
        void setUp() {
            title = "Level 1";
            creatorSwitchId = "UserId1";
            description = "Description of level 1";
            worldLayer = new WorldLayer();
            objectLayer = new ObjectLayer();
            clearCondition = new ClearCondition();
            checkpoints = new ArrayList<>();
        }

        @Test
        @DisplayName("works as expected with valid input")
        void validConstructorTest() {
            final Level level = new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition, checkpoints);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(title, level.getTitle()),
                    () -> Assertions.assertEquals(worldLayer, level.getWorldLayer()),
                    () -> Assertions.assertEquals(objectLayer, level.getObjectLayer()),
                    () -> Assertions.assertEquals(clearCondition, level.getClearCondition()),
                    () -> Assertions.assertFalse(level.isPublished()),
                    () -> Assertions.assertEquals(creatorSwitchId, level.getCreatorSwitchId()),
                    () -> Assertions.assertEquals(description, level.getDescription()),
                    () -> Assertions.assertNull(level.getId()),
                    () -> Assertions.assertEquals("", level.getThumbnailUrl()),
                    () -> Assertions.assertEquals(checkpoints, level.getCheckpoints())
            );
        }

        @Test
        @DisplayName("sets default theme to GROUND")
        void defaultThemeIsGround() {
            final Level level = new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition, checkpoints);
            Assertions.assertEquals("GROUND", level.getTheme());
        }

        @Test
        @DisplayName("Throws when title is empty string")
        void constructorThrowsInvalidInputOnEmptyName() {
            title = "";
            Assertions.assertThrows(IllegalArgumentException.class,
                    this::createLevelWithTitle);
        }

        private Level createLevelWithTitle() {
            return new Level(title, creatorSwitchId, description, worldLayer, objectLayer, clearCondition, checkpoints);
        }

        @Test
        @DisplayName("Throws when title contains only whitespace")
        void constructorThrowsOnWhitespaceName() {
            final String whitespaceName = "   ";
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                final Level testLevel = new Level(whitespaceName, creatorSwitchId, description, worldLayer, objectLayer,
                        clearCondition, checkpoints);
                Assertions.assertNotNull(testLevel);
            });
        }
    }

    ///
    /// Tests for the getter methods.
    ///
    @Nested
    @DisplayName("the getters")
    class ImmutableTest { /* default */

        @Test
        @DisplayName("getWorldLayer returns a copy")
        void testGetObjectWorldLayerReturnsCopy() {
            final WorldLayer worldLayer = new WorldLayer();
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, worldLayer, new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            Assertions.assertNotSame(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("getObjectLayer returns a copy")
        void testGetObjectLayerReturnsCopy() {
            final ObjectLayer objectLayer = new ObjectLayer();
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, new WorldLayer(), objectLayer, new ClearCondition(), new ArrayList<>());
            Assertions.assertNotSame(objectLayer, level.getObjectLayer());
        }

        @Test
        @DisplayName("getClearCondition returns a copy")
        void testGetClearConditionReturnsCopy() {
            final ClearCondition clearCondition = new ClearCondition();
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, new WorldLayer(), new ObjectLayer(), clearCondition, new ArrayList<>());
            Assertions.assertNotSame(clearCondition, level.getClearCondition());
        }

        @Test
        @DisplayName("getCheckpoints returns a copy")
        void testGetCheckpointsReturnsCopy() {
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), checkpoints);
            Assertions.assertNotSame(checkpoints, level.getCheckpoints());
        }

        @Test
        @DisplayName("getCheckpoints returns an unmodifiable list")
        void testGetCheckpointsReturnsUnmodifiableList() {
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), checkpoints);
            Assertions.assertThrows(UnsupportedOperationException.class, () -> level.getCheckpoints().add(new CheckpointPosition(0, 0)));
        }

        @Test
        @DisplayName("getId returns the id of the level")
        void testGetId() {
            final Level level = new Level(TITLE, CREATOR, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            ReflectionTestUtils.setField(level, "id", "1234");
            Assertions.assertEquals("1234", level.getId());
        }
    }

    ///
    /// Tests for the setter methods.
    ///
    @DisplayName("The setter")
    @Nested
    class SetterTest { /* default */

        /// The level under test.
        Level level;

        @BeforeEach
        void setUp() {
            level = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());
        }

        @Test
        @DisplayName("for name works as expected")
        void nameSetter() {
            level.setTitle("Level2");
            Assertions.assertEquals("Level2", level.getTitle());
        }

        @Test
        @DisplayName("for worldLayer works as expected")
        void worldLayerSetter() {
            final WorldLayer worldLayer = new WorldLayer();
            worldLayer.setTile(0,0, 2);
            level.setWorldLayer(worldLayer);
            Assertions.assertEquals(worldLayer, level.getWorldLayer());
        }

        @Test
        @DisplayName("for clearCondition works as expected")
        void clearConditionSetter() {
            final ClearCondition clearCondition = new ClearCondition();
            clearCondition.setType(ClearConditionType.KILL_ENEMIES);
            level.setClearCondition(clearCondition);
            Assertions.assertEquals(clearCondition, level.getClearCondition());
        }

        @Test
        @DisplayName("for objectLayer works as expected")
        void objectLayerSetter() {
            final ObjectLayer objectLayer = new ObjectLayer();
            final ObjectLayer original = level.getObjectLayer();
            level.setObjectLayer(objectLayer);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(objectLayer, level.getObjectLayer()),
                    () -> Assertions.assertNotSame(original, level.getObjectLayer())
            );
        }

        @Test
        @DisplayName("for description works as expected")
        void descriptionSetter() {
            level.setDescription("New description");
            Assertions.assertEquals("New description", level.getDescription());
        }

        @Test
        @DisplayName("for published works as expected")
        void publishedSetter() {
            final boolean initialState = level.isPublished();
            level.setPublished(true);
            final boolean modifiedState = level.isPublished();

            Assertions.assertAll(
                    () -> Assertions.assertFalse(initialState),
                    () -> Assertions.assertNotEquals(initialState, modifiedState)
            );
        }

        @Test
        @DisplayName("for thumbnailURL works as expected")
        void thumbnailURLSetter() {
            level.setThumbnailUrl("TestURL");
            Assertions.assertEquals("TestURL", level.getThumbnailUrl());
        }

        @Test
        @DisplayName("for thumbnailPublicId works as expected")
        void thumbnailPublicIdSetter() {
            level.setThumbnailPublicId("publicId123");
            Assertions.assertEquals("publicId123", level.getThumbnailPublicId());
        }

        @Test
        @DisplayName("for name throws when name is empty string")
        void nameSetterThrowsInvalidInputOnEmptyName() {
            Assertions.assertThrows(IllegalArgumentException.class, () -> level.setTitle(""));
        }

        @Test
        @DisplayName("for theme works as expected and invalidates publishability")
        void themeSetter() {
            level.setNeedsRecompletionBeforePublish(false);
            level.setTheme(SAND);
            Assertions.assertAll(
                    () -> Assertions.assertEquals(SAND, level.getTheme()),
                    () -> Assertions.assertTrue(level.needsRecompletionBeforePublish())
            );
        }

        @Test
        @DisplayName("for checkpoints works as expected")
        void checkpointsSetter() {
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            level.setCheckpoints(checkpoints);
            Assertions.assertEquals(checkpoints, level.getCheckpoints());
        }

        @Test
        @DisplayName("for checkpoints invalidates publishability")
        void checkpointsSetterInvalidatesPublishability() {
            level.setNeedsRecompletionBeforePublish(false);
            final List<CheckpointPosition> checkpoints = List.of(new CheckpointPosition(0, 0));
            level.setCheckpoints(checkpoints);
            Assertions.assertTrue(level.needsRecompletionBeforePublish());
        }

        @Test
        @DisplayName("for checkpoints should throw an IllegalArgumentException if there are more than 3 checkpoints")
        void tooManyCheckpoints() {
            final List<CheckpointPosition> checkpoints = new ArrayList<>(4);
            for (int i = 0; i < 4; i++) {
                checkpoints.add(new CheckpointPosition(0, 0));
            }
            Assertions.assertThrows(IllegalArgumentException.class, () -> level.setCheckpoints(checkpoints));
        }

        @Test
        @DisplayName("for checkpoints should throw an IllegalStateException if there is a ClearCondition")
        void checkpointsWithClearCondition() {
            level.setClearCondition(new ClearCondition(ClearConditionType.KILL_ENEMIES, 1));
            final List<CheckpointPosition> checkpoints = new ArrayList<>();
            checkpoints.add(new CheckpointPosition(1,1));
            Assertions.assertThrows(IllegalStateException.class, () -> level.setCheckpoints(checkpoints));
        }
    }

    ///
    /// Utility functions.
    ///
    @Nested
    @DisplayName("utility function")
    class UtilityMethodTests { /* default */

        /// The level instance used in utility method tests.
        Level level;

        @BeforeEach
        void setUp() {
            level = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());
        }

        @Test
        @DisplayName("toString() works as expected")
        void testToString() {
            String expected = "Level{id=" + level.getId() +
                    ", title=" + level.getTitle() +
                    ", creatorSwitchId=" + level.getCreatorSwitchId() +
                    ", description=" + level.getDescription() +
                    ", worldLayer=" + level.getWorldLayer() +
                    ", objectLayer=" + level.getObjectLayer() +
                    ", clearCondition=" + level.getClearCondition() +
                    ", published=" + level.isPublished() +
                    ", needsRecompletionBeforePublish=" + level.needsRecompletionBeforePublish() +
                    ", theme=" + level.getTheme() +
                    ", checkpoints=" + level.getCheckpoints() + '}';

            Assertions.assertEquals(expected, level.toString());
        }

        @Test
        @DisplayName("equals works as expected")
        void equalsTest() {
            final WorldLayer world = new WorldLayer();
            final ObjectLayer obj = new ObjectLayer();
            final ClearCondition cond = new ClearCondition();
            final List<CheckpointPosition> checkpoints = new ArrayList<>();

            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, world, obj, cond, checkpoints);
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, world, obj, cond, checkpoints);
            final Level levelDiff = new Level("Level2", CREATOR_ID, DESCRIPTION, world, obj, cond, checkpoints);
            final Object object = new Object();

            Assertions.assertAll(
                    () -> Assertions.assertEquals(level1, level1),

                    () -> Assertions.assertEquals(level1, level2),
                    () -> Assertions.assertEquals(level2, level1),

                    () -> Assertions.assertNotEquals(level1, levelDiff),
                    () -> Assertions.assertNotEquals(level1, object),

                    () -> Assertions.assertNotEquals(null, level1),
                    () -> Assertions.assertNotEquals("A String", level1)
            );
        }

        @Test
        @DisplayName("equals returns false for deep field mismatches in short-circuit evaluation")
        void equalsStrictConditionCoverage() {
            final Level base = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level diffDesc = new Level(LEVEL, CREATOR_ID, "different desc", new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level diffCreator = new Level(LEVEL, "otherCreator", DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level diffRecomplete = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            diffRecomplete.setNeedsRecompletionBeforePublish(false);

            Assertions.assertAll(
                    () -> Assertions.assertNotEquals(base, diffDesc),
                    () -> Assertions.assertNotEquals(base, diffCreator),
                    () -> Assertions.assertNotEquals(base, diffRecomplete)
            );
        }

        @Test
        @DisplayName("hashCode is the same for 2 identical objects")
        void sameHashCodeForIdenticalObjects() {
            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());

            Assertions.assertEquals(level1, level2);
            Assertions.assertEquals(level1.hashCode(), level2.hashCode());
        }

        @Test
        @DisplayName("hashCode is different for 2 different objects")
        void differentHashCodeForDifferentObjects() {
            final Level level1 = new Level("1", CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level("2", CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                    new ClearCondition(), new ArrayList<>());

            Assertions.assertNotEquals(level1.hashCode(), level2.hashCode());
        }

        @Test
        @DisplayName("equals returns false when themes differ")
        void equalsReturnsFalseWhenThemesDiffer() {
            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            level2.setTheme(SAND);
            level2.setNeedsRecompletionBeforePublish(true);
            Assertions.assertNotEquals(level1, level2);
        }

        @Test
        @DisplayName("hashCode differs when themes differ")
        void hashCodeDiffersWhenThemesDiffer() {
            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            level2.setTheme(SAND);
            Assertions.assertNotEquals(level1.hashCode(), level2.hashCode());
        }

        @Test
        @DisplayName("equals returns false when lastPublishedAt differs")
        void equalsReturnsFalseWhenLastPublishedAtDiffers() {
            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            level2.setLastPublishedAt(LocalDateTime.now());
            Assertions.assertNotEquals(level1, level2);
        }

        @Test
        @DisplayName("hashCode differs when lastPublishedAt differs")
        void hashCodeDiffersWhenLastPublishedAtDiffers() {
            final Level level1 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            level2.setLastPublishedAt(LocalDateTime.now());
            Assertions.assertNotEquals(level1.hashCode(), level2.hashCode());
        }

        @Test
        @DisplayName("setClearCondition throws an IllegalStateException when checkpoints are present")
        void setClearConditionThrowsWhenHasCheckpoints() {
            final List<CheckpointPosition> activeCheckpoints = List.of(new CheckpointPosition(2, 4));
            final Level levelWithCheckpoints = new Level(LEVEL, CREATOR_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(), new ClearCondition(), activeCheckpoints);
            final ClearCondition condition = new ClearCondition(ClearConditionType.BREAK_BOXES, 5);

            Assertions.assertThrows(IllegalStateException.class, () -> levelWithCheckpoints.setClearCondition(condition));
        }

        @Test
        @DisplayName("isPublishable returns false when thumbnail is missing")
        void isPublishableReturnsFalseWhenThumbnailMissing() {
            level.setNeedsRecompletionBeforePublish(false);
            level.setPublished(false);
            Assertions.assertFalse(level.isPublishable());
        }

        @Test
        @DisplayName("isPublishable returns true when all conditions are met")
        void isPublishableReturnsTrueWhenAllConditionsMet() {
            level.setNeedsRecompletionBeforePublish(false);
            level.setPublished(false);
            level.setThumbnailUrl("http://example.com");
            level.setThumbnailPublicId("abc123");
            Assertions.assertTrue(level.isPublishable());
        }
    }
}