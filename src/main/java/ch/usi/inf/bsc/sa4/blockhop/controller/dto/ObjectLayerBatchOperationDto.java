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

import ch.usi.inf.bsc.sa4.blockhop.model.ObjectType;
import org.jspecify.annotations.Nullable;

///
/// Data Transfer Object for one object layer operation inside a batch save.
///
/// @param type the operation type, either add, remove, or updateProperty
/// @param x the x coordinate of the object
/// @param y the y coordinate of the object
/// @param objectType the object type used by add operations
/// @param newContent the content value used by updateProperty operations
///
public record ObjectLayerBatchOperationDto(
        @Nullable String type,
        int x,
        int y,
        @Nullable ObjectType objectType,
        @Nullable String newContent
) {
}
