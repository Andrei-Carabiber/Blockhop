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

import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for one world layer operation inside a batch save.
///
/// @param type the operation type, either update or remove
/// @param x the x coordinate of the tile
/// @param y the y coordinate of the tile
/// @param gid the tile gid used by update operations
///
public record WorldLayerBatchOperationDTO(@Nullable String type, int x, int y, @Nullable Integer gid) {
}
