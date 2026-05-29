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


package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ClearConditionDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelDetailsDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelPlayDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ObjectLayerObjectDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelReactionDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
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

    /// Converts a Level into a detailed DTO.
    /// Includes stats and user-related reaction data.
    ///
    /// @param level        level to convert
    /// @param stats        precomputed statistics for the level
    /// @param isFavorited  true if the current user favorites the level
    /// @param reaction     aggregated reaction data for the level
    /// @return detailed DTO for the level
    public LevelDetailsDto toDetails(
            final Level level,
            final LevelService.LevelStats stats,
            final boolean isFavorited,
            final LevelReactionDto reaction) {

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
                reaction.likes(),
                reaction.dislikes(),
                reaction.favorites(),
                reaction.myReaction());
    }

    /// Converts a Level into a summary DTO.
    /// Includes stats and user-related reaction data.
    ///
    /// @param level               level to convert
    /// @param stats               precomputed statistics for the level
    /// @param creatorDisplayName  display name of the creator
    /// @param isCreatorReady      true if the creator passed publish checks
    /// @param isFavorited         true if the current user favorites the level
    /// @param reaction            aggregated reaction data for the level
    /// @return summary DTO for the level
    public LevelSummaryDto toSummary(
            final Level level,
            final LevelService.LevelStats stats,
            final String creatorDisplayName,
            final boolean isCreatorReady,
            final boolean isFavorited,
            final LevelReactionDto reaction) {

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
                reaction.likes(),
                reaction.dislikes(),
                reaction.favorites(),
                reaction.myReaction());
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