package ch.usi.inf.bsc.sa4.blockhop.service;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UpdateLevelPropertiesDto;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelSortType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelTheme;
import ch.usi.inf.bsc.sa4.blockhop.model.MapDimensions;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelOrderType;
import ch.usi.inf.bsc.sa4.blockhop.model.Attempt;

import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.utils.LevelValidator;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

/// Service for managing and manipulating levels
/// provides functionalities to add, retrieve, delete and update levels
/// @author Shasvitha
///
@Service
public class LevelService {

    /* default */
    /// logger
    Logger log = Logger.getLogger(LevelService.class.getName());
    /// constant for message when user is not owner
    public static final String USER_NOT_OWNER_MESSAGE = "user is not the owner";
    /// constant for message when level is already published
    public static final String LEVEL_PUBLISHED_MESSAGE = "level is already published";
    /// constant for first part of message when level id not found
    public static final String LEVEL_WITH_ID = "Level with ID ";
    /// constant for second part of message when level id not found
    public static final String DOES_NOT_EXIST = " does not exist";


    /// repository for operations on level
    private final LevelRepository levelRepository;
    /// repository for operations on attempt
    private final AttemptRepository attemptRepository;
    /// cloudinary object for media
    private final Cloudinary cloudinary;

    /// validator for level
    @Autowired
    private LevelValidator levelValidator;

    /// Constructs an LevelService with the required dependencies.
    ///
    /// @param cloudinary object to manage media
    /// @param levelRepository the repository for level data
    /// @param attemptRepository the repository for attempt data
    @Autowired
    public LevelService(final Cloudinary cloudinary, final LevelRepository levelRepository, final AttemptRepository attemptRepository) {
        this.cloudinary = cloudinary;
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
    }

    /// Create a clearCondition from type and value
    ///
    /// @param type  the type of the clearCondition
    /// @param value the value of the clearCondition
    /// @return the corresponding ClearCondition object
    /// @throws IllegalArgumentException when type is not valid clearConditionType
    private ClearCondition clearConditionFromParams(final String type,final int value) {
        if (type == null) {
            throw new IllegalArgumentException("Clear condition type cannot be null");
        }
        try {
            final ClearConditionType clearConditionType = ClearConditionType.valueOf(type.toUpperCase(Locale.ENGLISH));
            return new ClearCondition(clearConditionType, value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid clear condition type: " + type, e);
        }
    }

    /// Validates that the given theme string matches a known LevelTheme value.
    ///
    /// @param theme the theme string to validate
    /// @throws IllegalArgumentException if the theme is not valid
    private void validateTheme(final String theme) {
        try {
            LevelTheme.valueOf(theme);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid theme: " + theme, e);
        }
    }

    /// Create a new level.
    ///
    /// @param title          the level title
    /// @param creatorId      the id of the creator
    /// @param description    the level description
    /// @param worldLayer     the world layer
    /// @param objectLayer    the object layer
    /// @param clearCondition the clear condition
    /// @return the newly created Level
    /// 
    public Level createLevel(final String title, final String creatorId, final String description, final WorldLayer worldLayer, final ObjectLayer objectLayer, final ClearCondition clearCondition, final List<CheckpointPosition> checkpoints) {
        levelValidator.checkpointsAreValid(checkpoints, clearCondition, new MapDimensions(worldLayer.getWidth(), worldLayer.getHeight()));
        final Level level = new Level(title, creatorId, description, worldLayer, objectLayer, clearCondition, checkpoints);
        return levelRepository.save(level);
    }

    /// Create a new level.
    ///
    /// @param creatorId                 the id of the creator
    /// @param worldLayer                the world layer
    /// @param objectLayer               the object layer
    /// @param levelDto                  the dto containing
    ///                                  - id
    ///                                  - title
    ///                                  - description
    ///                                  - clearConditionDTO
    /// @return the newly created Level
    /// @throws IllegalArgumentException when clearConditionType is not valid
    public Level createLevel(final String creatorId, final WorldLayer worldLayer, final ObjectLayer objectLayer, final CreateLevelDto levelDto, final List<CheckpointPosition> checkpoints) {
        final ClearCondition clearCondition = clearConditionFromParams(levelDto.clearCondition().type(), levelDto.clearCondition().targetValue());
        levelValidator.checkpointsAreValid(checkpoints, clearCondition, new MapDimensions(worldLayer.getWidth(), worldLayer.getHeight()));
        final Level level = new Level(levelDto.title(), creatorId, levelDto.description(), worldLayer, objectLayer, clearCondition, checkpoints);
        if (levelDto.theme() != null) {
            validateTheme(levelDto.theme());
            level.setTheme(levelDto.theme());
        }
        return levelRepository.save(level);
    }

    /// Create a new level (used from LevelController)
    ///
    /// @param creatorId                 the id of the creator
    /// @param levelDto                  the dto containing
    ///                                  - id
    ///                                  - title
    ///                                  - description
    ///                                  - clearConditionDTO
    /// @return the newly created Level
    /// @throws IllegalArgumentException when clearConditionType is not valid
    public Level createLevel(final String creatorId, final CreateLevelDto levelDto) {
        final List<CheckpointPosition> checkpoints = levelDto.checkpoints() != null ? levelDto.checkpoints() : new ArrayList<>();
        final ClearCondition clearCondition = clearConditionFromParams(levelDto.clearCondition().type(), levelDto.clearCondition().targetValue());
        levelValidator.checkpointsAreValid(checkpoints, clearCondition, new MapDimensions(WorldLayer.WIDTH, WorldLayer.HEIGHT));
        final Level level = new Level(
                levelDto.title(),
                creatorId,
                levelDto.description(),
                new WorldLayer(),
                new ObjectLayer(),
                clearCondition,
                checkpoints
        );
        if (levelDto.theme() != null) {
            validateTheme(levelDto.theme());
            level.setTheme(levelDto.theme());
        }
        return levelRepository.save(level);
    }

    /// Get all published levels sorted by number of attempts
    ///
    /// @param sortBy get levels sorted by a criteria
    /// @param order  sort order (asc or desc)
    ///
    /// @return list of published levels, sorted by number of attempts
    public List<Level> getPublishedLevels(final LevelSortType sortBy, final LevelOrderType order) {
        final List<Level> levels;

        if(sortBy == LevelSortType.RATIO){
            levels = levelRepository.getLevelsSortedByRatio();
        }else{
            levels = levelRepository.getLevelsSortedByAttempts();
        }


        final List<Level> mutableLevels = new ArrayList<>(levels);

        if (order == LevelOrderType.ASC) {
            Collections.reverse(mutableLevels);
        }

        return mutableLevels;
    }

    /// Get the full details of a specific level by its ID.
    ///
    /// @param id the ID of the level
    /// @return a copy of the Level object with all details
    /// @throws NoSuchElementException if id is not valid
    public Level getLevelById(final String id) {
        final Optional<Level> level = levelRepository.findById(id);
        return level.orElseThrow(() -> new NoSuchElementException("Level not found"));
    }

    /// Update the editable properties of a level. Only updates if the level is
    /// unpublished and the user is the owner.
    ///
    /// @param id                   the ID of the level to update
    /// @param userId               the ID of the user attempting the update
    /// @param levelPropertiesDto   the dto for title and description
    /// @param newCondition         the new clear condition for the level
    /// @return the updated level if successful
    /// @throws IllegalStateException  if level is published
    /// @throws SecurityException      if user is not the owner
    /// @throws NoSuchElementException if level is not found
    public Level updateLevelProperties(final String id, final String userId, final UpdateLevelPropertiesDto levelPropertiesDto, final ClearCondition newCondition) {

        final Level level = this.getLevelById(id);

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }
        if (level.isPublished()) {
            throw new IllegalStateException(LEVEL_PUBLISHED_MESSAGE);
        }

        level.setTitle(levelPropertiesDto.newTitle());
        level.setDescription(levelPropertiesDto.newDescription());
        if (levelPropertiesDto.checkpoints() != null) {
            levelValidator.checkpointsAreValid(levelPropertiesDto.checkpoints(), newCondition,
                    new MapDimensions(level.getWorldLayer().getWidth(), level.getWorldLayer().getHeight()));
        }
        if (!newCondition.equals(level.getClearCondition())) {
            level.setClearCondition(newCondition);
        }
        if (levelPropertiesDto.checkpoints() != null) {
            level.setCheckpoints(levelPropertiesDto.checkpoints());
        }
        if (levelPropertiesDto.theme() != null) {
            validateTheme(levelPropertiesDto.theme());
            level.setTheme(levelPropertiesDto.theme());
        }
        levelRepository.save(level);
        return level;
    }

    /// Update the editable properties of a level. Only updates if the level is
    /// unpublished and the user is the owner.
    ///
    /// @param id                   the ID of the level to update
    /// @param userId               the ID of the user attempting the update
    /// @param levelPropertiesDto   the dto containing information about new level
    /// @return the updated level if successful
    /// @throws IllegalStateException  if level is published
    /// @throws SecurityException      if user is not the owner
    /// @throws NoSuchElementException if level is not found
    /// @throws IllegalArgumentException when clearConditionType is not valid
    public Level updateLevelProperties(final String id, final String userId, final UpdateLevelPropertiesDto levelPropertiesDto) {

        final Level level = this.getLevelById(id);

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }
        if (level.isPublished()) {
            throw new IllegalStateException(LEVEL_PUBLISHED_MESSAGE);
        }

        level.setTitle(levelPropertiesDto.newTitle());
        level.setDescription(levelPropertiesDto.newDescription());
        final ClearCondition newCondition = clearConditionFromParams(levelPropertiesDto.newCondition().type(), levelPropertiesDto.newCondition().targetValue());
        if (levelPropertiesDto.checkpoints() != null) {
            levelValidator.checkpointsAreValid(levelPropertiesDto.checkpoints(), newCondition,
                    new MapDimensions(level.getWorldLayer().getWidth(), level.getWorldLayer().getHeight()));
        }
        if (!newCondition.equals(level.getClearCondition())) {
            level.setClearCondition(newCondition);
        }
        if (levelPropertiesDto.checkpoints() != null) {
            level.setCheckpoints(levelPropertiesDto.checkpoints());
        }
        if (levelPropertiesDto.theme() != null) {
            validateTheme(levelPropertiesDto.theme());
            level.setTheme(levelPropertiesDto.theme());
        }
        levelRepository.save(level);
        return level;
    }

    /// Get all levels created by a specific user.
    ///
    /// @param userId the creator id
    /// @return a list of levels created by the user
    public List<Level> getLevelsCreatedByUser(final String userId) {
        return levelRepository.findAllByCreatorSwitchId(userId);
    }

    /// Duplicate a level owned by the user.
    ///
    /// @param originalLevel the level to duplicate
    /// @param userId        the id of the user duplicating
    /// @return the duplicated level
    /// @throws SecurityException when the user is not the owner of an unpublished level 
    /// @throws NoSuchElementException if level is not found
    public Level duplicateOwnLevel(final Level originalLevel, final String userId) {
        if (originalLevel.getCreatorSwitchId().equals(userId) || originalLevel.isPublished()) {
            return createLevel(
                    originalLevel.getTitle() + " (Copy)",
                    userId,
                    originalLevel.getDescription(),
                    originalLevel.getWorldLayer(),
                    originalLevel.getObjectLayer(),
                    originalLevel.getClearCondition(),
                    originalLevel.getCheckpoints()
            );
        }
 
        throw new SecurityException(USER_NOT_OWNER_MESSAGE);
    }

    /// Delete a level owned by the user.
    ///
    /// @param levelId       the ID of the level to update
    /// @param userId        the id of the user duplicating
    /// @throws SecurityException when the user is not the owner of an unpublished level
    /// @throws NoSuchElementException when the level does not exist
    public void deleteOwnLevel(final String levelId, final String userId) {
        final Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException(LEVEL_WITH_ID + levelId + DOES_NOT_EXIST));

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }

        if (!level.getThumbnailPublicId().isEmpty()) {
            try {
                cloudinary.uploader().destroy(level.getThumbnailPublicId(), ObjectUtils.emptyMap());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            } catch (IOException e) {
                throw new ServerErrorException("Failed to delete thumbnail.", e);
            }
        }

        levelRepository.delete(level);
    }

    /// Get:
    /// - amount of players that played the level;
    /// - that completed the level;
    /// - and ratio of people finishing the level.
    ///
    /// @param level the level for which you want to get the statistics
    /// @return an object that has these 3 statistics
    public LevelStats getLevelStats(final Level level) {
        final LocalDateTime startOfTime = level.getLastPublishedAt() != null
                ? level.getLastPublishedAt()
                : LocalDateTime.of(2000, 1, 1, 0, 0);
        final LocalDateTime endOfTime = LocalDateTime.now(java.time.ZoneOffset.UTC);

        final Integer players = attemptRepository.countDistinctPlayersByLevelInPeriod(level.getId(), startOfTime, endOfTime);
        final Integer playersThatCompleted = attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(level.getId(), startOfTime, endOfTime);
        final int playersCount = players != null ? players : 0;
        final int completedCount = playersThatCompleted != null ? playersThatCompleted : 0;

        return playersCount == 0 ? new LevelStats(0, 0, 0) : new LevelStats(playersCount, completedCount, (double) completedCount / playersCount);
    }

    public record LevelStats(int players, int playersThatCompleted, double ratio) {
    }

    /// Publishes a level if all publishability conditions are satisfied.
    ///
    /// @param levelId the ID of the level to publish
    /// @param userId  the ID of the user attempting to publish
    /// @return the level that was published
    /// @throws NoSuchElementException if the level does not exist
    /// @throws SecurityException      if the user is not the owner of the level
    /// @throws IllegalStateException  if level is not publishable
    ///                                or if it is already published
    ///                                or if it has no thumbnail
    ///                                or if the level has been completed
    ///                                without passing through all checkpoints.
    /// 
    public Level publishLevel(final String levelId, final String userId) {
        final Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException(LEVEL_WITH_ID + levelId + DOES_NOT_EXIST));

        levelValidator.validateOwnership(level, userId);
        levelValidator.validatePublishable(level);
        levelValidator.validateNotPublished(level);
        levelValidator.validateHasThumbnail(level);

        if (!isLevelPublishable(levelId)) {
            throw new IllegalStateException("Level is not publishable.");
        }

        level.setPublished(true);
        level.setLastPublishedAt(LocalDateTime.now(java.time.ZoneOffset.UTC));

        levelRepository.save(level);
        return level;
    }

    /// Unpublishes a previously published level.
    /// Only the creator can unpublish the level.
    ///
    /// @param levelId the ID of the level to unpublish
    /// @param userId  the ID of the user attempting to unpublish
    /// @return the level that was unpublished
    /// @throws NoSuchElementException if the level does not exist
    /// @throws SecurityException      if the user is not the owner of the level
    /// @throws IllegalStateException  if the level is already not published
    public Level unpublishLevel(final String levelId, final String userId) {
        final Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException(LEVEL_WITH_ID + levelId + DOES_NOT_EXIST));

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }
        if (!level.isPublished()) {
            throw new IllegalStateException("Level is not published");
        }

        level.setPublished(false);
        if (!level.getThumbnailPublicId().isEmpty()) {
            try {
                cloudinary.uploader().destroy(level.getThumbnailPublicId(), ObjectUtils.emptyMap());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            } catch (Exception e) {
                throw new ServerErrorException("Failed to delete thumbnail.", e);
            }
        }

        levelRepository.save(level);
        return level;
    }

    /// Verifies whether a level satisfies the conditions required for publication.
    ///
    /// @param levelId the ID of the level
    /// @return true if the level meets all conditions to be published, false otherwise
    public boolean isLevelPublishable(final String levelId) {
        final Level level = getLevelById(levelId);

        final List<Attempt> attempts = attemptRepository.findAllByUserIdAndLevelId(level.getCreatorSwitchId(), levelId);

        return level.canPublish(attempts);
    }

    /// Uploads a thumbnail for a given level.
    ///
    /// @param levelId   the ID of the level
    /// @param userId    the ID of the user attempting to upload the thumbnail
    /// @param thumbnail the blob of the thumbnail
    /// @return the level for which the thumbnail was uploaded
    /// @throws NoSuchElementException if the level does not exist
    /// @throws SecurityException      if the user is not the owner of the level
    /// @throws IllegalStateException  if the level is already published
    public Level uploadThumbnail(final String levelId, final String userId,final MultipartFile thumbnail) {
        final Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException(LEVEL_WITH_ID + levelId + DOES_NOT_EXIST));

        if (!level.getCreatorSwitchId().equals(userId)) {
            log.fine("10");
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }
        if (level.isPublished()) {
            log.fine("123");
            throw new IllegalStateException(LEVEL_PUBLISHED_MESSAGE);
        }

        try {

            if (!level.getThumbnailPublicId().isEmpty()) {
                cloudinary.uploader().destroy(level.getThumbnailPublicId(), ObjectUtils.emptyMap());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            }

            final Map<String, Object> uploadResult;
            uploadResult = cloudinary.uploader().upload(
                    thumbnail.getBytes(),
                    ObjectUtils.emptyMap()
            );

            final String thumbnailPublicId = Objects.requireNonNull(
                    uploadResult.get("public_id"),
                    "Missing public_id from Cloudinary"
            ).toString();

            final String thumbnailUrl = Objects.requireNonNull(
                    uploadResult.get("secure_url"),
                    "Missing secure_url from Cloudinary"
            ).toString();
            level.setThumbnailUrl(thumbnailUrl);
            level.setThumbnailPublicId(thumbnailPublicId);
            levelRepository.save(level);

        } catch (Exception e) {
            throw new ServerErrorException("Failed uploading the thumbnail.", e);
        }

        return level;
    }


    /// Marks a level as edited, invalidating previous creator completions.
    ///
    /// Only the level creator can perform this action.
    ///
    /// @param level  the Level object to mark as edited
    /// @param userId the ID of the user performing the edit
    /// @return the edited level
    /// @throws SecurityException if the user is not the owner of the level
    public Level markLevelAsEditedAfterCompletion(final Level level, final String userId) {
        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(USER_NOT_OWNER_MESSAGE);
        }
        level.setNeedsRecompletionBeforePublish(true);
        return levelRepository.save(level);
    }

    /// Retrieves the full playable version of a level.
    ///
    /// Only published levels are accessible to all users. Unpublished levels
    /// can only be accessed by their creator. If the level does not exist or
    /// the user is not authorized to access it, the result will be empty.
    ///
    /// @param levelId the unique identifier of the level to retrieve
    /// @param userId  the unique identifier of the user requesting access
    /// @return The level is published or the user trying to play it is the creator
    /// @throws NoSuchElementException if the level does not exist
    /// @throws SecurityException      if the user is not authorized to access the level
    public Level getLevelForPlay(final String levelId, final String userId) {
        final Level level = levelRepository.findById(levelId).orElseThrow(
                () -> new NoSuchElementException(LEVEL_WITH_ID + levelId + DOES_NOT_EXIST)
        );

        if (!level.isPublished() && !level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("You do not have permission to play this unpublished level");
        }

        return level;
    }

}