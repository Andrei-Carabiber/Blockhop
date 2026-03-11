package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LevelService {

    private final Map<Long, Level> levels = new HashMap<>();
    private long nextId = 1;

    /**
     * Create a new level.
     *
     * @param title       the level title
     * @param creatorId   the id of the creator
     * @param description the level description
     * @param worldLayer  the world layer
     * @param objectLayer the object layer
     * @param clearCondition the clear condition
     * @return the newly created Level
     */
    public Level createLevel(String title, String creatorId, String description,        
                            WorldLayer worldLayer,
                            ObjectLayer objectLayer,
                            ClearCondition clearCondition) {
        Level level = new Level(nextId++, title, creatorId, description,
                worldLayer, objectLayer, clearCondition);
        levels.put(level.getId(), level);
        return level;
    }

   /**
     * Get all published levels sorted by stats (simple, easy to understand).
     *
     * @param attemptRepository repository to get level statistics
     * @return list of published levels, sorted by stats
     */
    public List<Level> getPublishedLevels(AttemptRepository attemptRepository) {
        List<Level> published = new ArrayList<>();
        for (Level level : levels.values()) {
            if (level.isPublished()) {
                published.add(level);
            }
        }
        for (int i = 0; i < published.size(); i++) {
            for (int j = 0; j < published.size() - 1; j++) {
                int stats1 = attemptRepository.getAttemptsForLevel(published.get(j));
                int stats2 = attemptRepository.getAttemptsForLevel(published.get(j + 1));
                if (stats1 < stats2) {
                    Level temp = published.get(j);
                    published.set(j, published.get(j + 1));
                    published.set(j + 1, temp);
                }
            }
        }

        return published;
    }

    /**
     * Get the full details of a specific level by its ID.
     *
     * @param id the ID of the level
     * @return a copy of the Level object with all details
     * @throws IllegalArgumentException if id is not valid
     */
    public Level getLevelById(Long id) {
        Level level = levels.get(id);
        if (level == null) {
            throw new IllegalArgumentException("Level not found");
        }
        return level;
    }

    /**
     * Update the editable properties of a level.
     * Only updates if the level is unpublished and the user is the owner.
     *
     * @param id          the ID of the level to update
     * @param userId      the ID of the user attempting the update
     * @param newTitle    the new title for the level
     * @param newDescription the new description for the level
     * @return true if the update was successful, false if the level is published or user is not the owner
     */
    public boolean updateLevelProperties(Long id, String userId, String newTitle, String newDescription) {
        Level level = levels.get(id);
        if (level == null) {
            throw new IllegalArgumentException("Level not found");
        }
        if (level.getCreatorSwitchId().equals(userId) && !level.isPublished()) {
            level.setTitle(newTitle);
            level.setDescription(newDescription);
            return true;
        }

        return false;
    }


    /**
     * Get all levels created by a specific user.
     *
     * @param userId the creator id
     * @return a list of levels created by the user
     */
    public List<Level> getLevelsCreatedByUser(String userId) {
    List<Level> result = new ArrayList<>();
    for (Level level : levels.values()) {
        if (level.getCreatorSwitchId().equals(userId)) {
            result.add(level);
        }
    }
    return result;
    }

    /**
     * Duplicate a level owned by the user.
     *
     * @param originalId the id of the original level
     * @param userId     the id of the user duplicating
     * @return the duplicated level
     */
    public Level duplicateOwnLevel(Level originalId, String userId) {
        return createLevel(
                originalId.getTitle() + " (Copy)",
                userId,
                originalId.getDescription(),
                originalId.getWorldLayer(),
                originalId.getObjectLayer(),
                originalId.getClearCondition()
        );
    }
}