package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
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

    /// Likes a level.
    ///
    /// @param levelId the id of the level to like
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @PostMapping("/{levelId}/like")
    public ResponseEntity<Void> addLike(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.addReaction(userId, levelId, ReactionType.LIKE);
        return ResponseEntity.ok().build();
    }

    /// Removes a like from a level.
    ///
    /// @param levelId the id of the level to unlike
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @DeleteMapping("/{levelId}/like")
    public ResponseEntity<Void> removeLike(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.removeReaction(userId, levelId, ReactionType.LIKE);
        return ResponseEntity.ok().build();
    }

    /// Dislikes a level.
    ///
    /// @param levelId the id of the level to dislike
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @PostMapping("/{levelId}/dislike")
    public ResponseEntity<Void> addDislike(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.addReaction(userId, levelId, ReactionType.DISLIKE);
        return ResponseEntity.ok().build();
    }

    /// Removes a dislike from a level.
    ///
    /// @param levelId the id of the level to un-dislike
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @DeleteMapping("/{levelId}/dislike")
    public ResponseEntity<Void> removeDislike(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.removeReaction(userId, levelId, ReactionType.DISLIKE);
        return ResponseEntity.ok().build();
    }

    /// Favorites a level.
    ///
    /// @param levelId the id of the level to favorite
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @PostMapping("/{levelId}/favorite")
    public ResponseEntity<Void> addFavorite(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.addReaction(userId, levelId, ReactionType.FAVORITE);
        return ResponseEntity.ok().build();
    }

    /// Removes a favorite from a level.
    ///
    /// @param levelId the id of the level to un-favorite
    /// @param userId  the id of the authenticated user (injected from request)
    /// @return 200 OK on success
    @DeleteMapping("/{levelId}/favorite")
    public ResponseEntity<Void> removeFavorite(
            @PathVariable final String levelId,
            @RequestAttribute("userId") final String userId) {
        levelReactionService.removeReaction(userId, levelId, ReactionType.FAVORITE);
        return ResponseEntity.ok().build();
    }
}