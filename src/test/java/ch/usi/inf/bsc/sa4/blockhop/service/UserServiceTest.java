package ch.usi.inf.bsc.sa4.blockhop.service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

/**
 * Tests for the UserService class.
 */
@DisplayName("In the UserService class")
class UserServiceTest {

    /**
     * The UserService to test.
     */
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);

    /**
     * The AttemptRepository to mock.
     */
    private final AttemptRepository attemptRepository = Mockito.mock(AttemptRepository.class);

    /**
     * The LevelRepository to mock.
     */
    private final LevelRepository levelRepository = Mockito.mock(LevelRepository.class);

    /**
     * The UserService to test.
     */
    private final UserService userService = new UserService(userRepository, attemptRepository, levelRepository);

    /**
     * Test class for getOrCreateUserAfterLogin(String switchId, String username).
     */
    @Nested
    @DisplayName("getOrCreateUserAfterLogin")
    class GetOrCreateUserAfterLoginTests {

        @Test
        @DisplayName("returns the existing user when the user is already in the database")
        void returnsExistingUserWhenUserExists() {
            final User existingUser = new User("switch-123", "loris");
            Mockito.when(userRepository.findById("switch-123")).thenReturn(Optional.of(existingUser));

            final User result = userService.getOrCreateUserAfterLogin("switch-123", "loris");

            Assertions.assertEquals(existingUser, result);
            Mockito.verify(userRepository).findById("switch-123");
            Mockito.verify(userRepository, Mockito.never()).save(ArgumentMatchers.any(User.class));
        }

        @Test
        @DisplayName("creates and saves a new user when the user does not exist")
        void createsAndSavesNewUserWhenUserDoesNotExist() {
            Mockito.when(userRepository.findById("switch-456")).thenReturn(Optional.empty());

            final User savedUser = new User("switch-456", "jk67");
            Mockito.when(userRepository.save(ArgumentMatchers.any(User.class))).thenReturn(savedUser);

            final User result = userService.getOrCreateUserAfterLogin("switch-456", "jk67");

            Assertions.assertAll(
                () -> Assertions.assertEquals("switch-456", result.getSwitchId()),
                () -> Assertions.assertEquals("jk67", result.getUsername()),
                
                () -> {
                    ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
                    Mockito.verify(userRepository).save(userCaptor.capture());
        
                    final User capturedUser = userCaptor.getValue();
                    Assertions.assertEquals("switch-456", capturedUser.getSwitchId());
                    Assertions.assertEquals("jk67", capturedUser.getUsername());
                }
            );

        }
    }

    /**
     * Test class for getUserProfile(String switchId).
     */
    @Nested
    @DisplayName("getUserProfile")
    class GetUserProfileTests {


        @Test
        @DisplayName("returns the user profile when the user exists")
        void returnsUserProfileWhenUserExists() {
            final User user = new User("switch-789", "lmaooo");
            Mockito.when(userRepository.findById("switch-789")).thenReturn(Optional.of(user));

            final UserProfileDto result = userService.getUserProfile("switch-789").get();

            Assertions.assertAll(
                () -> Assertions.assertEquals("switch-789", result.getSwitchId()),
                () -> Assertions.assertEquals("lmaooo", result.getUsername())
            );
            Mockito.verify(userRepository).findById("switch-789");
        }

        @Test
        @DisplayName("return empty Optional when the user does not exist")
        void returnsEmptyOptionalWhenUserDoesNotExist() {
            Mockito.when(userRepository.findById("missing-user")).thenReturn(Optional.empty());

            Assertions.assertEquals(Optional.empty(), userService.getUserProfile("missing-user"));
            Mockito.verify(userRepository).findById("missing-user");
        }
    }

    /**
     * Test class for getAuthenticatedUser(String switchId).
     */
    @Nested
    @DisplayName("getAuthenticatedUser")
    class GetAuthenticatedUserTests {

        @Test
        @DisplayName("returns the authenticated user dto when the user exists")
        void returnsAuthenticatedUserDtoWhenUserExists() {
            final User user = new User("switch-999", "alboda");
            Mockito.when(userRepository.findById("switch-999")).thenReturn(Optional.of(user));

            final AuthenticatedUserDto result = userService.getAuthenticatedUser("switch-999").get();

            Assertions.assertAll(
                () -> Assertions.assertEquals("switch-999", result.getSwitchId()),
                () -> Assertions.assertEquals("alboda", result.getUsername())
            );
            Mockito.verify(userRepository).findById("switch-999");
        }

        @Test
        @DisplayName("return empty Optional when the authenticated user does not exist")
        void returnsEmptyOptionalWhenAuthenticatedUserDoesNotExist() {
            Mockito.when(userRepository.findById("unknown-user")).thenReturn(Optional.empty());

            Assertions.assertEquals(Optional.empty(), userService.getAuthenticatedUser("unknown-user"));
            Mockito.verify(userRepository).findById("unknown-user");
        }
    }
}