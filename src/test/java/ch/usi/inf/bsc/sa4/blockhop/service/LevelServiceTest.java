package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import com.cloudinary.Cloudinary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@DisplayName("The Level Service")
class LevelServiceTest {

    @Autowired
    private LevelService levelService;

    @MockitoBean
    private Cloudinary cloudinary;

    @MockitoBean
    private LevelRepository levelRepository;

    @MockitoBean
    private AttemptRepository attemptRepository;

    private Level sampleLevel;

    //Mock Database
    @BeforeEach
    void setUp() {
        sampleLevel = new Level("level-123", "User1", "Title", new WorldLayer(), new ObjectLayer(), new ClearCondition());
    }

    @Nested
    @DisplayName("When getting all levels")
    class WhenGettingPublishedLevels {

        @Test
        @DisplayName("it should return all published levels sorted by player count")
        void itShouldReturnSortedPublishedLevels() {
            Level lowStatLevel = new Level("Low", "U1", "D", new WorldLayer(), new ObjectLayer(), new ClearCondition());
            Level highStatLevel = new Level("High", "U1", "D", new WorldLayer(), new ObjectLayer(), new ClearCondition());

            //Mock IDs
            ReflectionTestUtils.setField(lowStatLevel, "id", "1");
            ReflectionTestUtils.setField(highStatLevel, "id", "2");

            when(levelRepository.getLevelsSortedByAttempts())
                    .thenReturn(List.of(highStatLevel, lowStatLevel));

            List<Level> actual = levelService.getPublishedLevels(LevelSortType.ATTEMPTS, LevelOrderType.DESC);

            assertEquals(2, actual.size());
            assertEquals("High", actual.get(0).getTitle());
            assertEquals("Low", actual.get(1).getTitle());
        }
    }

    @DisplayName("When creating a level")
    @Nested
    class WhenCreatingALevel {

        @Test
        @DisplayName("it should save and return the new level")
        void itShouldSaveAndReturnTheNewLevel() {
            WorldLayer worldLayer = new WorldLayer();
            ObjectLayer objectLayer = new ObjectLayer();
            ClearCondition clearCondition = new ClearCondition();
            Level levelToSave = new Level("Title", "User1", "Description", worldLayer, objectLayer, clearCondition);

            when(levelRepository.save(any(Level.class))).thenReturn(levelToSave);

            Level created = levelService.createLevel("Title", "User1", "Description", worldLayer, objectLayer, clearCondition);

            verify(levelRepository).save(any(Level.class));
            assertEquals(levelToSave, created);
        }

        @Test
        @DisplayName("it should save and return the new level when giving clearCondition by valid params")
        void itShouldSaveAndReturnWhenGivingParams() {
            WorldLayer worldLayer = new WorldLayer();
            ObjectLayer objectLayer = new ObjectLayer();
            Level levelToSave = new Level("Title", "User1", "Description", worldLayer, objectLayer, new ClearCondition(ClearConditionType.KILL_ENEMIES, 1));
            when(levelRepository.save(any(Level.class))).thenReturn(levelToSave);
            Level created = levelService.createLevel("Title", "User1", "Description", worldLayer, objectLayer, "KILL_ENEMIES", 1);
            verify(levelRepository).save(any(Level.class));
            assertEquals(levelToSave, created);
        }

        @Test
        @DisplayName("it should throw an exception when giving invalid clearCondition params")
        void itShouldThrowExceptionWhenGivingInvalidParams() {
            WorldLayer worldLayer = new WorldLayer();
            ObjectLayer objectLayer = new ObjectLayer();
            assertThrows(IllegalArgumentException.class, () -> levelService.createLevel("Title", "User1", "Description", worldLayer, objectLayer, "INVALID", 1));
        }

        @Test
        @DisplayName("It should return the level when called without worldLayer and ObjectLayer")
        void itShouldReturnTheLevelWhenCalledWithoutWorldLayerAndObjectLayer() {
            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            Level level = levelService.createLevel("Title", "User1", "Description", "KILL_ENEMIES", 1);
            verify(levelRepository).save(any(Level.class));
            assertEquals(level, new Level("Title", "User1", "Description", new WorldLayer(), new ObjectLayer(), new ClearCondition(ClearConditionType.KILL_ENEMIES, 1)));
        }

        @Test
        @DisplayName("It should throw an exception when called without worldLayer and ObjectLayer and invalid ClearCondition Types")
        void itShouldThrowExceptionWhenCalledWithoutWorldLayerAndObjectLayerAndInvalidClearConditionValues() {
            assertThrows(IllegalArgumentException.class, () -> levelService.createLevel("Title", "User1", "Description", "INVALID", 1));
        }
    }

    @DisplayName("When getting a level by id")
    @Nested
    class WhenGettingALevelById {

        @Test
        @DisplayName("it should return the level")
        void itShouldReturnTheLevelWhenGivenValidID() {
            String id = "Level 1";

            when(levelRepository.findById("Level 1")).thenReturn(Optional.of(sampleLevel));

            Level level = levelService.getLevelById(id);

            Optional<Level> actualLevel = levelRepository.findById("Level 1");

            if (actualLevel.isEmpty()) {
                throw new TestAbortedException("Level missing from Setup Function, review tests!");
            }

            assertEquals(actualLevel.get(), level);
        }

        @Test
        @DisplayName("it should throw an exception when given an invalid ID")
        void itShouldThrowAnExceptionWhenGivenInvalidID() {
            String id = "Invalid ID";

            when(levelRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(NoSuchElementException.class, () -> levelService.getLevelById(id));
        }


    }

    @DisplayName("When updating a level")
    @Nested
    class WhenUpdatingALevel {

        @BeforeEach
        void setUp2() {
            when(levelRepository.findById("level-123")).thenReturn(Optional.of(sampleLevel));
        }

        @Test
        @DisplayName("Should update correctly if level is unpublished and the user is the owner")
        void itShouldUpdateCorrectlyIfLevelIsUnpublishedAndTheUserIsTheOwner() {
            String id = "level-123";
            String userId = "User1";
            String newTitle = "New Title";
            String newDescription = "New Description";

            when(levelRepository.save(any(Level.class))).thenReturn(sampleLevel);

            Level updated = levelService.updateLevelProperties(id, userId, newTitle, newDescription, new ClearCondition());

            assertEquals(updated, sampleLevel);
            assertEquals(newTitle, sampleLevel.getTitle());
            assertEquals(newDescription, sampleLevel.getDescription());
            verify(levelRepository).save(sampleLevel);
        }

        @Test
        @DisplayName("Should return false if the user is not the owner")
        void itShouldThrowIfUserIsNotOwner() {
            String id = "level-123";
            String userId = "WrongUser";

            assertThrows(SecurityException.class, () -> levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition()));
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("Should return false if the level is already published")
        void itShouldReturnFalseIfLevelIsPublished() {
            String id = "level-123";
            String userId = "User1";
            sampleLevel.setPublished(true);

            assertThrows(IllegalStateException.class, () -> levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition()));

            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("Should throw an exception if the level is not found")
        void itShouldThrowAnExceptionIfLevelIsNotFound() {
            String id = "Invalid ID";
            String userId = "User1";

            when(levelRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(NoSuchElementException.class, () -> levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition()));
        }

        @Test
        @DisplayName("Should work as intended if if level is unpublished, user is not the owner and the clearCondition params are valid")
        void itShouldWorkAsExpectedWhenParamsAreValid() {
            String id = "level-123";
            String userId = "User1";
            String newTitle = "New Title";
            String newDescription = "New Description";

            when(levelRepository.save(any(Level.class))).thenReturn(sampleLevel);

            Level updated = levelService.updateLevelProperties(id, userId, newTitle, newDescription, "KILL_ENEMIES", 1);

            assertEquals(updated, sampleLevel);
            assertEquals(newTitle, sampleLevel.getTitle());
            assertEquals(newDescription, sampleLevel.getDescription());
            assertEquals(new ClearCondition(ClearConditionType.KILL_ENEMIES, 1), updated.getClearCondition());
            verify(levelRepository).save(sampleLevel);
        }


        @Test
        @DisplayName("Should throw when clear Condition params are invalid")
        void itShouldThrowWhenParamsAreInvalid() {
            String id = "level-123";
            String userId = "User1";
            String newTitle = "New Title";
            String newDescription = "New Description";
            assertThrows(IllegalArgumentException.class, () -> levelService.updateLevelProperties(id, userId, newTitle, newDescription, "INVALID", 1));
        }

    }

    @DisplayName("When getting levels created by a user")
    @Nested
    class WhenGettingLevelsCreatedByUser {

        @Test
        @DisplayName("it should return all levels created by the user")
        void itShouldReturnAllLevelsCreatedByUser() {
            String userId = "User1";
            Level secondLevel = new Level("Level 1", userId, "Desc", new WorldLayer(), new ObjectLayer(), new ClearCondition());

            List<Level> expected = List.of(sampleLevel, secondLevel);

            when(levelRepository.findAllByCreatorSwitchId(userId)).thenReturn(expected);

            List<Level> actual = levelService.getLevelsCreatedByUser(userId);

            assertEquals(expected, actual);
            verify(levelRepository).findAllByCreatorSwitchId(userId);
        }
    }

    @DisplayName("When duplicating a level")
    @Nested
    class WhenDuplicatingALevel {

        @Test
        @DisplayName("it should create a copy if the user is the owner")
        void itShouldCreateACopyIfUserIsOwner() {
            String userId = "User1";
            Level original = new Level("Original", userId, "Desc", new WorldLayer(), new ObjectLayer(), new ClearCondition());

            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Level duplicated = levelService.duplicateOwnLevel(original, userId);

            assertEquals("Original (Copy)", duplicated.getTitle());
            assertEquals(userId, duplicated.getCreatorSwitchId());
            verify(levelRepository).save(any(Level.class));
        }

        @Test
        @DisplayName("it should have published status set to false on duplication")
        void itShouldHavePublishedStatusSetToFalse() {
            sampleLevel.setPublished(true);

            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Level duplicate = levelService.duplicateOwnLevel(sampleLevel, "User1");

            assertFalse(duplicate.isPublished());
            assertEquals("level-123 (Copy)", duplicate.getTitle());
        }

        @Test
        @DisplayName("it should throw an exception if the user is not the owner")
        void itShouldThrowExceptionIfUserIsNotOwner() {
            String userId = "InvalidUser";

            assertThrows(SecurityException.class, () -> levelService.duplicateOwnLevel(sampleLevel, userId));
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("the copy should be a different object")
        void theCopyShouldBeADifferentObject() {
            Level original = new Level("Original", "User1", "Desc", new WorldLayer(), new ObjectLayer(), new ClearCondition());
            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            Level duplicate = levelService.duplicateOwnLevel(original, "User1");

            assertNotSame(original, duplicate);
            assertNotSame(original.getTitle(), duplicate.getTitle());
            assertNotSame(original.getWorldLayer(), duplicate.getWorldLayer());
            assertNotSame(original.getObjectLayer(), duplicate.getObjectLayer());
            assertNotSame(original.getClearCondition(), duplicate.getClearCondition());

            duplicate.setClearCondition(new ClearCondition(ClearConditionType.KILL_ENEMIES, 2));
            assertNotEquals(original.getClearCondition(), duplicate.getClearCondition());

            WorldLayer newWorldLayer = new WorldLayer();
            newWorldLayer.setTile(5, 5, 10);
            duplicate.setWorldLayer(newWorldLayer);
            assertNotEquals(original.getWorldLayer(), duplicate.getWorldLayer());

        }


    }

    @DisplayName("When getting player statistics of a level")
    @Nested
    class WhenGettingPlayerStats {

        @Test
        @DisplayName("it should give the correct stats for the level")
        void itShouldGiveTheCorrectStatsForTheLevel() {
            Level level = new Level("Title", "User1", "Description", new WorldLayer(), new ObjectLayer(), new ClearCondition());

            ReflectionTestUtils.setField(level, "id", "1");

            when(attemptRepository.countDistinctPlayersByLevelInPeriod(eq(level.getId()), any(), any())).thenReturn(10);
            when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(eq(level.getId()), any(), any())).thenReturn(2);

            LevelService.LevelStats stats = levelService.getLevelStats(level);

            assertEquals(10, stats.players());
            assertEquals(2, stats.playersThatCompleted());
            assertEquals(0.2, stats.ratio());
        }


    }

    @DisplayName("When publishing a level")
    @Nested
    class WhenPublishingALevel {

        @Test
        @DisplayName("it should throw an exception if there's no thumbnail")
        void itShouldThrowWhenThereIsNoThumbnail() {
            assertFalse(sampleLevel.isPublished());
            assertTrue(sampleLevel.needsRecompletionBeforePublish());
            assertTrue(sampleLevel.getThumbnailUrl().isEmpty());
            assertTrue(sampleLevel.getThumbnailPublicId().isEmpty());
            assertFalse(sampleLevel.isPublishable());

            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();

            sampleLevel.setNeedsRecompletionBeforePublish(false);

            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertThrows(IllegalStateException.class, () -> levelService.publishLevel(levelId, user));
        }

        @Test
        @DisplayName("it should work correctly if the user is the creator, the level is completed, and there's a thumbnail")
        void itShouldPublishTheLevelWithCorrectUserAndCompletionAndThumbnail() {
            sampleLevel.setThumbnailUrl("https://example.com/img.jpg");
            sampleLevel.setThumbnailPublicId("abc123");
            assertFalse(sampleLevel.isPublished());
            assertFalse(sampleLevel.getThumbnailUrl().isEmpty());
            assertFalse(sampleLevel.getThumbnailPublicId().isEmpty());

            sampleLevel.setNeedsRecompletionBeforePublish(false);
            assertTrue(sampleLevel.isPublishable());

            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();

            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            Level result = levelService.publishLevel(levelId, user);
            assertEquals(result, sampleLevel);
            assertTrue(sampleLevel.isPublished());
        }

        @Test
        @DisplayName("it should throw an exception if the user is not the owner")
        void itShouldThrowWhenTheUserIsNotTheOwner() {
            String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
            String levelId = sampleLevel.getId();
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));

            assertThrows(SecurityException.class, () -> levelService.publishLevel(levelId, user));
        }

        @Test
        @DisplayName("it should throw an exception if the level is not completed")
        void itShouldThrowWhenTheLevelIsNotCompleted() {
            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();
            sampleLevel.setNeedsRecompletionBeforePublish(true);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));

            assertThrows(IllegalStateException.class, () -> levelService.publishLevel(levelId, user));
        }

        @Test
        @DisplayName("it should throw an exception if the level is already published")
        void itShouldThrowAnExceptionIfAlreadyPublished() {
            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();
            sampleLevel.setPublished(true);
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));

            assertThrows(IllegalStateException.class, () -> levelService.publishLevel(levelId, user));
        }

        @Test
        @DisplayName("it should throw an exception if level does not exist")
        void itThrowsWhenLevelDoesNotExist() {
            when(levelRepository.findById(any())).thenReturn(Optional.empty());
            assertThrows(NoSuchElementException.class, () -> levelService.publishLevel(sampleLevel.getId(), sampleLevel.getCreatorSwitchId()));
        }
    }

    @Nested
    @DisplayName("When unpublishing a level")
    class WhenUnpublishingALevel {

        @Test
        @DisplayName("it should work correctly if user is owner")
        void itShouldWorkAsExpected() {
            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();
            sampleLevel.setPublished(true);
            sampleLevel.setNeedsRecompletionBeforePublish(false);

            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            Level result = levelService.unpublishLevel(levelId, user);
            assertEquals(result, sampleLevel);
            assertFalse(sampleLevel.isPublished());
        }

        @Test
        @DisplayName("it should throw an exception if user is not owner")
        void itShouldThrowAnExceptionIfUserIsNotOwner() {
            String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
            String levelId = sampleLevel.getId();
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            sampleLevel.setPublished(true);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertThrows(SecurityException.class, () -> levelService.unpublishLevel(levelId, user));
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("it should throw an exception if the level is not published")
        void itShouldThrowAnExceptionIfLevelIsNotPublished() {
            String user = sampleLevel.getCreatorSwitchId();
            String levelId = sampleLevel.getId();
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            sampleLevel.setPublished(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertThrows(IllegalStateException.class, () -> levelService.unpublishLevel(levelId, user));
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("it should throw an exception if level does not exist")
        void itThrowsWhenLevelDoesNotExist() {
            when(levelRepository.findById(any())).thenReturn(Optional.empty());
            assertThrows(NoSuchElementException.class, () -> levelService.unpublishLevel(sampleLevel.getId(), sampleLevel.getCreatorSwitchId()));
        }

    }

    @Nested
    @DisplayName("When checking if a level is publishable")
    class WhenCheckingIfLevelIsPublishable {
        @Test
        @DisplayName("Returns true if a level is publishable")
        void itReturnsTrueIfLevelIsPublishable() {
            sampleLevel.setThumbnailUrl("http://example.com");
            sampleLevel.setThumbnailPublicId("abc123");
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            sampleLevel.setPublished(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertTrue(levelService.isLevelPublishable(sampleLevel.getId()));
        }

        @Test
        @DisplayName("Returns if a level is not publishable")
        void itReturnsFalseIfLevelIsNotPublishable() {
            sampleLevel.setNeedsRecompletionBeforePublish(true);
            sampleLevel.setPublished(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertFalse(levelService.isLevelPublishable(sampleLevel.getId()));
        }

        @Test
        @DisplayName("Returns if a level is not publishable")
        void itReturnsFalseIfLevelIsNotPublishable2() {
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            sampleLevel.setPublished(true);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertFalse(levelService.isLevelPublishable(sampleLevel.getId()));
        }

        @Test
        @DisplayName("Throws if level does not exist")
        void itThrowsWhenLevelDoesNotExist() {
            when(levelRepository.findById(any())).thenReturn(Optional.empty());
            assertThrows(NoSuchElementException.class, () -> levelService.isLevelPublishable(sampleLevel.getId()));
        }
    }

    @Nested
    @DisplayName("when marking level as edited")
    class WhenMarkingLevelAsEdited {

        @Test
        @DisplayName("it should work as intended")
        void itShouldWorkAsIntended() {

            sampleLevel.setPublished(false);
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            when(levelRepository.save(any(Level.class))).thenAnswer(invocation -> invocation.getArgument(0));
            Level result = levelService.markLevelAsEditedAfterCompletion(sampleLevel, sampleLevel.getCreatorSwitchId());
            assertEquals(result, sampleLevel);
            assertTrue(sampleLevel.needsRecompletionBeforePublish());
        }

        @Test
        @DisplayName("it should throw if the user is not the owner")
        void itShouldThrowIfUserIsNotOwner() {
            String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertThrows(SecurityException.class, () -> levelService.markLevelAsEditedAfterCompletion(sampleLevel, user));
        }

    }

    @Nested
    @DisplayName("When getting a level for play")
    class WhenGettingALevelForPlay {

        @Test
        @DisplayName("It should work as expected")
        void itShouldWorkAsExpected() {
            sampleLevel.setPublished(true);
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            Level result = levelService.getLevelForPlay(sampleLevel.getId(), sampleLevel.getCreatorSwitchId() + "Not owner");
            assertEquals(sampleLevel, result);
        }

        @Test
        @DisplayName("it should throw SecurityException when the level is not published and user is not owner")
        void itThrowsSecurityExceptionWhenLevelIsNotPublished() {
            sampleLevel.setPublished(false);
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            assertThrows(SecurityException.class, () -> levelService.getLevelForPlay(sampleLevel.getId(), sampleLevel.getCreatorSwitchId() + "Not owner"));
        }

        @Test
        @DisplayName("it should return an empty optional when level does not exist")
        void itThrowsNoSuchElementExceptionWhenLevelDoesNotExist() {
            when(levelRepository.findById(any())).thenReturn(Optional.empty());
            assertThrows(NoSuchElementException.class, () -> levelService.getLevelForPlay(sampleLevel.getId(), sampleLevel.getCreatorSwitchId()));
        }

        @Test
        @DisplayName("it should return the level when it is not published but the user is the owner")
        void itReturnsTheLevelWhenNotPublishedAndUserIsOwner() {
            sampleLevel.setPublished(false);
            sampleLevel.setNeedsRecompletionBeforePublish(true);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            Level result = levelService.getLevelForPlay(sampleLevel.getId(), sampleLevel.getCreatorSwitchId());
            assertEquals(result, sampleLevel);
        }

        @Test
        @DisplayName("it should work as expected when the level is published and user is owner")
        void itShouldWorkAsExpectedWhenLevelIsPublishedAndUserIsOwner() {
            sampleLevel.setPublished(true);
            sampleLevel.setNeedsRecompletionBeforePublish(false);
            when(levelRepository.findById(any())).thenReturn(Optional.of(sampleLevel));
            Level result = levelService.getLevelForPlay(sampleLevel.getId(), sampleLevel.getCreatorSwitchId());
            assertEquals(sampleLevel, result);
        }
    }


}