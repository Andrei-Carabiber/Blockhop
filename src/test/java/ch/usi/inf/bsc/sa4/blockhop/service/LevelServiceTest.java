package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@DisplayName("The Level Service")
class LevelServiceTest {

    @Autowired
    private LevelService levelService;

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
            Level highStatLevel = new Level("High", "U1", "D", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            //Mock IDs
            ReflectionTestUtils.setField(lowStatLevel, "id", "1");
            ReflectionTestUtils.setField(highStatLevel, "id", "2");

            when(levelRepository.findAllByPublishedTrue()).thenReturn(List.of(lowStatLevel, highStatLevel));

            when(attemptRepository.countAttemptsByLevelInPeriod(lowStatLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(1L);
            when(attemptRepository.countAttemptsByLevelInPeriod(highStatLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(99L);

            List<Level> actual = levelService.getPublishedLevels();

            assertEquals(2, actual.size());
            assertEquals("High", actual.get(0).getTitle());
            assertEquals("Low", actual.get(1).getTitle());
        }

        @Test
        @DisplayName("it should return all published levels sorted by completed attempts if asked")
        void itShouldReturnSortedByCompletedPublishedLevels() {
            Level lowCompletionLevel = new Level("Low", "U1", "D", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());
            Level highCompletionLevel = new Level("High", "U1", "D", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            //Mock IDs
            ReflectionTestUtils.setField(lowCompletionLevel, "id", "1");
            ReflectionTestUtils.setField(highCompletionLevel, "id", "2");

            when(levelRepository.findAllByPublishedTrue()).thenReturn(List.of(lowCompletionLevel, highCompletionLevel));

            when(attemptRepository.countAttemptsByLevelInPeriod(lowCompletionLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(200L);
            when(attemptRepository.countAttemptsByLevelInPeriod(highCompletionLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(100L);
            when(attemptRepository.countCompletedAttemptsByLevelInPeriod(lowCompletionLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(10L);
            when(attemptRepository.countCompletedAttemptsByLevelInPeriod(highCompletionLevel.getId(), LocalDateTime.MIN,
                    LocalDateTime.MAX)).thenReturn(99L);

            List<Level> actual = levelService.getPublishedLevelsByCompletedAttempts();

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

            assertThrows(IllegalArgumentException.class, () -> levelService.getLevelById(id));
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

            boolean result = levelService.updateLevelProperties(id, userId, newTitle, newDescription, new ClearCondition());

            assertTrue(result);
            assertEquals(newTitle, sampleLevel.getTitle());
            assertEquals(newDescription, sampleLevel.getDescription());
            verify(levelRepository).save(sampleLevel);
        }

        @Test
        @DisplayName("Should return false if the user is not the owner")
        void itShouldReturnFalseIfUserIsNotOwner() {
            String id = "level-123";
            String userId = "WrongUser";

            boolean result = levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition());

            assertFalse(result);
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("Should return false if the level is already published")
        void itShouldReturnFalseIfLevelIsPublished() {
            String id = "level-123";
            String userId = "User1";
            sampleLevel.setPublished(true);

            boolean result = levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition());

            assertFalse(result);
            verify(levelRepository, never()).save(any(Level.class));
        }

        @Test
        @DisplayName("Should throw an exception if the level is not found")
        void itShouldThrowAnExceptionIfLevelIsNotFound() {
            String id = "Invalid ID";
            String userId = "User1";

            when(levelRepository.findById(id)).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () -> levelService.updateLevelProperties(id, userId, "Title", "Desc", new ClearCondition()));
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

            assertThrows(IllegalArgumentException.class, () -> levelService.duplicateOwnLevel(sampleLevel, userId));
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
            newWorldLayer.setTile(5,5,10);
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
            Level level = new Level("Title", "User1", "Description", new WorldLayer(), new ObjectLayer(),
                    new ClearCondition());

            ReflectionTestUtils.setField(level, "id", "1");

            when(attemptRepository.countAttemptsByLevelInPeriod(level.getId(), LocalDateTime.MIN, LocalDateTime.MAX)).thenReturn(10L);
            when(attemptRepository.countCompletedAttemptsByLevelInPeriod(level.getId(), LocalDateTime.MIN, LocalDateTime.MAX)).thenReturn(2L);

            LevelService.LevelStats stats = levelService.getLevelStats(level);

            assertEquals(10, stats.players());
            assertEquals(2, stats.playersThatCompleted());
            assertEquals(0.2, stats.ratio());
        }


    }

}
