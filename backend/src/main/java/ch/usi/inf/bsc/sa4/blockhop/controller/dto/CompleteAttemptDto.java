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

import java.time.LocalDateTime;

/// Data Transfer Object for completing an in-progress attempt.
///
/// @param levelId        the ID of the level being completed
/// @param endedAt        the time the attempt ended
/// @param reachedEndGate whether the player reached the end gate
/// @param coinsCollected the total number of coins collected during the attempt
/// @param snailsKilled   the total number of snails killed during the attempt
/// @param slimesKilled   the total number of slimes killed during the attempt
/// @param boxesBroken    the total number of boxes broken during the attempt
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides completion data for API requests
///
public record CompleteAttemptDto(
        String levelId,
        LocalDateTime endedAt,
        boolean reachedEndGate,
        int coinsCollected,
        int snailsKilled,
        int slimesKilled,
        int boxesBroken
) {}