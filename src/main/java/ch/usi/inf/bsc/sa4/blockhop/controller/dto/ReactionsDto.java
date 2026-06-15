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

import java.util.Optional;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;

/// DTO representing the reaction counts and the authenticated user's reaction
/// state for a given level.
///
public record ReactionsDto(
        int likes,
        int dislikes,
        int favorites,
        ReactionType myReaction,
        boolean isFavorited) {
            
    /// Creates a ReactionsDto from raw counts and an optional user reaction. If no
    /// reaction is present, myReaction is set to ReactionType.NONE.
    ///
    /// @param likes       the total number of likes for the level
    /// @param dislikes    the total number of dislikes for the level
    /// @param favorites   the total number of times the level has been favorited
    /// @param reaction    the authenticated user's reaction, if any
    /// @param isFavorited whether the authenticated user has favorited the level
    /// @return a ReactionsDto populated with the given values
    public static ReactionsDto from(final int likes, final int dislikes, final int favorites,
            final Optional<LevelReaction> reaction, final boolean isFavorited) {
        final ReactionType myReaction = reaction.isEmpty() ? ReactionType.NONE : reaction.get().getType();
        return new ReactionsDto(likes, dislikes, favorites, myReaction, isFavorited);
    }
}