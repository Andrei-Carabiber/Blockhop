package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelService;
import org.springframework.stereotype.Component;

import java.util.List;

/// Mapper responsible for converting Level entities and related models into
/// DTOs. Centralizes all transformation logic to reduce coupling
/// in LevelController.
@Component
public class LevelMapper {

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

    /// Converts a Level entity into a summary DTO.
    /// Includes statistics and user-specific fields.
    ///
    /// @param level            the level to process
    /// @param stats            the pre-calculated statistics for this level
    /// @param isFavorited      whether the current viewer has favorite the level
    /// @param likes            the total number of likes
    /// @param dislikes         the total number of dislikes
    /// @param favorites        the total number of times it was favorite
    /// @param userReactionType the active reaction type of the current user
    /// @return a LevelDetailsDto with stats and per-user data
    public LevelDetailsDto toDetails(
            final Level level,
            final LevelService.LevelStats stats,
            final boolean isFavorited,
            final long likes,
            final long dislikes,
            final long favorites,
            final ReactionType userReactionType) {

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
                toClearConditionDto(level.getClearCondition()),
                level.getThumbnailUrl(),
                level.getTheme(),
                level.getCheckpoints(),
                isFavorited,
                (int) likes,
                (int) dislikes,
                (int) favorites,
                userReactionType);
    }

    /// Converts a Level entity into a summary DTO.
    /// Includes statistics and user-specific fields.
    ///
    /// @param level              the level entity to process
    /// @param stats              the pre-calculated statistics for this level
    /// @param creatorDisplayName the already resolved creator name
    /// @param isCreatorReady     whether the creator satisfies ready-to-publish checks
    /// @param isFavorited        whether the current viewer has favorited the level
    /// @param likes              the total number of likes
    /// @param dislikes           the total number of dislikes
    /// @param favorites          the total number of times it was favorited
    /// @param userReactionType   the active reaction type of the current user
    /// @return a LevelSummaryDto with summary and user-specific data
    public LevelSummaryDto toSummary(
            final Level level,
            final LevelService.LevelStats stats,
            final String creatorDisplayName,
            final boolean isCreatorReady,
            final boolean isFavorited,
            final long likes,
            final long dislikes,
            final long favorites,
            final ReactionType userReactionType) {

        return new LevelSummaryDto(
                level.getId(),
                level.getTitle(),
                creatorDisplayName,
                level.isPublished(),
                isCreatorReady,
                stats.players(),
                stats.playersThatCompleted(),
                stats.ratio(),
                stats.totalAttempts(),
                level.getThumbnailUrl(),
                level.getTheme(),
                level.getCheckpoints().size(),
                isFavorited,
                (int) likes,
                (int) dislikes,
                (int) favorites,
                userReactionType);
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