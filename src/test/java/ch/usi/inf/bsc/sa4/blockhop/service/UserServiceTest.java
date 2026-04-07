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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final AttemptRepository attemptRepository = mock(AttemptRepository.class);
    private final LevelRepository levelRepository = mock(LevelRepository.class);
    private final UserService userService = new UserService(userRepository, attemptRepository, levelRepository);

    @Nested
    @DisplayName("getOrCreateUserAfterLogin")
    class GetOrCreateUserAfterLoginTests {

        @Test
        @DisplayName("returns the existing user when the user is already in the database")
        void returnsExistingUserWhenUserExists() {
            User existingUser = new User("switch-123", "loris");
            when(userRepository.findById("switch-123")).thenReturn(Optional.of(existingUser));

            User result = userService.getOrCreateUserAfterLogin("switch-123", "loris");

            assertEquals(existingUser, result);
            verify(userRepository).findById("switch-123");
            verify(userRepository, never()).save(any(User.class));
        }

        @Test
        @DisplayName("creates and saves a new user when the user does not exist")
        void createsAndSavesNewUserWhenUserDoesNotExist() {
            when(userRepository.findById("switch-456")).thenReturn(Optional.empty());

            User savedUser = new User("switch-456", "jk67");
            when(userRepository.save(any(User.class))).thenReturn(savedUser);

            User result = userService.getOrCreateUserAfterLogin("switch-456", "jk67");

            assertEquals("switch-456", result.getSwitchId());
            assertEquals("jk67", result.getUsername());

            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(userCaptor.capture());

            User capturedUser = userCaptor.getValue();
            assertEquals("switch-456", capturedUser.getSwitchId());
            assertEquals("jk67", capturedUser.getUsername());
        }
    }

    @Nested
    @DisplayName("getUserProfile")
    class GetUserProfileTests {

        @Test
        @DisplayName("returns the user profile when the user exists")
        void returnsUserProfileWhenUserExists() {
            User user = new User("switch-789", "lmaooo");
            when(userRepository.findById("switch-789")).thenReturn(Optional.of(user));

            UserProfileDto result = userService.getUserProfile("switch-789").get();

            assertEquals("switch-789", result.getSwitchId());
            assertEquals("lmaooo", result.getUsername());
            verify(userRepository).findById("switch-789");
        }

        @Test
        @DisplayName("return empty Optional when the user does not exist")
        void returnsEmptyOptionalWhenUserDoesNotExist() {
            when(userRepository.findById("missing-user")).thenReturn(Optional.empty());

            assertEquals(Optional.empty(), userService.getUserProfile("missing-user"));
            verify(userRepository).findById("missing-user");
        }
    }

    @Nested
    @DisplayName("getAuthenticatedUser")
    class GetAuthenticatedUserTests {

        @Test
        @DisplayName("returns the authenticated user dto when the user exists")
        void returnsAuthenticatedUserDtoWhenUserExists() {
            User user = new User("switch-999", "alboda");
            when(userRepository.findById("switch-999")).thenReturn(Optional.of(user));

            AuthenticatedUserDto result = userService.getAuthenticatedUser("switch-999").get();

            assertEquals("switch-999", result.getSwitchId());
            assertEquals("alboda", result.getUsername());
            verify(userRepository).findById("switch-999");
        }

        @Test
        @DisplayName("return empty Optional when the authenticated user does not exist")
        void returnsEmptyOptionalWhenAuthenticatedUserDoesNotExist() {
            when(userRepository.findById("unknown-user")).thenReturn(Optional.empty());

            assertEquals(Optional.empty(), userService.getAuthenticatedUser("unknown-user"));
            verify(userRepository).findById("unknown-user");
        }
    }
}