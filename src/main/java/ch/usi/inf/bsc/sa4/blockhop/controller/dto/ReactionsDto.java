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
        boolean isFavorited
) {
    /// Creates a ReactionsDto from raw counts and an optional user reaction.
    /// If no reaction is present, myReaction is set to ReactionType.NONE.
    ///
    /// @param likes       the total number of likes for the level
    /// @param dislikes    the total number of dislikes for the level
    /// @param favorites   the total number of times the level has been favorited
    /// @param reaction    the authenticated user's reaction, if any
    /// @param isFavorited whether the authenticated user has favorited the level
    /// @return a ReactionsDto populated with the given values
    public static ReactionsDto from(int likes, int dislikes, int favorites, final Optional<LevelReaction> reaction, boolean isFavorited) {
        if (reaction.isEmpty()) return new ReactionsDto(likes, dislikes, favorites, ReactionType.NONE, isFavorited);
        return new ReactionsDto(likes, dislikes, favorites, reaction.get().getType(), isFavorited);
    }
}