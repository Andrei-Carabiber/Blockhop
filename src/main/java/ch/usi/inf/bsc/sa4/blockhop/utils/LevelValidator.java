/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


package ch.usi.inf.bsc.sa4.blockhop.utils;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;
import ch.usi.inf.bsc.sa4.blockhop.model.MapDimensions;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import java.util.List;

import java.util.ArrayList;
import java.util.Collection;

/// Validator to check ownership and publishability of level, 
/// and whether it has been published already or has a thumbnail
@SuppressWarnings("PMD.AtLeastOneConstructor")
@Component
public final class LevelValidator {

    /// Maximum number of checkpoints.
    private static final int MAX_CHECKPOINTS = 3;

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

    /// Validates ownership and that the level is not published.
    /// The two checks always appear together when mutating an unpublished level.
    ///
    /// @param level  the level
    /// @param userId the user attempting the mutation
    /// @throws SecurityException     if the user is not the owner
    /// @throws IllegalStateException if the level is already published
    ///
    public void validateOwnershipAndNotPublished(final Level level, final String userId) {
        validateOwnership(level, userId);
        validateNotPublished(level);
    }

    /// Validates the given list of checkpoints.
    ///
    /// @param checkpoints    the list of checkpoints to validate
    /// @param clearCondition the clear condition of the level
    /// @param width          the map width
    /// @param height         the map height
    /// @throws IllegalArgumentException if the checkpoints are more than 3
    ///                                  or positions are out of bounds
    /// @throws IllegalStateException    if there is a ClearCondition
    ///                                  and checkpoints are not empty
    ///
    public void checkpointsAreValid(final Collection<CheckpointPosition> checkpoints, final ClearCondition clearCondition, final int width, final int height) {
        if (checkpoints.size() > MAX_CHECKPOINTS) {
            throw new IllegalArgumentException("Level must have at most 3 checkpoints.");
        }

        if (clearCondition.getType() != ClearConditionType.NONE && !checkpoints.isEmpty()) {
            throw new IllegalStateException("Level cannot have checkpoints if it has a ClearCondition.");
        }

        validateCheckpointsPosition(checkpoints, new MapDimensions(width, height));
    }

    /// Validates the given list of checkpoints
    /// by checking if they are within the bounds of the map.
    ///
    /// @param checkpoints   the list of checkpoints to validate
    /// @param mapDimensions the dimensions of the map
    /// @throws IllegalArgumentException if the checkpoints are out of bounds
    ///
    public void validateCheckpointsPosition(final Collection<CheckpointPosition> checkpoints, final MapDimensions mapDimensions) {
        for (final CheckpointPosition cp : checkpoints) {
            validateCheckpointPosition(cp, mapDimensions);
        }
    }

    /// Validates the given checkpoint position
    /// by checking if it is within the bounds of the map.
    ///
    /// @param cp            the checkpoint position to validate
    /// @param mapDimensions the dimensions of the map
    /// @throws IllegalArgumentException if the checkpoint position is out of bounds
    ///
    public void validateCheckpointPosition(final CheckpointPosition cp, final MapDimensions mapDimensions) {
        if (cp.x() < 0 || cp.x() >= mapDimensions.width() || cp.y() < 0 || cp.y() >= mapDimensions.height()) {
            throw new IllegalArgumentException("Checkpoint position out of bounds.");
        }
    }

    /// Creates a ClearCondition from a type string and value.
    /// Centralises parsing so callers don't need LevelValidationUtils directly.
    ///
    /// @param type  the clear condition type string
    /// @param value the target value
    /// @return the corresponding ClearCondition
    /// @throws IllegalArgumentException if the type is null or invalid
    ///
    public ClearCondition createClearCondition(final String type, final int value) {
        return LevelValidationUtils.createClearCondition(type, value);
    }

    /// Validates that the given theme string matches a known LevelTheme value.
    ///
    /// @param level the level
    /// @param theme the theme string to validate
    /// @throws IllegalArgumentException if the theme is invalid
    ///
    public void validateAndSetTheme(final Level level, @Nullable final String theme) {
        if (theme != null) {
            LevelValidationUtils.validateTheme(theme);
            level.setTheme(theme);
        }
    }


    /// Extracts and validates checkpoints from a CreateLevelDto.
    /// Returns the checkpoints list, defaulting to empty if null.
    ///
    /// @param levelDto the dto to extract checkpoints from
    /// @param width    the map width
    /// @param height   the map height
    /// @return the validated list of checkpoints
    /// @throws IllegalArgumentException if checkpoints are invalid
    /// @throws IllegalStateException    if checkpoints conflict with clear condition
    public List<CheckpointPosition> extractAndValidateCheckpoints(
            final CreateLevelDto levelDto,
            final int width,
            final int height) {
        final List<CheckpointPosition> checkpoints = levelDto.checkpoints() != null
                ? levelDto.checkpoints()
                : new ArrayList<>();
        final ClearCondition clearCondition = createClearCondition(
                levelDto.clearCondition().type(),
                levelDto.clearCondition().targetValue());
        checkpointsAreValid(checkpoints, clearCondition, width, height);
        return checkpoints;
    }
}