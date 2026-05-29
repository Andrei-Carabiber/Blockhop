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


package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.LevelMapper;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.CreateLevelDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelReactionDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/// Fetches all data and statistics from the database needed to build
/// Level DTOs, keeping the mapping logic clean and simple.
@Service
public class LevelMapperCoordinator {

    /// Provides level statistics and publishing checks.
    private final LevelService levelService;

    /// Provides reaction counts and per-user reaction lookups.
    private final LevelReactionService levelReactionService;

    /// Used to look up users by ID.
    private final UserRepository userRepository;

    /// Converts Level entities into DTOs.
    private final LevelMapper levelMapper;

    /// Creates a new instance by injecting all required services.
    @Autowired
    public LevelMapperCoordinator(
            final LevelService levelService,
            final LevelReactionService levelReactionService,
            final UserRepository userRepository,
            final LevelMapper levelMapper) {
        this.levelService = levelService;
        this.levelReactionService = levelReactionService;
        this.userRepository = userRepository;
        this.levelMapper = levelMapper;
    }

    /// Builds the full details DTO for a level, including stats and
    /// user-specific info such as favorite status and reaction.
    ///
    /// @param level        the level to convert
    /// @param viewerUserId the ID of the user viewing the level,
    ///                     or empty if the user is not logged in
    /// @return the DTO with all level details
    public LevelDetailsDto buildDetails(final Level level, final Optional<String> viewerUserId) {
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        final String levelId = level.getId();

        final boolean isFav = viewerUserId.map(userId -> checkFavoriteStatus(levelId, userId)).orElse(Boolean.FALSE);
        final ReactionType userReactionType = viewerUserId.map(userId -> getViewerReaction(userId, levelId)).orElse(ReactionType.NONE);

        final LevelReactionDto reactionDto = new LevelReactionDto(
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE),
                userReactionType
        );

        return levelMapper.toDetails(level, stats, isFav, reactionDto);
    }

    /// Builds the summary DTO for a level, including the creator's display
    /// name and whether the level is ready to be published.
    ///
    /// @param level        the level to convert
    /// @param viewerUserId the ID of the user viewing the level,
    ///                     or empty if the user is not logged in
    /// @return the DTO with the level summary
    public LevelSummaryDto buildSummary(final Level level, final Optional<String> viewerUserId) {
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        final String levelId = level.getId();

        final Optional<User> creatorOpt = userRepository.findById(level.getCreatorSwitchId());
        final String displayName = creatorOpt.map(User::getDisplayName).orElseGet(level::getCreatorSwitchId);
        final boolean isReady = levelService.isCreatorReadyToPublish(level);

        final boolean isFav = viewerUserId.map(userId -> checkFavoriteStatus(levelId, userId)).orElse(Boolean.FALSE);
        final ReactionType userReactionType = viewerUserId.map(userId -> getViewerReaction(userId, levelId)).orElse(ReactionType.NONE);

        final LevelReactionDto reactionDto = new LevelReactionDto(
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE),
                 levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE),
                 levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE),
                userReactionType
        );

        return levelMapper.toSummary(level, stats, displayName, isReady, isFav, reactionDto);
    }

    /// Checks whether a given level is in the user's favorites list.
    /// Returns false if the user does not exist.
    ///
    /// @param levelId the ID of the level to check
    /// @param userId  the ID of the user
    /// @return true if the level is in the user's favorites, false otherwise
    private boolean checkFavoriteStatus(final String levelId, final String userId) {
        return userRepository.findById(userId)
                .map(user -> user.getFavorites().contains(levelId))
                .orElse(Boolean.FALSE);
    }

    /// Returns the reaction (like or dislike) that a user left on a level.
    /// Returns NONE if the user has not reacted.
    ///
    /// @param userId  the ID of the user
    /// @param levelId the ID of the level
    /// @return the user's reaction type, or NONE if there is no reaction
    private ReactionType getViewerReaction(final String userId, final String levelId) {
        return levelReactionService.getLikeOrDislikeByUserForLevel(userId, levelId)
                .map(LevelReaction::getType)
                .orElse(ReactionType.NONE);
    }

    /// Builds the creation response DTO for a newly saved level.
    ///
    /// @param level the level entity that was just created
    /// @return the prepared CreateLevelDto
    public CreateLevelDto buildCreateResponse(final Level level) {
        return new CreateLevelDto(
                level.getId(),
                level.getTitle(),
                level.getDescription(),
                levelMapper.toClearConditionDto(level.getClearCondition()),
                level.getTheme(),
                level.getCheckpoints());
    }

    /// Generates payload data to load and execute a level in the client.
    ///
    /// @param level the level entity containing the map data
    /// @return the LevelPlayDto with layers and clear conditions
    public LevelPlayDto buildPlayData(final Level level) {
        return levelMapper.toPlay(level);
    }
}