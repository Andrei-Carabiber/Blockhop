package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

///
///Tests for the UserService class.
///
@DisplayName("In the UserService class")
class UserServiceTest {

    ///
    /// The UserService to test.
    ///
    private UserRepository userRepository;

    ///
    /// The UserService to test.
    ///
    private UserService userService;

    ///
    /// The Attempt repo
    ///
    private AttemptRepository attemptRepository;
    ///
    ///The Level repo
    ///
    private LevelRepository levelRepository;

    // Constants
    ///
    /// A sample switch ID: "switch-123".
    ///
    private static final String SWITCH_ID_1 = "switch-123";
    ///
    /// A sample switch ID: "switch-456".
    ///
    private static final String SWITCH_ID_2 = "switch-456";
    ///
    /// A sample switch ID: "switch-789.
    ///
    private static final String SWITCH_ID_3 = "switch-789";
    ///
    /// A sample switch ID: "switch-999".
    ///
    private static final String SWITCH_ID_4 = "switch-999";
    ///
    /// A sample username: "jk67".
    ///
    private static final String USERNAME = "jk67";


    @BeforeEach
    void setUp() {
    
        userRepository = Mockito.mock(UserRepository.class);
        attemptRepository = Mockito.mock(AttemptRepository.class);
        levelRepository = Mockito.mock(LevelRepository.class);
        this.userService = new UserService(userRepository, attemptRepository, levelRepository);
    }

    ///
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
                    final ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
                    Mockito.verify(userRepository).save(userCaptor.capture());
        
                    final User capturedUser = userCaptor.getValue();
                    Assertions.assertEquals(SWITCH_ID_2, capturedUser.getSwitchId());
                    Assertions.assertEquals(USERNAME, capturedUser.getUsername());
                }
            );

        }
    }

    ///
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
                () -> Assertions.assertEquals("lmaooo", result.getUsername())
            );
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

    ///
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
                    new ClearCondition()
            );

            final Level level2 = new Level(
                    "Level2",
                    SWITCH_ID_1,
                    "",
                    new WorldLayer(),
                    new ObjectLayer(),
                    new ClearCondition()
            );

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
                    () -> Assertions.assertEquals(3, result.levelsCompleted())
            );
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
                () -> Assertions.assertEquals(0, result.levelsCompleted())
            );

        }
    }

    ///
    ///Test class for getAuthenticatedUser(String switchId).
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
                () -> Assertions.assertEquals("alboda", result.getUsername())
            );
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
    ///
    /// Test class for the favorites methods (addFavorite, removeFavorite, listFavorites).
    ///
    @Nested
    @DisplayName("favorites")
    class FavoritesTests {

        /// Sample level identifier used across favorites tests.
        private static final String LEVEL_ID_1 = "level-abc";

        /// Sample level identifier used across favorites tests.
        private static final String LEVEL_ID_2 = "level-def";

        /// Sample level identifier used across favorites tests.
        private static final String LEVEL_ID_3 = "level-ghi";

        @Test
        @DisplayName("addFavorite throws when the level does not exist")
        void addFavoriteThrowsWhenLevelMissing() {
            Mockito.when(levelRepository.existsById(LEVEL_ID_1)).thenReturn(false);

            Assertions.assertThrows(
                    java.util.NoSuchElementException.class,
                    () -> userService.addFavorite(SWITCH_ID_1, LEVEL_ID_1)
            );
            Mockito.verify(userRepository, Mockito.never()).save(ArgumentMatchers.any(User.class));
        }

        @Test
        @DisplayName("addFavorite throws when the user does not exist")
        void addFavoriteThrowsWhenUserMissing() {
            Mockito.when(levelRepository.existsById(LEVEL_ID_1)).thenReturn(true);
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.empty());

            Assertions.assertThrows(
                    java.util.NoSuchElementException.class,
                    () -> userService.addFavorite(SWITCH_ID_1, LEVEL_ID_1)
            );
            Mockito.verify(userRepository, Mockito.never()).save(ArgumentMatchers.any(User.class));
        }

        @Test
        @DisplayName("addFavorite saves the user with the level added to favorites")
        void addFavoriteSavesUser() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            Mockito.when(levelRepository.existsById(LEVEL_ID_1)).thenReturn(true);
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));

            userService.addFavorite(SWITCH_ID_1, LEVEL_ID_1);

            final ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            Mockito.verify(userRepository).save(userCaptor.capture());
            Assertions.assertTrue(userCaptor.getValue().getFavorites().contains(LEVEL_ID_1));
        }

        @Test
        @DisplayName("addFavorite is idempotent: adding the same level twice keeps a single entry")
        void addFavoriteIsIdempotent() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            Mockito.when(levelRepository.existsById(LEVEL_ID_1)).thenReturn(true);
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));

            userService.addFavorite(SWITCH_ID_1, LEVEL_ID_1);
            userService.addFavorite(SWITCH_ID_1, LEVEL_ID_1);

            Assertions.assertEquals(1, user.getFavorites().size());
        }

        @Test
        @DisplayName("removeFavorite throws when the user does not exist")
        void removeFavoriteThrowsWhenUserMissing() {
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.empty());

            Assertions.assertThrows(
                    java.util.NoSuchElementException.class,
                    () -> userService.removeFavorite(SWITCH_ID_1, LEVEL_ID_1)
            );
            Mockito.verify(userRepository, Mockito.never()).save(ArgumentMatchers.any(User.class));
        }

        @Test
        @DisplayName("removeFavorite saves the user with the level removed from favorites")
        void removeFavoriteSavesUser() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            user.addFavorite(LEVEL_ID_1);
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));

            userService.removeFavorite(SWITCH_ID_1, LEVEL_ID_1);

            final ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            Mockito.verify(userRepository).save(userCaptor.capture());
            Assertions.assertFalse(userCaptor.getValue().getFavorites().contains(LEVEL_ID_1));
        }

        @Test
        @DisplayName("removeFavorite is idempotent: removing a non-favorite is a no-op")
        void removeFavoriteIsIdempotent() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));

            Assertions.assertDoesNotThrow(() -> userService.removeFavorite(SWITCH_ID_1, LEVEL_ID_1));
            Assertions.assertTrue(user.getFavorites().isEmpty());
        }

        @Test
        @DisplayName("listFavorites returns an empty list when the user does not exist")
        void listFavoritesReturnsEmptyWhenUserMissing() {
            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.empty());

            final List<Level> result = userService.listFavorites(SWITCH_ID_1);

            Assertions.assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("listFavorites returns the favorited levels in most-recent-first order")
        void listFavoritesReturnsLevelsMostRecentFirst() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            user.addFavorite(LEVEL_ID_1);
            user.addFavorite(LEVEL_ID_2);
            user.addFavorite(LEVEL_ID_3);

            final Level level1 = new Level("L1", SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition());
            final Level level2 = new Level("L2", SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition());
            final Level level3 = new Level("L3", SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition());

            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));
            Mockito.when(levelRepository.findById(LEVEL_ID_1)).thenReturn(Optional.of(level1));
            Mockito.when(levelRepository.findById(LEVEL_ID_2)).thenReturn(Optional.of(level2));
            Mockito.when(levelRepository.findById(LEVEL_ID_3)).thenReturn(Optional.of(level3));

            final List<Level> result = userService.listFavorites(SWITCH_ID_1);

            Assertions.assertAll(
                    () -> Assertions.assertEquals(3, result.size()),
                    () -> Assertions.assertEquals(level3, result.get(0)),
                    () -> Assertions.assertEquals(level2, result.get(1)),
                    () -> Assertions.assertEquals(level1, result.get(2))
            );
        }

        @Test
        @DisplayName("listFavorites silently skips deleted levels")
        void listFavoritesSkipsDeletedLevels() {
            final User user = new User(SWITCH_ID_1, USERNAME);
            user.addFavorite(LEVEL_ID_1);
            user.addFavorite(LEVEL_ID_2);

            final Level level2 = new Level("L2", SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition());

            Mockito.when(userRepository.findById(SWITCH_ID_1)).thenReturn(Optional.of(user));
            Mockito.when(levelRepository.findById(LEVEL_ID_1)).thenReturn(Optional.empty());
            Mockito.when(levelRepository.findById(LEVEL_ID_2)).thenReturn(Optional.of(level2));

            final List<Level> result = userService.listFavorites(SWITCH_ID_1);

            Assertions.assertEquals(List.of(level2), result);
        }
    }
}