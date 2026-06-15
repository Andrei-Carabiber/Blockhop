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

/// Data Transfer Object for removing an object from the object layer.
///
/// @param x          the x coordinate of the object to remove
/// @param y          the y coordinate of the object to remove
/// @param objectType the type of the object to remove
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object coordinate data for remove operations
///
public record RemoveObjectDto(int x, int y, ObjectType objectType) { }
