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

/// Data Transfer Object representing a level's clear condition.
///
/// @param type        the string name of the condition type (e.g. "COLLECT_COINS")
/// @param targetValue the target amount required to clear the condition
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides clear condition data for API requests and responses
///
public record ClearConditionDto(
    String type,
    int targetValue
) {}
