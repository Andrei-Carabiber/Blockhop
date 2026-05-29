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

import java.util.List;

import org.jspecify.annotations.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearConditionType;

public record CreateLevelDto(
    @Nullable String id,
    String title,
    String description,
    ClearConditionDto clearCondition,
    @Nullable String theme,
    @Nullable List<CheckpointPosition> checkpoints
) {
    public CreateLevelDto {
        if (checkpoints != null) {
            checkpoints = List.copyOf(checkpoints);
        }
        if (checkpoints != null && !checkpoints.isEmpty()
                && clearCondition != null
                && clearCondition.type() != null
                && ClearConditionType.valueOf(clearCondition.type().toUpperCase()) != ClearConditionType.NONE) {
            throw new IllegalArgumentException("Level cannot have checkpoints if it has a ClearCondition.");
        }
    }
}
