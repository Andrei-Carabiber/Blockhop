package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/// Mapper responsible for converting Level entities and related models into
/// DTOs. Centralizes all transformation logic to reduce coupling
/// in LevelController.
@Component
public class LevelMapper {

    /// Service for retrieving level statistics.
    private final LevelService levelService;

    /// Service for retrieving level reactions statistics.
    private final LevelReactionService levelReactionService;

    /// Repository for resolving creator display names and favorites.
    private final UserRepository userRepository;

    /// Constructs a new LevelMapper with required dependencies.
    ///
    /// @param levelService    the service used for level statistics
    /// @param levelReactionService the service used for level statistics
    /// @param userRepository  the repository used for user lookups
    public LevelMapper(final LevelService levelService,  final LevelReactionService levelReactionService, final UserRepository userRepository) {
        this.levelService = levelService;
        this.levelReactionService = levelReactionService;
        this.userRepository = userRepository;
    }

    /// Converts a Level entity into a summary DTO for the given user.
    /// Convenience overload that wraps switchId in an Optional.
    ///
    /// @param level    the level entity to process
    /// @param switchId the SWITCH id of the user for whom isFavorited is computed
    /// @return a LevelSummaryDto with isFavorited reflecting the user's favorites
    public LevelSummaryDto toSummaryForUser(final Level level, final String switchId) {
        return toSummary(level, Optional.of(switchId));
    }


    /// Resolves a human-readable display name from a creator's switchId. Returns
    /// the portion of the username before '@' if it is an email address, otherwise
    /// returns the full username. Falls back to the raw switchId if not found.
    ///
    /// @param creatorSwitchId the OAuth subject ID of the creator
    /// @return a display-friendly name
    public String resolveCreatorName(final String creatorSwitchId) {
        return userRepository.findById(creatorSwitchId)
                .map(user -> {
                    final String username = user.getUsername();
                    if (username != null && username.contains("@")) {
                        return username.substring(0, username.indexOf('@'));
                    }
                    return username != null ? username : creatorSwitchId;
                })
                .orElse(creatorSwitchId);
    }

    /// Converts a ClearCondition model into its DTO representation.
    ///
    /// @param clearCondition the model to transform
    /// @return the resulting DTO
    /// @throws IllegalArgumentException if the clearCondition or its type is null
    public ClearConditionDto toClearConditionDto(final ClearCondition clearCondition) {
        return new ClearConditionDto(
                clearCondition.getType().toString(),
                clearCondition.getValue());
    }

    /// Computes whether the given level is among the favorites of the current user.
    /// Returns false if no current user is provided or if the user is not found.
    ///
    /// @param level         the level to check
    /// @param currentUserId the SWITCH id of the current user, if any
    /// @return true if the level is in the user's favorites, false otherwise
    private boolean isFavoritedBy(final Level level, final Optional<String> currentUserId) {
        return currentUserId
                .flatMap(userRepository::findById)
                .map(user -> user.getFavorites().contains(level.getId()))
                .orElse(Boolean.FALSE);
    }

    /// Converts a Level entity into a detailed DTO. No current user is associated,
    /// so isFavorited defaults to false.
    ///
    /// @param level the level entity to process
    /// @return a LevelDetailsDto containing all level data and statistics
    public LevelDetailsDto toDetails(final Level level) {
        return toDetails(level, Optional.empty());
    }

    /// Converts a Level entity into a detailed DTO including per-user fields.
    ///
    /// @param level         the level to process
    /// @param currentUserId the SWITCH id of the current user, if any
    /// @return a LevelDetailsDto with stats and per-user data
    public LevelDetailsDto toDetails(final Level level, final Optional<String> currentUserId) {
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        final ClearConditionDto clearConditionDto = toClearConditionDto(level.getClearCondition());
        final boolean isFavorited = isFavoritedBy(level, currentUserId);

        final String levelId = level.getId();
        final Optional<LevelReaction> levelReaction;
        if (currentUserId.isPresent()) {
            levelReaction = levelReactionService.getLikeOrDislikeByUserForLevel(currentUserId.get(), levelId);
        } else {
            levelReaction = Optional.empty();
        }

        return new LevelDetailsDto(
                level.getId(),
                level.getTitle(),
                level.getDescription(),
                level.getCreatorSwitchId(),
                level.getWorldLayer(),
                level.getObjectLayer(),
                stats.players(),
                stats.playersThatCompleted(),
                stats.ratio(),
                clearConditionDto,
                level.getThumbnailUrl(),
                level.getTheme(),
                level.getCheckpoints(),
                isFavorited,
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE),
                levelReaction.isPresent() ? levelReaction.get().getType() : ReactionType.NONE);
    }

    /// Converts a Level entity into a summary DTO. No current user is associated,
    /// so isFavorited defaults to false.
    ///
    /// @param level the level entity to process
    /// @return a LevelSummaryDto containing summary data and statistics
    public LevelSummaryDto toSummary(final Level level) {
        return toSummary(level, Optional.empty());
    }

    /// Converts a Level entity into a summary DTO.
    /// Includes statistics and user-specific fields.
    ///
    /// @param level the level entity to process
    /// @param currentUserId the SWITCH id of the current user, if any
    /// @return a LevelSummaryDto with summary and user-specific data
    public LevelSummaryDto toSummary(final Level level, final Optional<String> currentUserId) {
        final LevelService.LevelStats stats = levelService.getLevelStats(level);
        final boolean isFavorited = isFavoritedBy(level, currentUserId);

        final String levelId = level.getId();

        final Optional<LevelReaction> levelReaction = levelReactionService
                .getLikeOrDislikeByUserForLevel(level.getCreatorSwitchId(), levelId);

        return new LevelSummaryDto(
                levelId,
                level.getTitle(),
                resolveCreatorName(level.getCreatorSwitchId()),
                level.isPublished(),
                levelService.isCreatorReadyToPublish(level),
                stats.players(),
                stats.playersThatCompleted(),
                stats.ratio(),
                stats.totalAttempts(),
                level.getThumbnailUrl(),
                level.getTheme(),
                level.getCheckpoints().size(),
                isFavorited,
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE),
                levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE),
                levelReaction.isPresent() ? levelReaction.get().getType() : ReactionType.NONE);
    }

    /// Converts a Level entity into a play DTO containing world and object layers.
    ///
    /// @param level the level entity to process
    /// @return a LevelPlayDto ready for client consumption
    public LevelPlayDto toPlay(final Level level) {
        final List<ObjectLayerObjectDto> objDtos = level.getObjectLayer().getObjects().entrySet().stream()
                .map(e -> new ObjectLayerObjectDto(
                        e.getKey().getX(),
                        e.getKey().getY(),
                        e.getValue().getType(),
                        e.getValue().getContent()))
                .toList();

        return new LevelPlayDto(
                level.getId(),
                level.getWorldLayer(),
                new ObjectLayerDto(objDtos),
                toClearConditionDto(level.getClearCondition()),
                level.getTheme(),
                level.getCheckpoints());
    }
}