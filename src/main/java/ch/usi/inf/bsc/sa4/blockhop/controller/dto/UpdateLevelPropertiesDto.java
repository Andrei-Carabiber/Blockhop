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

import com.mongodb.lang.Nullable;
import ch.usi.inf.bsc.sa4.blockhop.model.CheckpointPosition;
import java.util.List;

public record UpdateLevelPropertiesDto(
        String newTitle,
        String newDescription,
        ClearConditionDto newCondition,
        @Nullable String theme,
        @Nullable List<CheckpointPosition> checkpoints
) {
    /// The maximum number of checkpoints allowed in a level.
    /* default */static final int MAX_CHECKPOINTS = 3;

    public UpdateLevelPropertiesDto {
        if (checkpoints != null) {
            checkpoints = List.copyOf(checkpoints);
            if (checkpoints.size() > MAX_CHECKPOINTS) {
                throw new IllegalArgumentException("Level cannot have more than 3 checkpoints.");
            }
            for (final CheckpointPosition checkpoint : checkpoints) {
                if (checkpoint.x() < 0 || checkpoint.y() < 0) {
                    throw new IllegalArgumentException("Checkpoint position coordinates cannot be negative.");
                }
            }
        }
    }
}