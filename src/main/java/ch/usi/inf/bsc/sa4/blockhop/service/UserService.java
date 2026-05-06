package ch.usi.inf.bsc.sa4.blockhop.service;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;

/// Service for managing and manipulating users
/// provides functionalities to add and retrieve users
/// @author  Matteo Garzon
///
@Service
public class UserService {

    /// repository for operations on users
    private final UserRepository userRepository;
    /// repository for operations on attempts
    private final AttemptRepository attemptRepository;
    /// repository for operations on level
    private final LevelRepository levelRepository;


    /// Constructs an UserService with the required dependencies.
    ///
    /// @param userRepository the repository for user data
    /// @param attemptRepository the repository for attempt data
    /// @param levelRepository the repository for level data
    public UserService(final UserRepository userRepository, final AttemptRepository attemptRepository, final LevelRepository levelRepository) {
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
        this.levelRepository = levelRepository;
    }

    /// Retrieves the authenticated user or creates a new user if it does not exist yet.
    ///
    /// @spec.requires switchId and username must not be null
    /// @spec.modifies the database if a new user is created
    /// @spec.effects retrieves existing user by switchId or creates new user
    /// @param switchId the Switch authentication ID of the user
    /// @param username the username of the user
    /// @return the user object
    ///
    public User getOrCreateUserAfterLogin(final String switchId, final String username) {
        final Optional<User> userOptional = userRepository.findById(switchId);

        final User newUser = new User(switchId, username);
        return userOptional.orElseGet(() -> userRepository.save(newUser));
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
    public Optional<UserProfileDto> getUserProfile(final String switchId) {
        final Optional<User> userOptional = userRepository.findById(switchId);

        return userOptional.map(user -> new UserProfileDto(switchId, user.getUsername()));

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
    /// @spec.effects computes and returns the number of distinct levels played
    ///               and completed
    /// @param switchId the Switch authentication ID of the user
    /// @return a UserStatsDto containing levelsPlayed and levelsCompleted
    ///
    public UserStatsDto getUserStats(final String switchId) {
        final List<String> publishedIds = levelRepository.findAllByPublishedTrue()
                .stream().map(Level::getId).collect(Collectors.toList());
        final int levelsPlayed = attemptRepository.countDistinctLevelsByUserIdAndLevelIdIn(switchId, publishedIds).orElse(0);
        final int levelsCompleted = attemptRepository.countDistinctLevelsByUserIdAndCompletedTrueAndLevelIdIn(switchId, publishedIds).orElse(0);

        return new UserStatsDto(switchId, levelsPlayed, levelsCompleted);
    }

    /// Returns the authenticated user.
    ///
    /// @spec.requires user must exist in the database
    /// @spec.modifies nothing
    /// @spec.effects retrieves and returns the user
    /// @param switchId the Switch authentication ID of the user
    /// @return an optional UserProfileDto containing the user's profile information
    ///         empty option if user is not found
    ///
    /// Returns gameplay statistics for the given user.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects computes and returns the number of distinct levels played
    ///               and completed
    /// @param switchId the Switch authentication ID of the user
    /// @return a AuthenticatedUserDto containing switchID and username
    public Optional<AuthenticatedUserDto> getAuthenticatedUser(final String switchId) {
        final Optional<User> userOptional = userRepository.findById(switchId);

        return userOptional.map(user -> new AuthenticatedUserDto(switchId, user.getUsername()));

    }

    /// Adds a level to the favorites of the given user.
    ///
    /// @spec.requires switchId and levelId must not be null
    /// @spec.modifies the user document in the database
    /// @spec.effects adds levelId to the user's favorites list at the front
    ///               (most-recent-first); idempotent if already present
    /// @param switchId the SWITCH authentication ID of the user
    /// @param levelId  the ID of the level to add to favorites
    /// @throws java.util.NoSuchElementException if the user does not exist
    /// @throws java.util.NoSuchElementException if the level does not exist
    public void addFavorite(final String switchId, final String levelId) {
        if (!levelRepository.existsById(levelId)) {
            throw new java.util.NoSuchElementException("Level not found: " + levelId);
        }
        final User user = userRepository.findById(switchId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found: " + switchId));
        user.addFavorite(levelId);
        userRepository.save(user);
    }

    /// Removes a level from the favorites of the given user.
    ///
    /// @spec.requires switchId and levelId must not be null
    /// @spec.modifies the user document in the database
    /// @spec.effects removes levelId from the user's favorites list;
    ///               idempotent if not present
    /// @param switchId the SWITCH authentication ID of the user
    /// @param levelId  the ID of the level to remove from favorites
    /// @throws java.util.NoSuchElementException if the user does not exist
    public void removeFavorite(final String switchId, final String levelId) {
        final User user = userRepository.findById(switchId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found: " + switchId));
        user.removeFavorite(levelId);
        userRepository.save(user);
    }

    /// Returns the list of levels favorited by the given user, most-recent first.
    /// Levels that have been deleted are silently skipped.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects returns the favorite levels of the user, most-recent first;
    ///               returns an empty list if the user has no favorites or
    ///               does not exist
    /// @param switchId the SWITCH authentication ID of the user
    /// @return the list of favorite Level entities, most-recent first
    public List<Level> listFavorites(final String switchId) {
        return userRepository.findById(switchId)
                .map(user -> user.getFavorites().stream()
                        .map(levelRepository::findById)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .collect(Collectors.toList()))
                .orElseGet(List::of);
    }
}