package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelReactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentMatchers;

///
/// Tests for the LevelReactionService class.
///
@DisplayName("In the LevelReactionService class")
class LevelReactionServiceTest {

    /// Sample user ID.
    private static final String USER_ID = "user-123";

    /// Sample other user ID (not the level creator).
    private static final String OTHER_USER_ID = "user-456";

    /// Sample level ID.
    private static final String LEVEL_ID = "level-abc";

    /// The level reaction repository mock.
    private LevelReactionRepository levelReactionRepository;

    /// The level service mock.
    private LevelService levelService;

    /// The service under test.
    private LevelReactionService levelReactionService;

    /// A published level whose creator is USER_ID.
    private Level publishedLevel;

    /// An unpublished level whose creator is USER_ID.
    private Level unpublishedLevel;

    @BeforeEach
    void setUp() {
        levelReactionRepository = Mockito.mock(LevelReactionRepository.class);
        levelService = Mockito.mock(LevelService.class);
        levelReactionService = new LevelReactionService(levelReactionRepository, levelService);

        // A published level — any user can react to it.
        publishedLevel = Mockito.mock(Level.class);
        Mockito.when(publishedLevel.getCreatorSwitchId()).thenReturn(USER_ID);
        Mockito.when(publishedLevel.isPublished()).thenReturn(true);

        // An unpublished level owned by USER_ID — only USER_ID can react.
        unpublishedLevel = Mockito.mock(Level.class);
        Mockito.when(unpublishedLevel.getCreatorSwitchId()).thenReturn(USER_ID);
        Mockito.when(unpublishedLevel.isPublished()).thenReturn(false);

        Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(publishedLevel);
    }

    ///
    /// Tests for addReaction() with FAVORITE type.
    ///
    @Nested
    @DisplayName("addReaction() with FAVORITE")
    class AddFavoriteReactionTests {

        @Test
        @DisplayName("creates and saves a new favorite when none exists")
        void createsNewFavoriteWhenNoneExists() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(Optional.empty());

            final LevelReaction saved = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(saved);

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(ReactionType.FAVORITE, result.getType()),
                    () -> Mockito.verify(levelReactionRepository).save(ArgumentMatchers.any(LevelReaction.class))
            );
        }

        @Test
        @DisplayName("returns existing favorite without creating a duplicate")
        void returnsExistingFavoriteWhenAlreadyExists() {
            final LevelReaction existing = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(Optional.of(existing));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(existing);

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE);

            Assertions.assertEquals(existing, result);
        }

        @Test
        @DisplayName("throws SecurityException when user is not owner and level is not published")
        void throwsSecurityExceptionWhenUserNotOwnerAndLevelUnpublished() {
            Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(unpublishedLevel);

            Assertions.assertThrows(SecurityException.class,
                    () -> levelReactionService.addReaction(OTHER_USER_ID, LEVEL_ID, ReactionType.FAVORITE));
        }

        @Test
        @DisplayName("throws NoSuchElementException when level is not found")
        void throwsNoSuchElementExceptionWhenLevelNotFound() {
            Mockito.when(levelService.getLevelById(LEVEL_ID))
                    .thenThrow(new NoSuchElementException("Level not found"));

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE));
        }
    }

    ///
    /// Tests for addReaction() / addLikeDislikeReaction() with LIKE type.
    ///
    @Nested
    @DisplayName("addReaction() with LIKE")
    class AddLikeReactionTests {

        @Test
        @DisplayName("creates a new like when no like or dislike exists")
        void createsNewLikeWhenNoneExists() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.empty());

            final LevelReaction saved = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(saved);

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.LIKE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(ReactionType.LIKE, result.getType()),
                    () -> Mockito.verify(levelReactionRepository).save(ArgumentMatchers.any(LevelReaction.class))
            );
        }

        @Test
        @DisplayName("returns existing like without saving a duplicate")
        void returnsExistingLikeWhenAlreadyLiked() {
            final LevelReaction existing = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.of(existing));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.empty());

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.LIKE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(existing, result),
                    () -> Mockito.verify(levelReactionRepository, Mockito.never()).save(ArgumentMatchers.any())
            );
        }

        @Test
        @DisplayName("removes existing dislike before saving a new like")
        void removesExistingDislikeBeforeLiking() {
            final LevelReaction existingDislike = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.of(existingDislike));

            final LevelReaction saved = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(saved);

            levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.LIKE);

            Mockito.verify(levelReactionRepository).delete(existingDislike);
            Mockito.verify(levelReactionRepository).save(ArgumentMatchers.any(LevelReaction.class));
        }

        @Test
        @DisplayName("throws SecurityException when user is not owner and level is not published")
        void throwsSecurityExceptionWhenUserNotOwnerAndLevelUnpublished() {
            Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(unpublishedLevel);

            Assertions.assertThrows(SecurityException.class,
                    () -> levelReactionService.addReaction(OTHER_USER_ID, LEVEL_ID, ReactionType.LIKE));
        }

        @Test
        @DisplayName("throws NoSuchElementException when level is not found")
        void throwsNoSuchElementExceptionWhenLevelNotFound() {
            Mockito.when(levelService.getLevelById(LEVEL_ID))
                    .thenThrow(new NoSuchElementException("Level not found"));

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.LIKE));
        }
    }

    ///
    /// Tests for addReaction() / addLikeDislikeReaction() with DISLIKE type.
    ///
    @Nested
    @DisplayName("addReaction() with DISLIKE")
    class AddDislikeReactionTests {

        @Test
        @DisplayName("creates a new dislike when no like or dislike exists")
        void createsNewDislikeWhenNoneExists() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.empty());

            final LevelReaction saved = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(saved);

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(ReactionType.DISLIKE, result.getType()),
                    () -> Mockito.verify(levelReactionRepository).save(ArgumentMatchers.any(LevelReaction.class))
            );
        }

        @Test
        @DisplayName("returns existing dislike without saving a duplicate")
        void returnsExistingDislikeWhenAlreadyDisliked() {
            final LevelReaction existing = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.of(existing));

            final LevelReaction result = levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(existing, result),
                    () -> Mockito.verify(levelReactionRepository, Mockito.never()).save(ArgumentMatchers.any())
            );
        }

        @Test
        @DisplayName("removes existing like before saving a new dislike")
        void removesExistingLikeBeforeDisliking() {
            final LevelReaction existingLike = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.of(existingLike));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.empty());

            final LevelReaction saved = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.save(ArgumentMatchers.any(LevelReaction.class)))
                    .thenReturn(saved);

            levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE);

            Mockito.verify(levelReactionRepository).delete(existingLike);
            Mockito.verify(levelReactionRepository).save(ArgumentMatchers.any(LevelReaction.class));
        }

        @Test
        @DisplayName("throws SecurityException when user is not owner and level is not published")
        void throwsSecurityExceptionWhenUserNotOwnerAndLevelUnpublished() {
            Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(unpublishedLevel);

            Assertions.assertThrows(SecurityException.class,
                    () -> levelReactionService.addReaction(OTHER_USER_ID, LEVEL_ID, ReactionType.DISLIKE));
        }

        @Test
        @DisplayName("throws NoSuchElementException when level is not found")
        void throwsNoSuchElementExceptionWhenLevelNotFound() {
            Mockito.when(levelService.getLevelById(LEVEL_ID))
                    .thenThrow(new NoSuchElementException("Level not found"));

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> levelReactionService.addReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE));
        }
    }

    ///
    /// Tests for removeReaction().
    ///
    @Nested
    @DisplayName("removeReaction()")
    class RemoveReactionTests {

        @Test
        @DisplayName("deletes the reaction when it exists")
        void deletesReactionWhenPresent() {
            final LevelReaction existing = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.of(existing));

            levelReactionService.removeReaction(USER_ID, LEVEL_ID, ReactionType.LIKE);

            Mockito.verify(levelReactionRepository).delete(existing);
        }

        @Test
        @DisplayName("does nothing when no reaction exists")
        void doesNothingWhenReactionAbsent() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());

            levelReactionService.removeReaction(USER_ID, LEVEL_ID, ReactionType.LIKE);

            Mockito.verify(levelReactionRepository, Mockito.never()).delete(ArgumentMatchers.any());
        }

        @Test
        @DisplayName("throws SecurityException when user is not owner and level is not published")
        void throwsSecurityExceptionWhenUserNotOwnerAndLevelUnpublished() {
            Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(unpublishedLevel);

            Assertions.assertThrows(SecurityException.class,
                    () -> levelReactionService.removeReaction(OTHER_USER_ID, LEVEL_ID, ReactionType.LIKE));
        }

        @Test
        @DisplayName("throws NoSuchElementException when level is not found")
        void throwsNoSuchElementExceptionWhenLevelNotFound() {
            Mockito.when(levelService.getLevelById(LEVEL_ID))
                    .thenThrow(new NoSuchElementException("Level not found"));

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> levelReactionService.removeReaction(USER_ID, LEVEL_ID, ReactionType.LIKE));
        }
    }

    ///
    /// Tests for getReactionsByUserAndType().
    ///
    @Nested
    @DisplayName("getReactionsByUserAndType()")
    class GetReactionsByUserAndTypeTests {

        @Test
        @DisplayName("returns all reactions of the given type for the user")
        void returnsAllMatchingReactions() {
            final LevelReaction r1 = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            final LevelReaction r2 = new LevelReaction(USER_ID, "level-xyz", ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findAllByUserIdAndType(USER_ID, ReactionType.LIKE))
                    .thenReturn(List.of(r1, r2));

            final List<LevelReaction> result = levelReactionService.getReactionsByUserAndType(USER_ID, ReactionType.LIKE);

            Assertions.assertEquals(2, result.size());
        }

        @Test
        @DisplayName("returns empty list when user has no reactions of that type")
        void returnsEmptyListWhenNoneExist() {
            Mockito.when(levelReactionRepository.findAllByUserIdAndType(USER_ID, ReactionType.DISLIKE))
                    .thenReturn(List.of());

            final List<LevelReaction> result = levelReactionService.getReactionsByUserAndType(USER_ID, ReactionType.DISLIKE);

            Assertions.assertTrue(result.isEmpty());
        }
    }

    ///
    /// Tests for getLikeOrDislikeByUserForLevel().
    ///
    @Nested
    @DisplayName("getLikeOrDislikeByUserForLevel()")
    class GetLikeOrDislikeByUserForLevelTests {

        @Test
        @DisplayName("returns the like reaction when a like exists")
        void returnsLikeWhenPresent() {
            final LevelReaction like = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.LIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.of(like));

            final Optional<LevelReaction> result = levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.isPresent()),
                    () -> Assertions.assertEquals(ReactionType.LIKE, result.get().getType())
            );
        }

        @Test
        @DisplayName("returns the dislike reaction when only a dislike exists")
        void returnsDislikeWhenNoLikeButDislikeExists() {
            final LevelReaction dislike = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.DISLIKE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.of(dislike));

            final Optional<LevelReaction> result = levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID);

            Assertions.assertAll(
                    () -> Assertions.assertTrue(result.isPresent()),
                    () -> Assertions.assertEquals(ReactionType.DISLIKE, result.get().getType())
            );
        }

        @Test
        @DisplayName("returns empty when neither like nor dislike exists")
        void returnsEmptyWhenNeitherExists() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(Optional.empty());
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(Optional.empty());

            final Optional<LevelReaction> result = levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID);

            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("throws SecurityException when user is not owner and level is not published")
        void throwsSecurityExceptionWhenUserNotOwnerAndLevelUnpublished() {
            Mockito.when(levelService.getLevelById(LEVEL_ID)).thenReturn(unpublishedLevel);

            Assertions.assertThrows(SecurityException.class,
                    () -> levelReactionService.getLikeOrDislikeByUserForLevel(OTHER_USER_ID, LEVEL_ID));
        }

        @Test
        @DisplayName("throws NoSuchElementException when level is not found")
        void throwsNoSuchElementExceptionWhenLevelNotFound() {
            Mockito.when(levelService.getLevelById(LEVEL_ID))
                    .thenThrow(new NoSuchElementException("Level not found"));

            Assertions.assertThrows(NoSuchElementException.class,
                    () -> levelReactionService.getLikeOrDislikeByUserForLevel(USER_ID, LEVEL_ID));
        }
    }

    ///
    /// Tests for isLevelFavoritedByUser().
    ///
    @Nested
    @DisplayName("isLevelFavoritedByUser()")
    class IsLevelFavoritedByUserTests {

        @Test
        @DisplayName("returns true when the user has favorited the level")
        void returnsTrueWhenFavorited() {
            final LevelReaction favorite = new LevelReaction(USER_ID, LEVEL_ID, ReactionType.FAVORITE, LocalDateTime.now(ZoneOffset.UTC));
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(Optional.of(favorite));

            Assertions.assertTrue(levelReactionService.isLevelFavoritedByUser(USER_ID, LEVEL_ID));
        }

        @Test
        @DisplayName("returns false when the user has not favorited the level")
        void returnsFalseWhenNotFavorited() {
            Mockito.when(levelReactionRepository.findByUserIdAndLevelIdAndType(USER_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(Optional.empty());

            Assertions.assertFalse(levelReactionService.isLevelFavoritedByUser(USER_ID, LEVEL_ID));
        }
    }

    ///
    /// Tests for countReactionsByLevelAndType().
    ///
    @Nested
    @DisplayName("countReactionsByLevelAndType()")
    class CountReactionsByLevelAndTypeTests {

        @Test
        @DisplayName("returns the correct count for likes")
        void returnsCorrectLikeCount() {
            Mockito.when(levelReactionRepository.countByLevelIdAndType(LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(7);

            Assertions.assertEquals(7, levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.LIKE));
        }

        @Test
        @DisplayName("returns zero when no reactions of that type exist")
        void returnsZeroWhenNoReactions() {
            Mockito.when(levelReactionRepository.countByLevelIdAndType(LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(0);

            Assertions.assertEquals(0, levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.DISLIKE));
        }

        @Test
        @DisplayName("returns the correct count for favorites")
        void returnsCorrectFavoriteCount() {
            Mockito.when(levelReactionRepository.countByLevelIdAndType(LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(3);

            Assertions.assertEquals(3, levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.FAVORITE));
        }
    }
}