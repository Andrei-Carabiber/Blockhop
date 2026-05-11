package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelReactionRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

/// Tests for the UserService class.
///
@DisplayName("In the UserService class")
class UserServiceTest {

        /// The UserService to test.
        ///
        private UserRepository userRepository;

        /// The UserService to test.
        ///
        private UserService userService;

        /// The Attempt repo
        ///
        private AttemptRepository attemptRepository;
        /// The Level repo
        ///
        private LevelRepository levelRepository;
        /// The Level reaction repo
        ///
        private LevelReactionRepository levelReactionRepository;

        // Constants
        /// A sample switch ID: "switch-123".
        ///
        private static final String SWITCH_ID_1 = "switch-123";
        /// A sample switch ID: "switch-456".
        ///
        private static final String SWITCH_ID_2 = "switch-456";
        /// A sample switch ID: "switch-789.
        ///
        private static final String SWITCH_ID_3 = "switch-789";
        /// A sample switch ID: "switch-999".
        ///
        private static final String SWITCH_ID_4 = "switch-999";

        /// A sample level ID
        private static final String LEVEL_ID_1 = "level-1";

        /// A sample level ID
        private static final String LEVEL_ID_3 = "level-3";

        /// A sample level ID
        private static final String LEVEL_ID_4 = "level-4";

        /// A sample level ID deleted
        private static final String LEVEL_ID_DELETED = "deleted-level";

        /// A sample username: "jk67".
        ///
        private static final String USERNAME = "jk67";

        @BeforeEach
        void setUp() {

                userRepository = Mockito.mock(UserRepository.class);
                attemptRepository = Mockito.mock(AttemptRepository.class);
                levelRepository = Mockito.mock(LevelRepository.class);
                levelReactionRepository = Mockito.mock(LevelReactionRepository.class);

                this.userService = new UserService(userRepository, attemptRepository, levelRepository,
                                levelReactionRepository);
        }

        /// Test class for getOrCreateUserAfterLogin(String switchId, String username).
        ///
        @Nested
        @DisplayName("getOrCreateUserAfterLogin")
        class GetOrCreateUserAfterLoginTests {

                @Test
                @DisplayName("returns the existing user when the user is already in the database")
                void returnsExistingUserWhenUserExists() {
                        final User existingUser = new User(SWITCH_ID_1, "loris");
                        Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(existingUser));

                        final User result = userService.getOrCreateUserAfterLogin(SWITCH_ID_1, "loris");

                        Assertions.assertEquals(existingUser, result);
                        Mockito.verify(userRepository).findById(SWITCH_ID_1);
                        Mockito.verify(userRepository, Mockito.never()).save(ArgumentMatchers.any(User.class));
                }

                @Test
                @DisplayName("creates and saves a new user when the user does not exist")
                void createsAndSavesNewUserWhenUserDoesNotExist() {
                        Mockito.when(userRepository.findById(SWITCH_ID_2)).thenReturn(Optional.empty());

                        final User savedUser = new User(SWITCH_ID_2, USERNAME);
                        Mockito.when(userRepository.save(ArgumentMatchers.any(User.class))).thenReturn(savedUser);

                        final User result = userService.getOrCreateUserAfterLogin(SWITCH_ID_2, USERNAME);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(SWITCH_ID_2, result.getSwitchId()),
                                        () -> Assertions.assertEquals(USERNAME, result.getUsername()),

                                        () -> {
                                                final ArgumentCaptor<User> userCaptor = ArgumentCaptor
                                                                .forClass(User.class);
                                                Mockito.verify(userRepository).save(userCaptor.capture());

                                                final User capturedUser = userCaptor.getValue();
                                                Assertions.assertEquals(SWITCH_ID_2, capturedUser.getSwitchId());
                                                Assertions.assertEquals(USERNAME, capturedUser.getUsername());
                                        });

                }
        }

        /// Test class for getUserProfile(String switchId).
        ///
        @Nested
        @DisplayName("getUserProfile")
        class GetUserProfileTests {

                @Test
                @DisplayName("returns the user profile when the user exists")
                void returnsUserProfileWhenUserExists() {
                        final User user = new User(SWITCH_ID_3, "lmaooo");
                        Mockito.when(userRepository.findById(SWITCH_ID_3)).thenReturn(Optional.of(user));

                        final UserProfileDto result = userService.getUserProfile(SWITCH_ID_3).get();

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(SWITCH_ID_3, result.getSwitchId()),
                                        () -> Assertions.assertEquals("lmaooo", result.getUsername()));
                        Mockito.verify(userRepository).findById(SWITCH_ID_3);
                }

                @Test
                @DisplayName("return empty Optional when the user does not exist")
                void returnsEmptyOptionalWhenUserDoesNotExist() {
                        Mockito.when(userRepository.findById("missing-user")).thenReturn(Optional.empty());

                        Assertions.assertEquals(Optional.empty(), userService.getUserProfile("missing-user"));
                        Mockito.verify(userRepository).findById("missing-user");
                }
        }

        /// Test class for getUserStats(String switchId).
        ///
        @Nested
        @DisplayName("getUserStats")
        class GetUserStatsTests {

                @Test
                @DisplayName("returns stats when repositories contain values")
                void returnsStatsWhenValuesExist() {
                        final Level level1 = new Level(
                                        "Level1",
                                        SWITCH_ID_1,
                                        "",
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition());

                        final Level level2 = new Level(
                                        "Level2",
                                        SWITCH_ID_1,
                                        "",
                                        new WorldLayer(),
                                        new ObjectLayer(),
                                        new ClearCondition());

                        Mockito.when(levelRepository.findAllByPublishedTrue())
                                        .thenReturn(List.of(level1, level2));

                        Mockito.when(attemptRepository
                                        .countDistinctLevelsByUserIdAndLevelIdIn(
                                                        Mockito.eq(SWITCH_ID_1),
                                                        ArgumentMatchers.anyList()))
                                        .thenReturn(Optional.of(5));

                        Mockito.when(attemptRepository
                                        .countDistinctLevelsByUserIdAndCompletedTrueAndLevelIdIn(
                                                        Mockito.eq(SWITCH_ID_1),
                                                        ArgumentMatchers.anyList()))
                                        .thenReturn(Optional.of(3));

                        final UserStatsDto result = userService.getUserStats(SWITCH_ID_1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(SWITCH_ID_1, result.userId()),
                                        () -> Assertions.assertEquals(5, result.levelsPlayed()),
                                        () -> Assertions.assertEquals(3, result.levelsCompleted()));
                }

                @Test
                @DisplayName("returns zero stats when repositories return empty optionals")
                void returnsZeroStatsWhenEmpty() {
                        Mockito.when(levelRepository.findAllByPublishedTrue())
                                        .thenReturn(List.of());

                        Mockito.when(attemptRepository
                                        .countDistinctLevelsByUserIdAndLevelIdIn(
                                                        Mockito.eq(SWITCH_ID_1),
                                                        ArgumentMatchers.anyList()))
                                        .thenReturn(Optional.empty());

                        Mockito.when(attemptRepository
                                        .countDistinctLevelsByUserIdAndCompletedTrueAndLevelIdIn(
                                                        Mockito.eq(SWITCH_ID_1),
                                                        ArgumentMatchers.anyList()))
                                        .thenReturn(Optional.empty());

                        final UserStatsDto result = userService.getUserStats(SWITCH_ID_1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(0, result.levelsPlayed()),
                                        () -> Assertions.assertEquals(0, result.levelsCompleted()));

                }
        }

        /// Test class for getAuthenticatedUser(String switchId).
        ///
        @Nested
        @DisplayName("getAuthenticatedUser")
        class GetAuthenticatedUserTests {

                @Test
                @DisplayName("returns the authenticated user dto when the user exists")
                void returnsAuthenticatedUserDtoWhenUserExists() {
                        final User user = new User(SWITCH_ID_4, "alboda");
                        Mockito.when(userRepository.findById(SWITCH_ID_4)).thenReturn(Optional.of(user));

                        final AuthenticatedUserDto result = userService.getAuthenticatedUser(SWITCH_ID_4).get();

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(SWITCH_ID_4, result.getSwitchId()),
                                        () -> Assertions.assertEquals("alboda", result.getUsername()));
                        Mockito.verify(userRepository).findById(SWITCH_ID_4);
                }

                @Test
                @DisplayName("return empty Optional when the authenticated user does not exist")
                void returnsEmptyOptionalWhenAuthenticatedUserDoesNotExist() {
                        Mockito.when(userRepository.findById("unknown-user")).thenReturn(Optional.empty());

                        Assertions.assertEquals(Optional.empty(), userService.getAuthenticatedUser("unknown-user"));
                        Mockito.verify(userRepository).findById("unknown-user");
                }
        }

        /// Test class for listFavorites(String switchId).
        ///
        @Nested
        @DisplayName("listFavorites")
        class ListFavoritesTests {

                @Test
                @DisplayName("returns favorite levels for a user who has favorites")
                void returnsFavoriteLevelsWhenUserHasFavorites() {
                        final Level level1 = new Level(LEVEL_ID_1, SWITCH_ID_1, "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());
                        final Level level2 = new Level("level-2", SWITCH_ID_1, "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());

                        level1.setPublished(true);
                        level2.setPublished(true);

                        final LevelReaction reaction1 = new LevelReaction(SWITCH_ID_1, LEVEL_ID_1,
                                        ReactionType.FAVORITE,
                                        LocalDateTime.now(ZoneOffset.UTC));
                        final LevelReaction reaction2 = new LevelReaction(SWITCH_ID_1, "level-2", ReactionType.FAVORITE,
                                        LocalDateTime.now(ZoneOffset.UTC));

                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_1, ReactionType.FAVORITE))
                                        .thenReturn(List.of(reaction1, reaction2));
                        Mockito.when(levelRepository.findById(LEVEL_ID_1)).thenReturn(Optional.of(level1));
                        Mockito.when(levelRepository.findById("level-2")).thenReturn(Optional.of(level2));

                        final List<Level> result = userService.listFavorites(SWITCH_ID_1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(2, result.size()),
                                        () -> Assertions.assertTrue(result.contains(level1)),
                                        () -> Assertions.assertTrue(result.contains(level2)));
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_1,
                                        ReactionType.FAVORITE);
                }

                @Test
                @DisplayName("returns empty list when user has no favorites")
                void returnsEmptyListWhenUserHasNoFavorites() {
                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_2, ReactionType.FAVORITE))
                                        .thenReturn(List.of());

                        final List<Level> result = userService.listFavorites(SWITCH_ID_2);

                        Assertions.assertTrue(result.isEmpty());
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_2,
                                        ReactionType.FAVORITE);
                }
        }

        /// Test class for listLiked(String switchId).
        ///
        @Nested
        @DisplayName("listLiked")
        class ListLikedTests {

                @Test
                @DisplayName("returns liked levels for a user who has liked levels")
                void returnsLikedLevelsWhenUserHasLikedLevels() {
                        final Level level1 = new Level(LEVEL_ID_3, SWITCH_ID_2, "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());

                        level1.setPublished(true);
                        final LevelReaction reaction = new LevelReaction(SWITCH_ID_2, LEVEL_ID_3, ReactionType.LIKE,
                                        LocalDateTime.now(ZoneOffset.UTC));

                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_2, ReactionType.LIKE))
                                        .thenReturn(List.of(reaction));
                        Mockito.when(levelRepository.findById(LEVEL_ID_3)).thenReturn(Optional.of(level1));

                        final List<Level> result = userService.listLiked(SWITCH_ID_2);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(1, result.size()),
                                        () -> Assertions.assertTrue(result.contains(level1)));
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_2, ReactionType.LIKE);
                }

                @Test
                @DisplayName("returns empty list when user has no liked levels")
                void returnsEmptyListWhenUserHasNoLikedLevels() {
                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_1, ReactionType.LIKE))
                                        .thenReturn(List.of());

                        final List<Level> result = userService.listLiked(SWITCH_ID_1);

                        Assertions.assertTrue(result.isEmpty());
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_1, ReactionType.LIKE);
                }
        }

        /// Test class for listDisliked(String switchId).
        ///
        @Nested
        @DisplayName("listDisliked")
        class ListDislikedTests {

                @Test
                @DisplayName("returns disliked levels for a user who has disliked levels")
                void returnsDislikedLevelsWhenUserHasDislikedLevels() {
                        final Level level1 = new Level(LEVEL_ID_4, SWITCH_ID_1, "", new WorldLayer(), new ObjectLayer(),
                                        new ClearCondition());
                        level1.setPublished(true);

                        final LevelReaction reaction = new LevelReaction(SWITCH_ID_1, LEVEL_ID_4, ReactionType.DISLIKE,
                                        LocalDateTime.now(ZoneOffset.UTC));

                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_1, ReactionType.DISLIKE))
                                        .thenReturn(List.of(reaction));
                        Mockito.when(levelRepository.findById(LEVEL_ID_4)).thenReturn(Optional.of(level1));

                        final List<Level> result = userService.listDisliked(SWITCH_ID_1);

                        Assertions.assertAll(
                                        () -> Assertions.assertEquals(1, result.size()),
                                        () -> Assertions.assertTrue(result.contains(level1)));
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_1,
                                        ReactionType.DISLIKE);
                }

                @Test
                @DisplayName("returns empty list when user has no disliked levels")
                void returnsEmptyListWhenUserHasNoDislikedLevels() {
                        Mockito.when(levelReactionRepository.findAllByUserIdAndType(SWITCH_ID_2, ReactionType.DISLIKE))
                                        .thenReturn(List.of());

                        final List<Level> result = userService.listDisliked(SWITCH_ID_2);

                        Assertions.assertTrue(result.isEmpty());
                        Mockito.verify(levelReactionRepository).findAllByUserIdAndType(SWITCH_ID_2,
                                        ReactionType.DISLIKE);
                }
        }
}