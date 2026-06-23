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

/// Data Transfer Object representing a single placed object in the object layer.
///
/// @param x       the x coordinate of the object
/// @param y       the y coordinate of the object
/// @param type    the type of the placed object
/// @param content the content of the placed object (e.g. coin inside a box)
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides object placement data for API responses
///
public record ObjectLayerObjectDto(int x, int y, ObjectType type, ObjectType content) {
}
