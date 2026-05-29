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

/// Data Transfer Object for updating the progress of an in-progress attempt.
///
/// @param progressType type of progress event (e.g. "COIN", "SLIME")
/// @param amount       the amount to add to the progress counter
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides progress update data for API requests
///
public record AttemptProgressUpdateDto(
        String progressType,
        int amount
) {
}