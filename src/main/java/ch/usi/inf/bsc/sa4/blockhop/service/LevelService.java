package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.*;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ServerErrorException;

import java.time.LocalDateTime;
import java.util.*;

/// troubleshooting
@Service
public class LevelService {

    private final LevelRepository levelRepository;
    private final AttemptRepository attemptRepository;
    private final Cloudinary cloudinary;

    @Autowired
    public LevelService(Cloudinary cloudinary, LevelRepository levelRepository, AttemptRepository attemptRepository) {
        this.cloudinary = cloudinary;
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
    }

    /// Create a clearCondition from type and value
    ///
    /// @param type  the type of the clearCondition
    /// @param value the value of the clearCondition
    /// @return the corresponding ClearCondition object
    /// @throws IllegalArgumentException when the type is not a valid clearConditionType or null
    private ClearCondition clearConditionFromParams(String type, int value) {
        if (type == null) {
            throw new IllegalArgumentException("Clear condition type cannot be null");
        }
        try {
            ClearConditionType clearConditionType = ClearConditionType.valueOf(type.toUpperCase());
            return new ClearCondition(clearConditionType, value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid clear condition type: " + type, e);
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
    public Level createLevel(String title, String creatorId, String description, WorldLayer worldLayer, ObjectLayer objectLayer, ClearCondition clearCondition) {
        Level level = new Level(title, creatorId, description, worldLayer, objectLayer, clearCondition);
        return levelRepository.save(level);
    }

    /// Create a new level.
    ///
    /// @param title                     the level title
    /// @param creatorId                 the id of the creator
    /// @param description               the level description
    /// @param worldLayer                the world layer
    /// @param objectLayer               the object layer
    /// @param clearConditionType        the type of the clear condition
    /// @param clearConditionTargetValue the target value of the clear condition
    /// @return the newly created Level
    /// @throws IllegalArgumentException when the clearConditionType is not a valid ClearConditionType
    public Level createLevel(String title, String creatorId, String description, WorldLayer worldLayer, ObjectLayer objectLayer, String clearConditionType, int clearConditionTargetValue) {
        ClearCondition clearCondition = clearConditionFromParams(clearConditionType, clearConditionTargetValue);
        Level level = new Level(title, creatorId, description, worldLayer, objectLayer, clearCondition);
        return levelRepository.save(level);
    }

    /// Create a new level (used from LevelController)
    ///
    /// @param title                     the level title
    /// @param creatorId                 the id of the creator
    /// @param description               the level description
    /// @param clearConditionType        the type of the clear condition
    /// @param clearConditionTargetValue the target value of the clear condition
    /// @return the newly created Level
    /// @throws IllegalArgumentException when the clearConditionType is not a valid ClearConditionType
    public Level createLevel(String title, String creatorId, String description, String clearConditionType, int clearConditionTargetValue) {
        ClearCondition clearCondition = clearConditionFromParams(clearConditionType, clearConditionTargetValue);
        Level level = new Level(title, creatorId, description, new WorldLayer(), new ObjectLayer(), clearCondition);
        return levelRepository.save(level);
    }

    /// Get all published levels sorted by number of attempts
    ///
    /// @param sortBy get levels sorted by a criteria
    /// @param order  sort order (asc or desc)
    ///
    /// @return list of published levels, sorted by number of attempts
    public List<Level> getPublishedLevels(LevelSortType sortBy, LevelOrderType order) {
        List<Level> levels;

        levels = switch (sortBy) {
            case RATIO -> levelRepository.getLevelsSortedByRatio();
            default -> levelRepository.getLevelsSortedByAttempts();
        };

        List<Level> mutableLevels = new ArrayList<>(levels);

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
    public Level getLevelById(String id) {
        Optional<Level> level = levelRepository.findById(id);
        return level.orElseThrow(() -> new NoSuchElementException("Level not found"));
    }

    /// Update the editable properties of a level. Only updates if the level is
    /// unpublished and the user is the owner.
    ///
    /// @param id             the ID of the level to update
    /// @param userId         the ID of the user attempting the update
    /// @param newTitle       the new title for the level
    /// @param newDescription the new description for the level
    /// @param newCondition   the new clear condition for the level
    /// @return the updated level if successful
    /// @throws IllegalStateException  if level is published
    /// @throws SecurityException      if user is not the owner
    /// @throws NoSuchElementException if level is not found
    public Level updateLevelProperties(String id, String userId, String newTitle, String newDescription, ClearCondition newCondition) {

        Level level = this.getLevelById(id);

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("User is not the owner");
        }
        if (level.isPublished()) {
            throw new IllegalStateException("Level is already published");
        }

        level.setTitle(newTitle);
        level.setDescription(newDescription);
        if (!newCondition.equals(level.getClearCondition())) {
            level.setClearCondition(newCondition);
        }
        levelRepository.save(level);
        return level;
    }

    /// Update the editable properties of a level. Only updates if the level is
    /// unpublished and the user is the owner.
    ///
    /// @param id             the ID of the level to update
    /// @param userId         the ID of the user attempting the update
    /// @param newTitle       the new title for the level
    /// @param newDescription the new description for the level
    /// @param clearConditionType the type of the clearCondition
    /// @param clearConditionValue the value of the clearCondition
    /// @return the updated level if successful
    /// @throws IllegalStateException  if level is published
    /// @throws SecurityException      if user is not the owner
    /// @throws NoSuchElementException if level is not found
    /// @throws IllegalArgumentException when the clearConditionType is not a valid ClearConditionType
    public Level updateLevelProperties(String id, String userId, String newTitle, String newDescription, String clearConditionType, int clearConditionValue) {

        Level level = this.getLevelById(id);

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("User is not the owner");
        }
        if (level.isPublished()) {
            throw new IllegalStateException("Level is already published");
        }

        level.setTitle(newTitle);
        level.setDescription(newDescription);
        ClearCondition newCondition = clearConditionFromParams(clearConditionType, clearConditionValue);
        if (!newCondition.equals(level.getClearCondition())) {
            level.setClearCondition(newCondition);
        }
        levelRepository.save(level);
        return level;
    }

    /// Get all levels created by a specific user.
    ///
    /// @param userId the creator id
    /// @return a list of levels created by the user
    public List<Level> getLevelsCreatedByUser(String userId) {
        return levelRepository.findAllByCreatorSwitchId(userId);
    }

    /// Duplicate a level owned by the user.
    ///
    /// @param originalLevel the level to duplicate
    /// @param userId        the id of the user duplicating
    /// @return the duplicated level
    /// @throws SecurityException when the user is not the owner of the level
    public Level duplicateOwnLevel(Level originalLevel, String userId) {
        if (originalLevel.getCreatorSwitchId().equals(userId)) {
            return createLevel(originalLevel.getTitle() + " (Copy)", userId, originalLevel.getDescription(), originalLevel.getWorldLayer(), originalLevel.getObjectLayer(), originalLevel.getClearCondition());
        }

        throw new SecurityException("User is not the owner");
    }

    /// Get amount of players that played the level, that completed the level, and ratio of people finishing the level
    ///
    /// @param level the level for which you want to get the statistics
    /// @return an object that has these 3 statistics
    public LevelStats getLevelStats(Level level) {
        LocalDateTime startOfTime = level.getLastPublishedAt() != null
                ? level.getLastPublishedAt()
                : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime endOfTime = LocalDateTime.now(java.time.ZoneOffset.UTC);

        Integer players = attemptRepository.countDistinctPlayersByLevelInPeriod(level.getId(), startOfTime, endOfTime);
        Integer playersThatCompleted = attemptRepository.countDistinctPlayersCompletedByLevelInPeriod(level.getId(), startOfTime, endOfTime);
        int playersCount = players != null ? players : 0;
        int completedCount = playersThatCompleted != null ? playersThatCompleted : 0;
        if (playersCount == 0) {
            return new LevelStats(0, 0, 0);
        }
        double ratio = (double) completedCount / playersCount;
        return new LevelStats(playersCount, completedCount, ratio);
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
    /// @throws IllegalStateException  if the level is not publishable or if it is already published or if it has no thumbnail
    public Level publishLevel(String levelId, String userId) {
        Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("User is not the owner");
        }
        if (!level.isPublishable()) {
            throw new IllegalStateException("Level is not publishable");
        }
        if (level.isPublished()) {
            throw new IllegalStateException("Level is already published");
        }
        if (level.getThumbnailUrl().isEmpty() || level.getThumbnailPublicId().isEmpty()) {
            throw new IllegalStateException("Level has no thumbnail.");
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
    public Level unpublishLevel(String levelId, String userId) {
        Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("User is not the owner");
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
    public boolean isLevelPublishable(String levelId) {

        return getLevelById(levelId).isPublishable();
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
    public Level uploadThumbnail(String levelId, String userId, MultipartFile thumbnail) {
        Level level = levelRepository.findById(levelId).orElseThrow(() -> new NoSuchElementException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            System.out.println(10);
            throw new SecurityException("User is not the owner");
        }
        if (level.isPublished()) {
            System.out.println(123);
            throw new IllegalStateException("Level is already published");
        }

        try {

            if (!level.getThumbnailPublicId().isEmpty()) {
                cloudinary.uploader().destroy(level.getThumbnailPublicId(), ObjectUtils.emptyMap());
                level.setThumbnailPublicId("");
                level.setThumbnailUrl("");
            }

            Map uploadResult = cloudinary.uploader().upload(
                    thumbnail.getBytes(),
                    ObjectUtils.emptyMap()
            );

            String thumbnailPublicId = Objects.requireNonNull(
                    uploadResult.get("public_id"),
                    "Missing public_id from Cloudinary"
            ).toString();

            String thumbnailUrl = Objects.requireNonNull(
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
    public Level markLevelAsEditedAfterCompletion(Level level, String userId) {
        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("User is not the owner");
        }
        level.setNeedsRecompletionBeforePublish(true);
        levelRepository.save(level);
        return level;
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
    public Level getLevelForPlay(String levelId, String userId) {
        Level level = levelRepository.findById(levelId).orElseThrow(
                () -> new NoSuchElementException("Level with ID " + levelId + " does not exist")
        );

        if (!level.isPublished() && !level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException("You do not have permission to play this unpublished level");
        }

        return level;
    }
}