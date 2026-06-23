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

/// Data Transfer Object for adding an object to the object layer.
///
/// @param x    the x coordinate where the object is placed
/// @param y    the y coordinate where the object is placed
/// @param type the type of the object to place
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object placement data for add operations in API requests
///
public record AddObjectDto(int x, int y, ObjectType type) { }