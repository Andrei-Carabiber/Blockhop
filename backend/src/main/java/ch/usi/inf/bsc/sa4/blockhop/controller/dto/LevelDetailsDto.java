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

import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import java.util.List;

/// Data Transfer Object containing full details of a level.
///
/// @param id               the unique identifier of the level
/// @param title            the title of the level
/// @param description      the description of the level
/// @param creatorId        the switch ID of the creator
/// @param worldLayer       the world layer of the level
/// @param objectLayer      the object layer of the level
/// @param playersPlayed    the number of players who attempted the level
/// @param playersCompleted the number of players who completed the level
/// @param clearRate        the ratio of completions to attempts
/// @param clearCondition   the clear condition of the level
/// @param thumbnailURL     the URL of the level thumbnail
/// @param theme            the visual theme of the level
/// @param checkpoints      the checkpoints of the level
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides full level detail data for API responses
///
public record LevelDetailsDto(
    String id,
    String title,
    String description,
    String creatorId,
    WorldLayer worldLayer,
    ObjectLayer objectLayer,
    int playersPlayed,
    int playersCompleted,
    double clearRate,
    ClearConditionDto clearCondition,
    String thumbnailURL,
    String theme,
    List<CheckpointPosition> checkpoints,
    boolean isFavorited,
    int likes,
    int dislikes,
    int favorites,
    ReactionType myReaction
) {}