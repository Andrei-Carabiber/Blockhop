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


package ch.usi.inf.bsc.sa4.blockhop.controller;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.ReactionsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/// Controller for managing level reactions (likes, dislikes, favorites).
@RestController
@RequestMapping("/levels")
public class LevelReactionController {

    /// Service for level reaction operations.
    private final LevelReactionService levelReactionService;

    /// Constructs a LevelReactionController with the required dependencies.
    ///
    /// @param levelReactionService the service for level reaction data
    public LevelReactionController(final LevelReactionService levelReactionService) {
        this.levelReactionService = levelReactionService;
    }

    /// Helper method to map an LevelReaction domain model to an ReactionsDto.
    ///
    /// @param levelId the id of the level
    /// @param reaction the reaction we want to map
    /// @return the corresponding Data Transfer Object (DTO)
    ///
    private ReactionsDto toDto(final String levelId, final Optional<LevelReaction> reaction) {
        
        final int likes = levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.LIKE);
        final int dislikes = levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.DISLIKE);
        final int favorites = levelReactionService.countReactionsByLevelAndType(levelId, ReactionType.FAVORITE);

        final boolean isFavorited = reaction.isPresent()
                && levelReactionService.isLevelFavoritedByUser(reaction.get().getUserId(), levelId);

        return ReactionsDto.from(likes, dislikes, favorites, reaction, isFavorited);
    }

    /// Likes a level.
    ///
    /// @param levelId the id of the level to like
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{levelId}/like")
    public ResponseEntity<ReactionsDto> addLike(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        final LevelReaction reaction = levelReactionService.addReaction(userId, levelId, ReactionType.LIKE);
        
        return ResponseEntity.ok(toDto(levelId, Optional.of(reaction)));
    }

    /// Removes a like from a level.
    ///
    /// @param levelId the id of the level to unlike
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @DeleteMapping("/{levelId}/like")
    public ResponseEntity<ReactionsDto> removeLike(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelReactionService.removeReaction(userId, levelId, ReactionType.LIKE);
        return ResponseEntity.ok(toDto(levelId, Optional.empty()));
    }

    /// Dislikes a level.
    ///
    /// @param levelId the id of the level to dislike
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{levelId}/dislike")
    public ResponseEntity<ReactionsDto> addDislike(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        final LevelReaction reaction = levelReactionService.addReaction(userId, levelId, ReactionType.DISLIKE);
        return ResponseEntity.ok(toDto(levelId, Optional.of(reaction)));
    }

    /// Removes a dislike from a level.
    ///
    /// @param levelId the id of the level to un-dislike
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @DeleteMapping("/{levelId}/dislike")
    public ResponseEntity<ReactionsDto> removeDislike(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelReactionService.removeReaction(userId, levelId, ReactionType.DISLIKE);
        return ResponseEntity.ok(toDto(levelId, Optional.empty()));
    }

    /// Favorites a level.
    ///
    /// @param levelId the id of the level to favorite
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @PostMapping("/{levelId}/favorite")
    public ResponseEntity<ReactionsDto> addFavorite(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        final LevelReaction reaction = levelReactionService.addReaction(userId, levelId, ReactionType.FAVORITE);
        return ResponseEntity.ok(toDto(levelId, Optional.of(reaction)));
    }

    /// Removes a favorite from a level.
    ///
    /// @param levelId the id of the level to un-favorite
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity with:
    /// - 200 OK and ReactionDTO on success
    /// - 403 Forbidden if the user is not the owner of an unpublished level
    /// - 404 Not Found if the original level does not exist
    @DeleteMapping("/{levelId}/favorite")
    public ResponseEntity<ReactionsDto> removeFavorite(
            @PathVariable final String levelId,
            final OAuth2AuthenticationToken authentication) {
        final String userId = authentication.getPrincipal().getName();
        levelReactionService.removeReaction(userId, levelId, ReactionType.FAVORITE);
        return ResponseEntity.ok(toDto(levelId, Optional.empty()));
    }
}