package ch.usi.inf.bsc.sa4.blockhop.service;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AttemptRepository attemptRepository;

    public UserService(UserRepository userRepository, AttemptRepository attemptRepository) {
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
    }

    /// Retrieves the authenticated user or creates a new user if it does not exist yet.
    ///
    /// @spec.requires switchId and username must not be null
    /// @spec.modifies the database if a new user is created
    /// @spec.effects retrieves an existing user by switchId or creates a new user if not found
    /// @param switchId the Switch authentication ID of the user
    /// @param username the username of the user
    /// @return the user object
    ///
    public User getOrCreateUserAfterLogin(String switchId, String username) {
        Optional<User> userOptional = userRepository.findById(switchId);

        if (userOptional.isPresent()) {
            return userOptional.get();
        }

        User newUser = new User(switchId, username);
        return userRepository.save(newUser);
    }

    /// Returns the profile information of the authenticated user.
    ///
    /// @spec.requires user must exist in the database
    /// @spec.modifies nothing
    /// @spec.effects retrieves and returns the profile information of the user
    /// @param switchId the Switch authentication ID of the user
    /// @return an optional UserProfileDto containing the user's profile information
    ///         empty option if user is not found
    ///
    public Optional<UserProfileDto> getUserProfile(String switchId) {
        Optional<User> userOptional = userRepository.findById(switchId);
        
        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new UserProfileDto(switchId, userOptional.get().getUsername()));
    }


    /// Returns the profile information of the authenticated user.
    ///
    /// @spec.requires user must exist in the database
    /// @spec.modifies nothing
    /// @spec.effects retrieves and returns the profile information of the user
    /// @param switchId the Switch authentication ID of the user
    /// @return an optional UserProfileDto containing the user's profile information
    ///         empty option if user is not found
    ///
    /// Returns gameplay statistics for the given user.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects computes and returns the number of distinct levels played and completed
    /// @param switchId the Switch authentication ID of the user
    /// @return a UserStatsDto containing levelsPlayed and levelsCompleted
    ///
    public UserStatsDto getUserStats(String switchId) {
        int levelsPlayed = attemptRepository.countDistinctLevelsByUserId(switchId).orElse(0);
        int levelsCompleted = attemptRepository.countDistinctLevelsByUserIdAndCompletedTrue(switchId).orElse(0);

        return new UserStatsDto(switchId, levelsPlayed, levelsCompleted);
    }

    public Optional<AuthenticatedUserDto> getAuthenticatedUser(String switchId) {
        Optional<User> userOptional = userRepository.findById(switchId);
        
        if (userOptional.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new AuthenticatedUserDto(switchId, userOptional.get().getUsername()));
    }
}