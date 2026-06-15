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


package ch.usi.inf.bsc.sa4.blockhop.model;

/// Represents the type of reaction a user can have on a level.
/// A user can like, dislike or favorite a level, or have no reaction at all.
public enum ReactionType {

    /// The level is liked by the user 
    LIKE,

    /// The level is disliked by the user 
    DISLIKE, 

    /// The level is favorited by the user 
    FAVORITE,

    /// The level has no reaction by the user 
    NONE
}
