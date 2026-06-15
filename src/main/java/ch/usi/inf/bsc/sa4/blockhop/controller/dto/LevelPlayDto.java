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
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import java.util.List;

/// Data Transfer Object containing the data needed to play a level.
///
/// @param id             the level id
/// @param worldLayer     the world layer of the level
/// @param objectLayer    the object layer of the level
/// @param clearCondition the clear condition of the level
/// @param theme          the visual theme of the level
/// @param checkpoints    the checkpoints of the level
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides level play data for API responses
///
public record LevelPlayDto(
        String id,
        WorldLayer worldLayer,
        ObjectLayerDto objectLayer,
        ClearConditionDto clearCondition,
        String theme,
        List<CheckpointPosition> checkpoints
) {}