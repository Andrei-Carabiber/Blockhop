package ch.usi.inf.bsc.sa4.blockhop.utils;

import org.springframework.stereotype.Component;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;

/// Validator to check ownership and publishability of level, 
/// and whether it has been published already or has a thumbnail
@Component
public class LevelValidator {

    public LevelValidator() {
        // Empty constructor, required by SonarQube
    }

    /// Checks ownership of the level
    ///
    /// @param level  the level
    /// @param userId the userId
    /// @throws SecurityException if the user is not owner
    ///
    public void validateOwnership(final Level level, final String userId) {
        if (!level.getCreatorSwitchId().equals(userId)) {
            throw new SecurityException(LevelService.USER_NOT_OWNER_MESSAGE);
        }
    }

    /// Checks publishability of the level
    ///
    /// @param level the level
    /// @throws IllegalStateException if the level not publishable
    ///
    public void validatePublishable(final Level level) {
        if (!level.isPublishable()) {
            throw new IllegalStateException("Level is not publishable");
        }
    }

    /// Checks if level already published
    ///
    /// @param level the level
    /// @throws IllegalStateException if the level already published
    ///
    public void validateNotPublished(final Level level) {
        if (level.isPublished()) {
            throw new IllegalStateException(LevelService.LEVEL_PUBLISHED_MESSAGE);
        }
    }

    /// Checks if level has thumbnail
    ///
    /// @param level the level
    /// @throws IllegalStateException if level does not have thumbnail
    ///
    public void validateHasThumbnail(final Level level) {
        if (level.getThumbnailUrl().isEmpty() || level.getThumbnailPublicId().isEmpty()) {
            throw new IllegalStateException("Level has no thumbnail.");
        }
    }
}