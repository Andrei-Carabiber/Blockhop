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

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelReactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/// Service for managing and manipulating level reactions. Provides
/// functionalities to add, remove, and retrieve reactions.
@Service
public class LevelReactionService {

    /// Constant for message when user is not owner and level is not published
    public static final String UNAUTHORIZED_MESSAGE = "user is not the owner and the level is not published";

    /// Repository for operations on level reactions.
    private final LevelReactionRepository levelReactionRepository;

    /// Service for managing level-related operations.
    private final LevelService levelService;

    /// Constructs a LevelReactionService with the required dependencies.
    ///
    /// @param levelReactionRepository the repository for level reaction data
    public LevelReactionService(final LevelReactionRepository levelReactionRepository,
            final LevelService levelService) {
        this.levelReactionRepository = levelReactionRepository;
        this.levelService = levelService;
    }

    /// Adds a LIKE or DISLIKE reaction for a user on a level. If the user already
    /// has a LIKE/DISLIKE reaction of that type on the level, we update it.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new reaction if one does not already
    ///               exist, otherwise updates it.
    /// @param userId  the id of the user reacting
    /// @param levelId the id of the level being reacted to
    /// @param type    the type of reaction
    /// @return the newly created reaction
    public LevelReaction addLikeDislikeReaction(final String userId, final String levelId, final ReactionType type) {

        final Optional<LevelReaction> currentLike = levelReactionRepository.findByUserIdAndLevelIdAndType(userId,
                levelId,
                ReactionType.LIKE);
        final Optional<LevelReaction> currentDislike = levelReactionRepository.findByUserIdAndLevelIdAndType(userId,
                levelId,
                ReactionType.DISLIKE);

        Optional<LevelReaction> currentReaction = Optional.empty();

        if (type == ReactionType.LIKE) {

            if (currentDislike.isPresent()) {
                levelReactionRepository.delete(currentDislike.get());
            }

            if (currentLike.isPresent()) {
                currentReaction = Optional.of(currentLike.get());
            }

        } else if (type == ReactionType.DISLIKE) {

            if (currentLike.isPresent()) {
                levelReactionRepository.delete(currentLike.get());
            }

            if (currentDislike.isPresent()) {
                currentReaction = Optional.of(currentDislike.get());
            }
        }

        final Optional<LevelReaction> newReaction = currentReaction.isEmpty()
                ? Optional.of(new LevelReaction(userId, levelId, type, LocalDateTime.now(ZoneOffset.UTC)))
                : Optional.empty();
        return currentReaction.isEmpty() ? levelReactionRepository.save(newReaction.get()) : currentReaction.get();
    }

    /// Adds a reaction of the given type for a user on a level. If the user already
    /// has a LIKE/DISLIKE reaction of that type on the level, we update it.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates and persists a new reaction if one does not already
    ///               exist, otherwise updates it.
    /// @param userId  the id of the user reacting
    /// @param levelId the id of the level being reacted to
    /// @param type    the type of reaction
    /// @return the newly created reaction, or the existing one if level already
    ///         favorited.
    /// @throws NoSuchElementException if level is not found
    /// @throws SecurityException      if user is not the owner and the level
    ///                                is unpublished
    public LevelReaction addReaction(final String userId, final String levelId, final ReactionType type) {

        final Level level = levelService.getLevelById(levelId);
        if (!level.getCreatorSwitchId().equals(userId) && !level.isPublished()) {
            throw new SecurityException(UNAUTHORIZED_MESSAGE);
        }

        final LevelReaction result;

        if (type == ReactionType.FAVORITE) {
            final LevelReaction newReaction = levelReactionRepository
                    .findByUserIdAndLevelIdAndType(userId, levelId, type)
                    .orElseGet(() -> new LevelReaction(userId, levelId, type, LocalDateTime.now(ZoneOffset.UTC)));

            result = levelReactionRepository.save(newReaction);
        } else {
            result = addLikeDislikeReaction(userId, levelId, type);
        }

        return result;
    }

    /// Removes a reaction of the given type for a user on a level. If no such
    /// reaction exists, does nothing.
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects deletes the reaction if it exists
    /// @param userId  the id of the user
    /// @param levelId the id of the level
    /// @param type    the type of reaction to remove
    /// @throws NoSuchElementException if level is not found
    /// @throws SecurityException      if user is not the owner and the level
    ///                                is unpublished
    public void removeReaction(final String userId, final String levelId, final ReactionType type) {
        final Level level = levelService.getLevelById(levelId);
        if (!level.getCreatorSwitchId().equals(userId) && !level.isPublished()) {
            throw new SecurityException(UNAUTHORIZED_MESSAGE);
        }

        levelReactionRepository.findByUserIdAndLevelIdAndType(userId, levelId, type)
                .ifPresent(levelReactionRepository::delete);
    }

    /// Retrieves all reactions of a specific type made by a specific user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns all reactions matching the given userId and type
    /// @param userId the id of the user
    /// @param type   the type of reaction
    /// @return a list of reactions by the user of the given type
    public List<LevelReaction> getReactionsByUserAndType(final String userId, final ReactionType type) {
        return levelReactionRepository.findAllByUserIdAndType(userId, type);
    }

    /// Retrieves the like/dislike reaction of a specific type made by a specific
    /// user.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the reaction matching the given userId and levelId
    /// @param userId  the id of the user
    /// @param levelId the type of the level
    /// @return the reaction of the user if present
    /// @throws NoSuchElementException if level is not found
    /// @throws SecurityException      if user is not the owner and the level
    ///                                is unpublished
    public Optional<LevelReaction> getLikeOrDislikeByUserForLevel(final String userId, final String levelId) {

        final Level level = levelService.getLevelById(levelId);
        if (!level.getCreatorSwitchId().equals(userId) && !level.isPublished()) {
            throw new SecurityException(UNAUTHORIZED_MESSAGE);
        }

        Optional<LevelReaction> reaction = levelReactionRepository.findByUserIdAndLevelIdAndType(userId, levelId,
                ReactionType.LIKE);
        if (reaction.isEmpty()) {
            reaction = levelReactionRepository.findByUserIdAndLevelIdAndType(userId, levelId, ReactionType.DISLIKE);
        }

        return reaction;
    }

    // has been favorited by user with userId and
    /// @param userId the id of the user
    /// @param levelId the type of the level
    /// @return whether the level has been favorited
    /// @throws NoSuchElementException if level is not found
    public boolean isLevelFavoritedByUser(final String userId, final String levelId) {

        final Optional<LevelReaction> reaction = levelReactionRepository.findByUserIdAndLevelIdAndType(userId, levelId,
                ReactionType.FAVORITE);
        final boolean isFavorited;
        isFavorited = reaction.isPresent();
        return isFavorited;
    }

    /// Counts the number of reactions of a specific type on a level.
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects counts all reactions of the given type for the given level
    /// @param levelId the id of the level
    /// @param type    the type of reaction
    /// @return the number of reactions of that type on the level
    /// @throws NoSuchElementException if level is not found
    public int countReactionsByLevelAndType(final String levelId, final ReactionType type) {
        return levelReactionRepository.countByLevelIdAndType(levelId, type);
    }
}