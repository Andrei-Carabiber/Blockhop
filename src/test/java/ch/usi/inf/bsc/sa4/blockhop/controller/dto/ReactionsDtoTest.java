package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

/// Tests for ReactionsDto.
@DisplayName("In the ReactionsDto class")
class ReactionsDtoTest {

    /// Sample like count used throughout the tests.
    private static final int LIKES = 5;

    /// Sample dislike count used throughout the tests.
    private static final int DISLIKES = 2;

    /// Sample favorite count used throughout the tests.
    private static final int FAVORITES = 3;

    /// Sample user ID used throughout the tests.
    private static final String USER_ID = "user-123";

    /// Sample level ID used throughout the tests.
    private static final String LEVEL_ID = "level-abc";

    @Test
    @DisplayName("from() sets myReaction to NONE when no reaction is present")
    void fromSetsMyReactionToNoneWhenReactionIsEmpty() {
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.empty(), false);

        Assertions.assertAll(
                () -> Assertions.assertEquals(LIKES, dto.likes()),
                () -> Assertions.assertEquals(DISLIKES, dto.dislikes()),
                () -> Assertions.assertEquals(FAVORITES, dto.favorites()),
                () -> Assertions.assertEquals(ReactionType.NONE, dto.myReaction()),
                () -> Assertions.assertFalse(dto.isFavorited())
        );
    }

    @Test
    @DisplayName("from() sets myReaction to LIKE when user has liked the level")
    void fromSetsMyReactionToLikeWhenReactionIsLike() {
        final LevelReaction reaction = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.of(reaction), false);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ReactionType.LIKE, dto.myReaction()),
                () -> Assertions.assertFalse(dto.isFavorited())
        );
    }

    @Test
    @DisplayName("from() sets myReaction to DISLIKE when user has disliked the level")
    void fromSetsMyReactionToDislikeWhenReactionIsDislike() {
        final LevelReaction reaction = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.of(reaction), false);

        Assertions.assertEquals(ReactionType.DISLIKE, dto.myReaction());
    }

    @Test
    @DisplayName("from() sets myReaction to FAVORITE when user has favorited the level")
    void fromSetsMyReactionToFavoriteWhenReactionIsFavorite() {
        final LevelReaction reaction = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, LocalDateTime.now(ZoneOffset.UTC));
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.of(reaction), true);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ReactionType.FAVORITE, dto.myReaction()),
                () -> Assertions.assertTrue(dto.isFavorited())
        );
    }

    @Test
    @DisplayName("from() maps counts correctly when reaction is present")
    void fromMapsCountsCorrectlyWhenReactionIsPresent() {
        final LevelReaction reaction = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.of(reaction), false);

        Assertions.assertAll(
                () -> Assertions.assertEquals(LIKES, dto.likes()),
                () -> Assertions.assertEquals(DISLIKES, dto.dislikes()),
                () -> Assertions.assertEquals(FAVORITES, dto.favorites())
        );
    }

    @Test
    @DisplayName("from() correctly reflects isFavorited as true when passed true with no reaction")
    void fromReflectsIsFavoritedTrueWithNoReaction() {
        final ReactionsDto dto = ReactionsDto.from(LIKES, DISLIKES, FAVORITES, Optional.empty(), true);

        Assertions.assertAll(
                () -> Assertions.assertEquals(ReactionType.NONE, dto.myReaction()),
                () -> Assertions.assertTrue(dto.isFavorited())
        );
    }
}