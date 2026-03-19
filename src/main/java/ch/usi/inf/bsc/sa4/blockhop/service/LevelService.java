package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LevelService {

    private final LevelRepository levelRepository;
    private final AttemptRepository attemptRepository;

    @Autowired
    public LevelService(LevelRepository levelRepository,
                        AttemptRepository attemptRepository) {
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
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
    public Level createLevel(String title,
                             String creatorId,
                             String description,
                             WorldLayer worldLayer,
                             ObjectLayer objectLayer,
                             ClearCondition clearCondition) {
        Level level = new Level(title, creatorId, description, worldLayer, objectLayer, clearCondition);
        level.markAsEdited();
        return levelRepository.save(level);
    }

    /// Get all published levels sorted by number of attempts
    ///
    /// @return list of published levels, sorted by number of attempts
    public List<Level> getPublishedLevels() {
        List<Level> published = levelRepository.findAllByPublishedTrue();

        return published.stream().sorted(
                (l1, l2) -> {
                    int stats1 =(int) attemptRepository.countAttemptsByLevelInPeriod(l1.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
                    int stats2 =(int) attemptRepository.countAttemptsByLevelInPeriod(l2.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
                    return stats2 - stats1;
                }).toList();
    }

    /// Get all published levels sorted by number of completed attempts
    ///
    /// @return list of published levels, sorted by number of completed attempts
    public List<Level> getPublishedLevelsByCompletedAttempts() {
        List<Level> published = levelRepository.findAllByPublishedTrue();

        return published.stream().sorted(
                (l1, l2) -> {
                    int stats1 =(int) attemptRepository.countCompletedAttemptsByLevelInPeriod(l1.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
                    int stats2 =(int) attemptRepository.countCompletedAttemptsByLevelInPeriod(l2.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
                    return stats2 - stats1;
                }).toList();
    }

    /// Get the full details of a specific level by its ID.
    ///
    /// @param id the ID of the level
    /// @return a copy of the Level object with all details
    /// @throws IllegalArgumentException if id is not valid
    public Level getLevelById(String id) {
        Optional<Level> level = levelRepository.findById(id);
        return level.orElseThrow(() -> new IllegalArgumentException("Level not found"));
    }

    /// Update the editable properties of a level. Only updates if the level is
    /// unpublished and the user is the owner.
    ///
    /// @param id             the ID of the level to update
    /// @param userId         the ID of the user attempting the update
    /// @param newTitle       the new title for the level
    /// @param newDescription the new description for the level
    /// @return true if the update was successful, false if the level is published or
    ///         user is not the owner
    public boolean updateLevelProperties(String id, String userId, String newTitle, String newDescription, ClearCondition newCondition) {

        Level level = this.getLevelById(id);

        if (!level.getCreatorSwitchId().equals(userId) || level.isPublished()) {
            return false;
        }
            level.setTitle(newTitle);
            level.setDescription(newDescription);
            level.setClearCondition(newCondition);

        boolean marked = markLevelAsEditedAfterCompletion(id, userId);
        if (!marked) {
            return false;
        }

        levelRepository.save(level);
        return true;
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
    /// @throws IllegalArgumentException when the user is not the owner of the level
    public Level duplicateOwnLevel(Level originalLevel, String userId) {
        if (originalLevel.getCreatorSwitchId().equals(userId)) {
            return createLevel(originalLevel.getTitle() + " (Copy)", userId, originalLevel.getDescription(),
                    originalLevel.getWorldLayer(), originalLevel.getObjectLayer(), originalLevel.getClearCondition());
        }

        throw new IllegalArgumentException("User is not the owner");
    }

    /// Get amount of players that played the level, that completed the level, and ratio of people finishing the level
    ///
    /// @param level the level for which you want to get the statistics
    /// @return an object that has these 3 statistics
    public LevelStats getLevelStats(Level level) {
        int players = (int) attemptRepository.countAttemptsByLevelInPeriod(level.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
        int playersThatCompleted = (int) attemptRepository.countCompletedAttemptsByLevelInPeriod(level.getId(), LocalDateTime.MIN, LocalDateTime.MAX);
        if (players == 0) {
            return new LevelStats(0, 0, 0);
        }
        double ratio = (double) playersThatCompleted / players;
        return new LevelStats(players, playersThatCompleted, ratio);
    }

    public record LevelStats(int players, int playersThatCompleted, double ratio) {
    }

    /// Publishes a level if all publishability conditions are satisfied.
    ///
    /// @param levelId the ID of the level to publish
    /// @param userId  the ID of the user attempting to publish
    /// @return true if the level was published, false otherwise
    /// @throws IllegalArgumentException if the level does not exist
    public boolean publishLevel(String levelId, String userId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            return false;
        }
        if (!level.isPublishable()) {
            return false;
        }

        level.setPublished(true);
        levelRepository.save(level);
        return true;
    }

    /// Unpublishes a previously published level.
    ///Only the creator can unpublish the level.
    ///
    /// @param levelId the ID of the level to unpublish
    /// @param userId  the ID of the user attempting to unpublish
    /// @return true if the level was unpublished, false otherwise
    /// @throws IllegalArgumentException if the level does not exist
    public boolean unpublishLevel(String levelId, String userId) {
        Level level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            return false;
        }
        if (!level.isPublished()) {
            return false;
        }

        level.setPublished(false);
        levelRepository.save(level);
        return true;
    }

    /// Verifies whether a level satisfies the conditions required for publication.
    ///
    /// @param levelId the ID of the level
    /// @return true if the level meets all conditions to be published, false otherwise
    public boolean isLevelPublishable(String levelId) {

        return getLevelById(levelId).isPublishable();
    }

    /// Marks a level as edited, invalidating previous creator completions.
    ///
    /// Only the level creator can perform this action.
    ///
    /// @param levelId the ID of the level
    /// @param userId  the ID of the user performing the edit
    /// @return true if the level was marked as edited, false if the user is not the creator
    /// @throws IllegalArgumentException if the level does not exist
    public boolean markLevelAsEditedAfterCompletion(String levelId, String userId) {
        Level level = levelRepository.findById(levelId).orElseThrow(() -> new IllegalArgumentException("Level with ID " + levelId + " does not exist"));

        if (!level.getCreatorSwitchId().equals(userId)) {
            return false;
        }

        level.markAsEdited();
        levelRepository.save(level);
        return true;
    }

    /// Retrieves the full playable version of a level.
    ///
    /// Only published levels are accessible to all users. Unpublished levels
    /// can only be accessed by their creator. If the level does not exist or
    /// the user is not authorized to access it, the result will be empty.
    ///
    /// @param levelId the unique identifier of the level to retrieve
    /// @param userId  the unique identifier of the user requesting access
    /// @return an Optional containing the Level if it exists and is accessible;
    ///         otherwise, an empty Optional
    public Optional<Level> getLevelForPlay(String levelId, String userId) {
        Optional<Level> levelOpt = levelRepository.findById(levelId);

        return levelOpt.filter(level ->
                level.isPublished() || level.getCreatorSwitchId().equals(userId)
        );
    }
}