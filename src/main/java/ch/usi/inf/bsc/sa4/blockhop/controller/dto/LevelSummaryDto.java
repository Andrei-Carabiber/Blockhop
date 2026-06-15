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


package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;

/// Data Transfer Object containing summary details of a level.
///
/// @param id                 the unique identifier of the level
/// @param title              the title of the level
/// @param creatorName        the name of the creator
/// @param published          whether the level has been published
/// @param completedByCreator whether the creator has completed their own level
/// @param playersPlayed      the number of players who attempted the level
/// @param playersCompleted   the number of players who completed the level
/// @param clearRate          the ratio of completions to attempts
/// @param thumbnailUrl       the URL of the level's thumbnail image
/// @param theme              the visual theme of the level
/// @param isFavorited        whether the current user has favorited the level
/// @param likes              the number of likes the level has received
/// @param dislikes           the number of dislikes the level has received
/// @param favorites          the number of times the level has been favorited
/// @param myReaction         the current user's reaction to the level
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides summary level details data for API responses
///
public record LevelSummaryDto(
    String id,
    String title,
    String creatorName,
    boolean published,
    boolean completedByCreator,
    int playersPlayed,
    int playersCompleted,
    double clearRate,
    long totalAttempts,
    String thumbnailUrl,
    String theme,
    int checkpointsCount,
    boolean isFavorited,
    int likes,
    int dislikes,
    int favorites,
    ReactionType myReaction
) {}