package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;

/// DTO containing the reactions related to a level.
/// Stores the number of likes, dislikes, favorites,
/// and the current user's reaction.
///
/// @param likes      number of likes received by the level
/// @param dislikes   number of dislikes received by the level
/// @param favorites  number of times the level was added to favorites
/// @param myReaction reaction left by the current user
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides reaction data for a level
public record LevelReactionDto(
        int likes,
        int dislikes,
        int favorites,
        ReactionType myReaction
) {}