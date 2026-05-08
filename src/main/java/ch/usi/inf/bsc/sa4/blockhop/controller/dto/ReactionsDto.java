package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import java.util.Optional;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;

public record ReactionsDto(
    int likes,
    int dislikes,
    int favorites,
    ReactionType myReaction
) {
    public static ReactionsDto from(int likes, int dislikes, int favorites, final Optional<LevelReaction> reaction) {
        if (reaction.isEmpty()) return new ReactionsDto(likes, dislikes, favorites, ReactionType.NONE);
        return new ReactionsDto(likes, dislikes, favorites, reaction.get().getType());
    }
}
