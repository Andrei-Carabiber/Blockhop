package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;
import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.opentest4j.TestAbortedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

/**
 * Tests for the LevelService class.
 */
@SpringBootTest
@DisplayName("In the Level Service class")
class LevelServiceTest {

        /**
         * constant for condition
         */
        public static final String KILL_ENEMIES = "KILL_ENEMIES";
        /**
         * The LevelService instance.
         */
        @Autowired
        private LevelService levelService;

        /**
         * The Cloudinary instance.
         */
        @MockitoBean
        private Cloudinary cloudinary;

        /**
         * The LevelRepository instance.
         */
        @MockitoBean
        private LevelRepository levelRepository;

        /**
         * The AttemptRepository instance
         */
        @MockitoBean
        private AttemptRepository attemptRepository;

        /**
         * A sample Level.
         */
        private Level sampleLevel;

        // Constants
        /**
         * A sample description.
         */
        private static final String DESCRIPTION = "Description";
        
        /**
         * A sample level name.
         */
        private static final String LEVEL_1 = "Level 1";

        /**
         * A sample new description.
         */
        private static final String NEW_DESCRIPTION = "New Description";

        /// A sample level ID used throughout the test suites.
        private static final String LEVEL = "level-123";

        /**
         * A sample user ID used throughout the test suites.
         */
        private static final String USER_ID = "User1";

        /**
         * A sample level title used throughout the test suites.
         */
        private static final String TITLE = "Title";

        /**
         * A sample theme value used throughout the test suites.
         */
        private static final String SAND = "SAND";

        /**
         * A sample thumbnail value used throughout the test suites.
         */
        private static final String THUMBNAIL = "thumb123";

        // Mock Database
        @BeforeEach
        void setUp() {
                sampleLevel = new Level(LEVEL, USER_ID, TITLE, new WorldLayer(), new ObjectLayer(),
                                new ClearCondition());
        }

        /**
         * Test class for getPublishedLevels(LevelSortType sortBy, LevelOrderType
         * order).
         */
        @Nested
        @DisplayName("When getting all levels")
        class WhenGettingPublishedLevels {

                @Test
                @DisplayName("it should return published levels sorted by ratio")
                void itShouldReturnSortedByRatio() {
                        Mockito.when(levelRepository.getLevelsSortedByRatio())
                                        .thenReturn(List.of(sampleLevel));

                        final List<Level> result = levelService.getPublishedLevels(LevelSortType.RATIO,
                                        LevelOrderType.DESC);

                        Assertions.assertEquals(1, result.size());
                }

                @Test
                @DisplayName("it should reverse levels when ascending order requested")
                void itShouldReverseForAscendingOrder() {
                        final Level first = new Level("A", "U1", "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());
                        final Level second = new Level("B", "U1", "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());

                        Mockito.when(levelRepository.getLevelsSortedByAttempts())
                                        .thenReturn(List.of(first, second));

                        final List<Level> result = levelService.getPublishedLevels(LevelSortType.ATTEMPTS,
                                        LevelOrderType.ASC);

                        Assertions.assertEquals("B", result.get(0).getTitle());
                }

                @Test
                @DisplayName("it should return all published levels sorted by player count")
                void itShouldReturnSortedPublishedLevels() {
                        final Level lowStatLevel = new Level("Low", "U1", "D", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());
                        final Level highStatLevel = new Level("High", "U1", "D", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());

                        // Mock IDs
                        ReflectionTestUtils.setField(lowStatLevel, "id", "1");
                        ReflectionTestUtils.setField(highStatLevel, "id", "2");

                        Mockito.when(levelRepository.getLevelsSortedByAttempts())
                                        .thenReturn(List.of(highStatLevel, lowStatLevel));

                        final List<Level> actual = levelService.getPublishedLevels(LevelSortType.ATTEMPTS,
                                        LevelOrderType.DESC);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(2, actual.size()),
                                        () -> Assertions.assertEquals("High", actual.get(0).getTitle()),
                                        () -> Assertions.assertEquals("Low", actual.get(1).getTitle()));
                }
        }

        /**
         * Test class for createLevel().
         */
        @DisplayName("When creating a level")
        @Nested
        class WhenCreatingALevel {

                @Test
                @DisplayName("it should throw when clear condition type is null")
                void itShouldThrowWhenClearConditionTypeIsNull() {
                        Assertions.assertThrows(IllegalArgumentException.class, () -> levelService.createLevel(
                                        USER_ID,
                                        new CreateLevelDto(
                                                        USER_ID,
                                                        TITLE,
                                                        DESCRIPTION,
                                                        new ClearConditionDto("", 1),
                                                        null)));
                }

                @Test
                @DisplayName("it should save and return the new level")
                void itShouldSaveAndReturnTheNewLevel() {
                        final WorldLayer worldLayer = new WorldLayer();
                        final ObjectLayer objectLayer = new ObjectLayer();
                        final ClearCondition clearCondition = new ClearCondition();
                        final Level levelToSave = new Level(TITLE, USER_ID, DESCRIPTION, worldLayer, objectLayer,
                                        clearCondition);

                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(levelToSave);

                        final Level created = levelService.createLevel(TITLE, USER_ID, DESCRIPTION, worldLayer,
                                        objectLayer,
                                        clearCondition);

                        Mockito.verify(levelRepository).save(ArgumentMatchers.any(Level.class));
                        Assertions.assertEquals(levelToSave, created);
                }

                @Test
                @DisplayName("it should save and return the new level when giving clearCondition by valid params")
                void itShouldSaveAndReturnWhenGivingParams() {
                        final WorldLayer worldLayer = new WorldLayer();
                        final ObjectLayer objectLayer = new ObjectLayer();
                        final Level levelToSave = new Level(TITLE, USER_ID, DESCRIPTION, worldLayer, objectLayer,
                                        new ClearCondition(ClearConditionType.KILL_ENEMIES, 1));
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(levelToSave);

                        final Level created = levelService.createLevel(USER_ID, worldLayer, objectLayer,
                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), null));
                        Mockito.verify(levelRepository).save(ArgumentMatchers.any(Level.class));
                        Assertions.assertEquals(levelToSave, created);
                }

                @Test
                @DisplayName("it should throw an exception when giving invalid clearCondition params")
                void itShouldThrowExceptionWhenGivingInvalidParams() {
                        final WorldLayer worldLayer = new WorldLayer();
                        final ObjectLayer objectLayer = new ObjectLayer();
                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> levelService.createLevel(USER_ID, worldLayer,
                                                        objectLayer,
                                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                                        new ClearConditionDto("INVALID", 1), null)));
                }

                @Test
                @DisplayName("It should return the level when called without worldLayer and ObjectLayer")
                void itShouldReturnTheLevelWhenCalledWithoutWorldLayerAndObjectLayer() {
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level level = levelService.createLevel(USER_ID,
                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), null));
                        Mockito.verify(levelRepository).save(ArgumentMatchers.any(Level.class));
                        Assertions.assertEquals(level,
                                        new Level(TITLE, USER_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                                                        new ClearCondition(ClearConditionType.KILL_ENEMIES, 1)));
                }

                @Test
                @DisplayName("It should throw an exception when called without worldLayer and ObjectLayer and invalid ClearCondition Types")
                void itShouldThrowExceptionWhenCalledWithoutWorldLayerAndObjectLayerAndInvalidClearConditionValues() {
                        Assertions.assertThrows(IllegalArgumentException.class, () -> levelService.createLevel(USER_ID,
                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                        new ClearConditionDto("INVALID", 1), null)));
                }

                @Test
                @DisplayName("it should set the theme when a valid theme is provided")
                void itShouldSetThemeWhenValid() {
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level level = levelService.createLevel(USER_ID,
                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), "SAND"));
                        Assertions.assertEquals("SAND", level.getTheme());
                }

                @Test
                @DisplayName("it should throw when an invalid theme is provided")
                void itShouldThrowWhenThemeIsInvalid() {
                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> levelService.createLevel(USER_ID,
                                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                                        new ClearConditionDto(KILL_ENEMIES, 1),
                                                                        "INVALID_THEME")));
                }

                @Test
                @DisplayName("it should throw when clear condition type is null")
                void itShouldThrowWhenClearConditionTypeIsNullWithWorldLayer() {
                        final WorldLayer worldLayer = new WorldLayer();
                        final ObjectLayer objectLayer = new ObjectLayer();
                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> levelService.createLevel(USER_ID, worldLayer, objectLayer,
                                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                                        new ClearConditionDto("", 1), null)));
                }

                @Test
                @DisplayName("it should set theme when creating with worldLayer and valid theme")
                void itShouldSetThemeWhenCreatingWithWorldLayer() {
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level level = levelService.createLevel(USER_ID, new WorldLayer(), new ObjectLayer(),
                                        new CreateLevelDto(USER_ID, TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), SAND));
                        Assertions.assertEquals(SAND, level.getTheme());
                }
        }

        /**
         * Test class for getLevelById(String id).
         */
        @DisplayName("When getting a level by id")
        @Nested
        class WhenGettingALevelById {

                @Test
                @DisplayName("it should return the level")
                void itShouldReturnTheLevelWhenGivenValidID() {
                        final String id = LEVEL_1;

                        Mockito.when(levelRepository.findById(LEVEL_1)).thenReturn(Optional.of(sampleLevel));

                        final Level level = levelService.getLevelById(id);

                        final Optional<Level> actualLevel = levelRepository.findById(LEVEL_1);

                        if (actualLevel.isEmpty()) {
                                throw new TestAbortedException("Level missing from Setup Function, review tests!");
                        }

                        Assertions.assertEquals(actualLevel.get(), level);
                }

                @Test
                @DisplayName("it should throw an exception when given an invalid ID")
                void itShouldThrowAnExceptionWhenGivenInvalidID() {
                        final String id = "Invalid ID";

                        Mockito.when(levelRepository.findById(id)).thenReturn(Optional.empty());

                        Assertions.assertThrows(NoSuchElementException.class, () -> levelService.getLevelById(id));
                }
        }

        /**
         * Test class for updateLevelProperties(String id, String userId,
         * String title, String description, ClearCondition clearCondition).
         */
        @DisplayName("When updating a level")
        @Nested
        class WhenUpdatingALevel {

                @BeforeEach
                void setUp2() {
                        Mockito.when(levelRepository.findById(LEVEL)).thenReturn(Optional.of(sampleLevel));
                }

                @Test
                @DisplayName("it should not replace clear condition when unchanged")
                void itShouldNotReplaceClearConditionWhenUnchanged() {
                        sampleLevel.setClearCondition(
                                        new ClearCondition(ClearConditionType.KILL_ENEMIES, 1));

                        Mockito.when(levelRepository.save(Mockito.any()))
                                        .thenReturn(sampleLevel);

                        levelService.updateLevelProperties(
                                        LEVEL,
                                        USER_ID,
                                        new UpdateLevelPropertiesDto(
                                                        TITLE,
                                                        DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1),
                                                        null));

                        Mockito.verify(levelRepository).save(sampleLevel);
                }

                @Test
                @DisplayName("Should update correctly if level is unpublished and the user is the owner")
                void itShouldUpdateCorrectlyIfLevelIsUnpublishedAndTheUserIsTheOwner() {
                        final String newTitle = "New Title";
                        final String newDescription = NEW_DESCRIPTION;

                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(sampleLevel);

                        final Level updated = levelService.updateLevelProperties(LEVEL, USER_ID,
                                        new UpdateLevelPropertiesDto(newTitle, newDescription,
                                                        new ClearConditionDto("", 0), null),
                                        new ClearCondition());

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(updated, sampleLevel),
                                        () -> Assertions.assertEquals(newTitle, sampleLevel.getTitle()),
                                        () -> Assertions.assertEquals(newDescription, sampleLevel.getDescription()));
                        Mockito.verify(levelRepository).save(sampleLevel);
                }

                @Test
                @DisplayName("Should return false if the user is not the owner")
                void itShouldThrowIfUserIsNotOwner() {
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.updateLevelProperties(LEVEL, "WrongUser",
                                                        new UpdateLevelPropertiesDto(TITLE, NEW_DESCRIPTION,
                                                                        new ClearConditionDto("", 0), null),
                                                        new ClearCondition()));
                        Mockito.verify(levelRepository, Mockito.never()).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("Should return false if the level is already published")
                void itShouldReturnFalseIfLevelIsPublished() {
                        sampleLevel.setPublished(true);

                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> levelService.updateLevelProperties(LEVEL, USER_ID,
                                                        new UpdateLevelPropertiesDto(TITLE, NEW_DESCRIPTION,
                                                                        new ClearConditionDto("", 0), null),
                                                        new ClearCondition()));

                        Mockito.verify(levelRepository, Mockito.never()).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("Should throw an exception if the level is not found")
                void itShouldThrowAnExceptionIfLevelIsNotFound() {
                        Mockito.when(levelRepository.findById("Invalid ID")).thenReturn(Optional.empty());

                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.updateLevelProperties("Invalid ID", USER_ID,
                                                        new UpdateLevelPropertiesDto(TITLE, NEW_DESCRIPTION,
                                                                        new ClearConditionDto("", 0), null),
                                                        new ClearCondition()));
                }

                @Test
                @DisplayName("Should work as intended if level is unpublished, user is the owner and the clearCondition params are valid")
                void itShouldWorkAsExpectedWhenParamsAreValid() {
                        final String newTitle = "New Title";
                        final String newDescription = NEW_DESCRIPTION;

                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(sampleLevel);

                        final Level updated = levelService.updateLevelProperties(LEVEL, USER_ID,
                                        new UpdateLevelPropertiesDto(
                                                        newTitle, newDescription,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), null));

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(updated, sampleLevel),
                                        () -> Assertions.assertEquals(newTitle, sampleLevel.getTitle()),
                                        () -> Assertions.assertEquals(newDescription, sampleLevel.getDescription()),
                                        () -> Assertions.assertEquals(
                                                        new ClearCondition(ClearConditionType.KILL_ENEMIES, 1),
                                                        updated.getClearCondition()));
                        Mockito.verify(levelRepository).save(sampleLevel);
                }

                @Test
                @DisplayName("Should throw when clear Condition params are invalid")
                void itShouldThrowWhenParamsAreInvalid() {
                        final String newTitle = "New Title";
                        final String newDescription = NEW_DESCRIPTION;

                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> levelService.updateLevelProperties(LEVEL,
                                                        USER_ID,
                                                        new UpdateLevelPropertiesDto(newTitle, newDescription,
                                                                        new ClearConditionDto("INVALID", 1), null)));
                }

                @Test
                @DisplayName("Should update the theme when a valid theme is provided")
                void itShouldUpdateThemeWhenValid() {
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(sampleLevel);
                        levelService.updateLevelProperties(LEVEL, USER_ID,
                                        new UpdateLevelPropertiesDto(TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), "SNOW"));
                        Assertions.assertEquals("SNOW", sampleLevel.getTheme());
                }

                @Test
                @DisplayName("Should throw when an invalid theme is provided on update")
                void itShouldThrowWhenThemeIsInvalidOnUpdate() {
                        Assertions.assertThrows(IllegalArgumentException.class,
                                        () -> levelService.updateLevelProperties(LEVEL, USER_ID,
                                                        new UpdateLevelPropertiesDto(TITLE,
                                                                        DESCRIPTION,
                                                                        new ClearConditionDto(KILL_ENEMIES, 1),
                                                                        "INVALID_THEME")));
                }

                @Test
                @DisplayName("Should update theme when using overload with newCondition")
                void itShouldUpdateThemeWithNewConditionOverload() {
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class))).thenReturn(sampleLevel);
                        levelService.updateLevelProperties(LEVEL, USER_ID,
                                        new UpdateLevelPropertiesDto(TITLE, DESCRIPTION,
                                                        new ClearConditionDto(KILL_ENEMIES, 1), SAND),
                                        new ClearCondition(ClearConditionType.KILL_ENEMIES, 1));
                        Assertions.assertEquals(SAND, sampleLevel.getTheme());
                }
        }

        /**
         * Test class for getLevelsCreatedByUser(String userId)
         */
        @DisplayName("When getting levels created by a user")
        @Nested
        class WhenGettingLevelsCreatedByUser {

                @Test
                @DisplayName("it should return all levels created by the user")
                void itShouldReturnAllLevelsCreatedByUser() {
                        final Level secondLevel = new Level(LEVEL_1, USER_ID, DESCRIPTION, new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition());

                        final List<Level> expected = List.of(sampleLevel, secondLevel);

                        Mockito.when(levelRepository.findAllByCreatorSwitchId(USER_ID)).thenReturn(expected);

                        final List<Level> actual = levelService.getLevelsCreatedByUser(USER_ID);

                        Assertions.assertEquals(expected, actual);
                        Mockito.verify(levelRepository).findAllByCreatorSwitchId(USER_ID);
                }
        }

        /**
         * Test class for duplicateOwnLevel(Level level, String userId)
         */
        @DisplayName("When duplicating a level")
        @Nested
        class WhenDuplicatingALevel {

                @Test
                @DisplayName("it should create a copy if the user is the owner")
                void itShouldCreateACopyIfUserIsOwner() {
                        final Level original = new Level("Original", USER_ID, DESCRIPTION, new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition());

                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));

                        final Level duplicated = levelService.duplicateOwnLevel(original, USER_ID);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals("Original (Copy)", duplicated.getTitle()),
                                        () -> Assertions.assertEquals(USER_ID, duplicated.getCreatorSwitchId()));
                        Mockito.verify(levelRepository).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("it should have published status set to false on duplication")
                void itShouldHavePublishedStatusSetToFalse() {
                        sampleLevel.setPublished(true);

                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));

                        final Level duplicate = levelService.duplicateOwnLevel(sampleLevel, USER_ID);

                        Assertions.assertAll(
                                        () -> Assertions.assertFalse(duplicate.isPublished()),
                                        () -> Assertions.assertEquals(LEVEL + " (Copy)", duplicate.getTitle()));
                }

                @Test
                @DisplayName("it should throw an exception if the user is not the owner")
                void itShouldThrowExceptionIfUserIsNotOwner() {
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.duplicateOwnLevel(sampleLevel, "InvalidUser"));
                        Mockito.verify(levelRepository, Mockito.never()).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("the copy should be a different object")
                void theCopyShouldBeADifferentObject() {
                        final Level original = new Level("Original", USER_ID, DESCRIPTION, new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition());
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level duplicate = levelService.duplicateOwnLevel(original, USER_ID);

                        Assertions.assertAll(
                                        () -> Assertions.assertNotSame(original, duplicate),
                                        () -> Assertions.assertNotSame(original.getTitle(), duplicate.getTitle()),
                                        () -> Assertions.assertNotSame(original.getWorldLayer(),
                                                        duplicate.getWorldLayer()),
                                        () -> Assertions.assertNotSame(original.getObjectLayer(),
                                                        duplicate.getObjectLayer()),
                                        () -> Assertions.assertNotSame(original.getClearCondition(),
                                                        duplicate.getClearCondition()),
                                        () -> {
                                                duplicate.setClearCondition(
                                                                new ClearCondition(ClearConditionType.KILL_ENEMIES, 2));
                                                Assertions.assertNotEquals(original.getClearCondition(),
                                                                duplicate.getClearCondition());
                                        },
                                        () -> {
                                                final WorldLayer newWorldLayer = new WorldLayer();
                                                newWorldLayer.setTile(5, 5, 10);
                                                duplicate.setWorldLayer(newWorldLayer);
                                                Assertions.assertNotEquals(original.getWorldLayer(),
                                                                duplicate.getWorldLayer());
                                        });
                }
        }

        /**
         * Test class for deleteOwnLevel(String levelId, String userId).
         */
        @Nested
        @DisplayName("When deleting a level")
        class WhenDeletingALevel {

                @Test
                @DisplayName("it should delete the level when the user is the owner and there is no thumbnail")
                void itShouldDeleteLevelWhenOwnerAndNoThumbnail() {
                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        levelService.deleteOwnLevel(sampleLevel.getId(), USER_ID);

                        Mockito.verify(levelRepository).delete(sampleLevel);
                }

                @Test
                @DisplayName("it should throw SecurityException when the user is not the owner")
                void itShouldThrowWhenUserIsNotOwner() {
                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.deleteOwnLevel(sampleLevel.getId(), "WrongUser"));

                        Mockito.verify(levelRepository, Mockito.never()).delete(ArgumentMatchers.any());
                }

                @Test
                @DisplayName("it should throw NoSuchElementException when the level does not exist")
                void itShouldThrowWhenLevelDoesNotExist() {
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.empty());

                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.deleteOwnLevel("nonexistent-id", USER_ID));

                        Mockito.verify(levelRepository, Mockito.never()).delete(ArgumentMatchers.any());
                }

                @Test
                @DisplayName("it should delete the thumbnail from Cloudinary before deleting the level")
                void itShouldDeleteThumbnailBeforeDeletingLevel() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setThumbnailPublicId(THUMBNAIL);
                        sampleLevel.setThumbnailUrl("http://img.com/thumb.jpg");

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        levelService.deleteOwnLevel(sampleLevel.getId(), USER_ID);

                        Mockito.verify(uploader).destroy(Mockito.eq(THUMBNAIL), ArgumentMatchers.anyMap());
                        Mockito.verify(levelRepository).delete(sampleLevel);
                        Assertions.assertEquals("", sampleLevel.getThumbnailPublicId());
                        Assertions.assertEquals("", sampleLevel.getThumbnailUrl());
                }

                @Test
                @DisplayName("it should throw ServerErrorException when Cloudinary deletion fails")
                void itShouldThrowServerErrorWhenCloudinaryFails() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setThumbnailPublicId(THUMBNAIL);
                        sampleLevel.setThumbnailUrl("http://img.com/thumb.jpg");

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        Mockito.doThrow(new IOException())
                                        .when(uploader)
                                        .destroy(Mockito.eq(THUMBNAIL), ArgumentMatchers.anyMap());

                        Assertions.assertThrows(ServerErrorException.class,
                                        () -> levelService.deleteOwnLevel(sampleLevel.getId(), USER_ID));

                        Mockito.verify(levelRepository, Mockito.never()).delete(ArgumentMatchers.any());
                }
        }

        /**
         * Test class for getLevelStats(Level level).
         */
        @DisplayName("When getting player statistics of a level")
        @Nested
        class WhenGettingPlayerStats {

                @Test
                @DisplayName("it should return zero stats when repository returns null counts")
                void itShouldReturnZeroStatsWhenCountsAreNull() {
                        ReflectionTestUtils.setField(sampleLevel, "id", "1");

                        Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                                        Mockito.eq("1"), Mockito.any(), Mockito.any()))
                                        .thenReturn(null);

                        Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                                        Mockito.eq("1"), Mockito.any(), Mockito.any()))
                                        .thenReturn(null);

                        final LevelService.LevelStats stats = levelService.getLevelStats(sampleLevel);

                        Assertions.assertEquals(0, stats.players());
                }

                @Test
                @DisplayName("it should use lastPublishedAt as stats start date when present")
                void itShouldUseLastPublishedAtWhenPresent() {
                        final LocalDateTime publishedAt = LocalDateTime.now().minusDays(1);
                        sampleLevel.setLastPublishedAt(publishedAt);

                        ReflectionTestUtils.setField(sampleLevel, "id", "1");

                        Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(
                                        Mockito.eq("1"), Mockito.any(), Mockito.any()))
                                        .thenReturn(1);

                        Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                                        Mockito.eq("1"), Mockito.any(), Mockito.any()))
                                        .thenReturn(1);

                        final LevelService.LevelStats stats = levelService.getLevelStats(sampleLevel);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(1, stats.players()),
                                        () -> Assertions.assertEquals(1, stats.playersThatCompleted()),
                                        () -> Assertions.assertEquals(1.0, stats.ratio()));

                        Mockito.verify(attemptRepository)
                                        .countDistinctPlayersByLevelInPeriod(
                                                        Mockito.eq("1"),
                                                        Mockito.eq(publishedAt),
                                                        Mockito.any());

                        Mockito.verify(attemptRepository)
                                        .countDistinctPlayersCompletedByLevelInPeriod(
                                                        Mockito.eq("1"),
                                                        Mockito.eq(publishedAt),
                                                        Mockito.any());
                }

                @Test
                @DisplayName("it should give the correct stats for the level")
                void itShouldGiveTheCorrectStatsForTheLevel() {
                        final Level level = new Level(TITLE, USER_ID, DESCRIPTION, new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());

                        ReflectionTestUtils.setField(level, "id", "1");

                        Mockito.when(attemptRepository.countDistinctPlayersByLevelInPeriod(Mockito.eq(level.getId()),
                                        ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(10);
                        Mockito.when(attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(
                                        Mockito.eq(level.getId()),
                                        ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(2);

                        final LevelService.LevelStats stats = levelService.getLevelStats(level);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(10, stats.players()),
                                        () -> Assertions.assertEquals(2, stats.playersThatCompleted()),
                                        () -> Assertions.assertEquals(0.2, stats.ratio()));
                }
        }

        /**
         * Test class for publishLevel(String levelId, String user).
         */
        @DisplayName("When publishing a level")
        @Nested
        class WhenPublishingALevel {

                @Test
                @DisplayName("it should throw an exception if there's no thumbnail")
                void itShouldThrowWhenThereIsNoThumbnail() {
                        Assertions.assertAll(
                                        () -> Assertions.assertFalse(sampleLevel.isPublished()),
                                        () -> Assertions.assertTrue(sampleLevel.needsRecompletionBeforePublish()),
                                        () -> Assertions.assertTrue(sampleLevel.getThumbnailUrl().isEmpty()),
                                        () -> Assertions.assertTrue(sampleLevel.getThumbnailPublicId().isEmpty()),
                                        () -> Assertions.assertFalse(sampleLevel.isPublishable()),
                                        () -> {
                                                final String user = sampleLevel.getCreatorSwitchId();
                                                final String levelId = sampleLevel.getId();
                                                sampleLevel.setNeedsRecompletionBeforePublish(false);
                                                Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                                                .thenAnswer(invocation -> invocation.getArgument(0));
                                                Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                                                .thenReturn(Optional.of(sampleLevel));
                                                Assertions.assertThrows(IllegalStateException.class,
                                                                () -> levelService.publishLevel(levelId, user));
                                        });
                }

                @Test
                @DisplayName("it should work correctly if the user is the creator, the level is completed, and there's a thumbnail")
                void itShouldPublishTheLevelWithCorrectUserAndCompletionAndThumbnail() {
                        sampleLevel.setThumbnailUrl("https://example.com/img.jpg");
                        sampleLevel.setThumbnailPublicId("abc123");

                        Assertions.assertAll(
                                        () -> Assertions.assertFalse(sampleLevel.isPublished()),
                                        () -> Assertions.assertFalse(sampleLevel.getThumbnailUrl().isEmpty()),
                                        () -> Assertions.assertFalse(sampleLevel.getThumbnailPublicId().isEmpty()),
                                        () -> {
                                                sampleLevel.setNeedsRecompletionBeforePublish(false);
                                                Assertions.assertTrue(sampleLevel.isPublishable());
                                        },
                                        () -> {
                                                final String user = sampleLevel.getCreatorSwitchId();
                                                final String levelId = sampleLevel.getId();
                                                Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                                                .thenAnswer(invocation -> invocation.getArgument(0));
                                                Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                                                .thenReturn(Optional.of(sampleLevel));
                                                Level result = levelService.publishLevel(levelId, user);
                                                Assertions.assertEquals(result, sampleLevel);
                                                Assertions.assertTrue(sampleLevel.isPublished());
                                        });
                }

                @Test
                @DisplayName("it should throw an exception if the user is not the owner")
                void itShouldThrowWhenTheUserIsNotTheOwner() {
                        final String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.publishLevel(levelId, user));
                }

                @Test
                @DisplayName("it should throw an exception if the level is not completed")
                void itShouldThrowWhenTheLevelIsNotCompleted() {
                        final String user = sampleLevel.getCreatorSwitchId();
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setNeedsRecompletionBeforePublish(true);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> levelService.publishLevel(levelId, user));
                }

                @Test
                @DisplayName("it should throw an exception if the level is already published")
                void itShouldThrowAnExceptionIfAlreadyPublished() {
                        final String user = sampleLevel.getCreatorSwitchId();
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setPublished(true);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> levelService.publishLevel(levelId, user));
                }

                @Test
                @DisplayName("it should throw an exception if level does not exist")
                void itThrowsWhenLevelDoesNotExist() {
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any())).thenReturn(Optional.empty());
                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.publishLevel(sampleLevel.getId(),
                                                        sampleLevel.getCreatorSwitchId()));
                }
        }

        /**
         * Test class for unpublishLevel(String levelId, String user).
         */
        @Nested
        @DisplayName("When unpublishing a level")
        class WhenUnpublishingALevel {

                @Test
                @DisplayName("it should work correctly if user is owner")
                void itShouldWorkAsExpected() {
                        final String user = sampleLevel.getCreatorSwitchId();
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setPublished(true);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);

                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level result = levelService.unpublishLevel(levelId, user);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(result, sampleLevel),
                                        () -> Assertions.assertFalse(sampleLevel.isPublished()));
                }

                @Test
                @DisplayName("it should throw an exception if user is not owner")
                void itShouldThrowAnExceptionIfUserIsNotOwner() {
                        final String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        sampleLevel.setPublished(true);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.unpublishLevel(levelId, user));
                        Mockito.verify(levelRepository, Mockito.never()).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("it should throw an exception if the level is not published")
                void itShouldThrowAnExceptionIfLevelIsNotPublished() {
                        final String user = sampleLevel.getCreatorSwitchId();
                        final String levelId = sampleLevel.getId();
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        sampleLevel.setPublished(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(IllegalStateException.class,
                                        () -> levelService.unpublishLevel(levelId, user));
                        Mockito.verify(levelRepository, Mockito.never()).save(ArgumentMatchers.any(Level.class));
                }

                @Test
                @DisplayName("it should throw an exception if level does not exist")
                void itThrowsWhenLevelDoesNotExist() {
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any())).thenReturn(Optional.empty());
                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.unpublishLevel(sampleLevel.getId(),
                                                        sampleLevel.getCreatorSwitchId()));
                }
        }

        /**
         * Test class for isLevelPublishable(String levelId).
         */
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
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertTrue(levelService.isLevelPublishable(sampleLevel.getId()));
                }

                @Test
                @DisplayName("Returns if a level is not publishable")
                void itReturnsFalseIfLevelIsNotPublishable() {
                        sampleLevel.setNeedsRecompletionBeforePublish(true);
                        sampleLevel.setPublished(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertFalse(levelService.isLevelPublishable(sampleLevel.getId()));
                }

                @Test
                @DisplayName("Returns if a level is not publishable")
                void itReturnsFalseIfLevelIsNotPublishable2() {
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        sampleLevel.setPublished(true);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertFalse(levelService.isLevelPublishable(sampleLevel.getId()));
                }

                @Test
                @DisplayName("Throws if level does not exist")
                void itThrowsWhenLevelDoesNotExist() {
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any())).thenReturn(Optional.empty());
                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.isLevelPublishable(sampleLevel.getId()));
                }
        }

        /**
         * Test class for markLevelAsEditedAfterCompletion(Level level, String user).
         */
        @Nested
        @DisplayName("when marking level as edited")
        class WhenMarkingLevelAsEdited {

                @Test
                @DisplayName("it should work as intended")
                void itShouldWorkAsIntended() {
                        sampleLevel.setPublished(false);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Mockito.when(levelRepository.save(ArgumentMatchers.any(Level.class)))
                                        .thenAnswer(invocation -> invocation.getArgument(0));
                        final Level result = levelService.markLevelAsEditedAfterCompletion(sampleLevel,
                                        sampleLevel.getCreatorSwitchId());

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(result, sampleLevel),
                                        () -> Assertions.assertTrue(sampleLevel.needsRecompletionBeforePublish()));
                }

                @Test
                @DisplayName("it should throw if the user is not the owner")
                void itShouldThrowIfUserIsNotOwner() {
                        final String user = sampleLevel.getCreatorSwitchId() + " Not Creator ";
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.markLevelAsEditedAfterCompletion(sampleLevel, user));
                }
        }

        /**
         * Test class for getLevelForPlay(String levelId, String user).
         */
        @Nested
        @DisplayName("When getting a level for play")
        class WhenGettingALevelForPlay {

                @Test
                @DisplayName("It should work as expected")
                void itShouldWorkAsExpected() {
                        sampleLevel.setPublished(true);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        final Level result = levelService.getLevelForPlay(sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId() + "Not owner");
                        Assertions.assertEquals(sampleLevel, result);
                }

                @Test
                @DisplayName("it should throw SecurityException when the level is not published and user is not owner")
                void itThrowsSecurityExceptionWhenLevelIsNotPublished() {
                        sampleLevel.setPublished(false);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        Assertions.assertThrows(SecurityException.class,
                                        () -> levelService.getLevelForPlay(sampleLevel.getId(),
                                                        sampleLevel.getCreatorSwitchId() + "Not owner"));
                }

                @Test
                @DisplayName("it should return an empty optional when level does not exist")
                void itThrowsNoSuchElementExceptionWhenLevelDoesNotExist() {
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any())).thenReturn(Optional.empty());
                        Assertions.assertThrows(NoSuchElementException.class,
                                        () -> levelService.getLevelForPlay(sampleLevel.getId(),
                                                        sampleLevel.getCreatorSwitchId()));
                }

                @Test
                @DisplayName("it should return the level when it is not published but the user is the owner")
                void itReturnsTheLevelWhenNotPublishedAndUserIsOwner() {
                        sampleLevel.setPublished(false);
                        sampleLevel.setNeedsRecompletionBeforePublish(true);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        final Level result = levelService.getLevelForPlay(sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId());
                        Assertions.assertEquals(result, sampleLevel);
                }

                @Test
                @DisplayName("it should work as expected when the level is published and user is owner")
                void itShouldWorkAsExpectedWhenLevelIsPublishedAndUserIsOwner() {
                        sampleLevel.setPublished(true);
                        sampleLevel.setNeedsRecompletionBeforePublish(false);
                        Mockito.when(levelRepository.findById(ArgumentMatchers.any()))
                                        .thenReturn(Optional.of(sampleLevel));
                        final Level result = levelService.getLevelForPlay(sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId());
                        Assertions.assertEquals(sampleLevel, result);
                }
        }

        /**
         * Test class for thumbnail upload
         */
        @Nested
        @DisplayName("When uploading a thumbnail")
        class WhenUploadingThumbnail {

                /**
                 * constant for abc literal
                 */
                public static final String ABC = "abc";

                @Test
                @DisplayName("it should reject thumbnail upload by non-owner")
                void uploadThumbnailRejectsNonOwner() {
                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        final MultipartFile file = Mockito.mock(MultipartFile.class);

                        Assertions.assertThrows(SecurityException.class, () -> levelService.uploadThumbnail(
                                        sampleLevel.getId(),
                                        "WrongUser",
                                        file));
                }

                @Test
                @DisplayName("it should reject thumbnail upload for published level")
                void uploadThumbnailRejectsPublishedLevel() {
                        sampleLevel.setPublished(true);

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        final MultipartFile file = Mockito.mock(MultipartFile.class);

                        Assertions.assertThrows(IllegalStateException.class, () -> levelService.uploadThumbnail(
                                        sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId(),
                                        file));
                }

                @Test
                @DisplayName("it should upload a thumbnail when owner uploads to unpublished level")
                void uploadThumbnailWorks() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setPublished(false);

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        final Map<String, Object> result = new ConcurrentHashMap<>();
                        result.put("public_id", "abc123");
                        result.put("secure_url", "http://img.com/x.jpg");

                        Mockito.when(uploader.upload(
                                        ArgumentMatchers.any(byte[].class),
                                        ArgumentMatchers.anyMap()))
                                        .thenReturn(result);

                        final MultipartFile file = Mockito.mock(MultipartFile.class);
                        Mockito.when(file.getBytes()).thenReturn(new byte[] { 1, 2 });

                        levelService.uploadThumbnail(sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId(),
                                        file);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals("abc123", sampleLevel.getThumbnailPublicId()),
                                        () -> Assertions.assertEquals("http://img.com/x.jpg",
                                                        sampleLevel.getThumbnailUrl()));
                }

                @Test
                @DisplayName("should delete old thumbnail when uploading new one")
                void uploadThumbnailDeletesOldOne() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setThumbnailPublicId("old");
                        sampleLevel.setThumbnailUrl("oldurl");

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        final Map<String, Object> result = new ConcurrentHashMap<>();
                        result.put("public_id", "new");
                        result.put("secure_url", "newurl");

                        Mockito.when(uploader.upload(
                                        ArgumentMatchers.any(),
                                        ArgumentMatchers.anyMap()))
                                        .thenReturn(result);

                        final MultipartFile file = Mockito.mock(MultipartFile.class);
                        Mockito.when(file.getBytes()).thenReturn(new byte[] { 1 });

                        levelService.uploadThumbnail(sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId(),
                                        file);

                        Mockito.verify(uploader).destroy(
                                        Mockito.eq("old"),
                                        ArgumentMatchers.anyMap());
                }

                @Test
                @DisplayName("it should throw ServerErrorException when Cloudinary upload fails")
                void uploadThumbnailThrowsServerError() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        final MultipartFile file = Mockito.mock(MultipartFile.class);
                        Mockito.when(file.getBytes()).thenThrow(new RuntimeException());

                        Assertions.assertThrows(ServerErrorException.class, () -> levelService.uploadThumbnail(
                                        sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId(),
                                        file));
                }

                @Test
                @DisplayName("should delete thumbnail when unpublishing")
                void unpublishDeletesThumbnail() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setPublished(true);
                        sampleLevel.setThumbnailPublicId(ABC);
                        sampleLevel.setThumbnailUrl("url");

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        levelService.unpublishLevel(
                                        sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId());

                        Mockito.verify(uploader).destroy(
                                        Mockito.eq(ABC),
                                        ArgumentMatchers.anyMap());

                        Assertions.assertEquals("", sampleLevel.getThumbnailPublicId());
                }

                @Test
                @DisplayName("it should throw ServerErrorException when thumbnail deletion fails during unpublish")
                void unpublishThumbnailDeleteFails() throws Exception {
                        final Uploader uploader = Mockito.mock(Uploader.class);
                        Mockito.when(cloudinary.uploader()).thenReturn(uploader);

                        sampleLevel.setPublished(true);
                        sampleLevel.setThumbnailPublicId(ABC);

                        Mockito.when(levelRepository.findById(sampleLevel.getId()))
                                        .thenReturn(Optional.of(sampleLevel));

                        Mockito.doThrow(new RuntimeException())
                                        .when(uploader)
                                        .destroy(Mockito.eq(ABC), ArgumentMatchers.anyMap());

                        Assertions.assertThrows(ServerErrorException.class, () -> levelService.unpublishLevel(
                                        sampleLevel.getId(),
                                        sampleLevel.getCreatorSwitchId()));
                }
        }
}