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


package ch.usi.inf.bsc.sa4.blockhop.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.User;
import ch.usi.inf.bsc.sa4.blockhop.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelReactionRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.LevelRepository;
import ch.usi.inf.bsc.sa4.blockhop.repository.UserRepository;

/// Service for managing and manipulating users provides functionalities to add
/// and retrieve users
/// 
/// @author Matteo Garzon
///
@Service
public class UserService {

    /// repository for operations on users
    private final UserRepository userRepository;
    /// repository for operations on attempts
    private final AttemptRepository attemptRepository;
    /// repository for operations on level
    private final LevelRepository levelRepository;
    /// repository for operations on level reactions
    private final LevelReactionRepository levelReactionRepository;

    /// Constructs an UserService with the required dependencies.
    ///
    /// @param userRepository            the repository for user data
    /// @param attemptRepository         the repository for attempt data
    /// @param levelRepository           the repository for level data
    /// @param levelReactionRepository   the repository for level reaction data
    public UserService(final UserRepository userRepository, final AttemptRepository attemptRepository,
            final LevelRepository levelRepository, final LevelReactionRepository levelReactionRepository) {
        this.userRepository = userRepository;
        this.attemptRepository = attemptRepository;
        this.levelRepository = levelRepository;
        this.levelReactionRepository = levelReactionRepository;
    }

    /// Retrieves the authenticated user or creates a new user if it does not exist
    /// yet.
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
    /// @return an optional UserProfileDto containing the user's profile information,
    ///         empty if the user is not found
    ///
    public Optional<UserProfileDto> getUserProfile(final String switchId) {
        final Optional<User> userOptional = userRepository.findById(switchId);

        return userOptional.map(user -> new UserProfileDto(switchId, user.getUsername()));

    }

    /// Returns gameplay statistics for the given user.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects computes and returns the number of distinct levels played and
    ///               completed
    /// @param switchId the Switch authentication ID of the user
    /// @return a UserStatsDto containing levelsPlayed and levelsCompleted
    ///
    public UserStatsDto getUserStats(final String switchId) {
        final List<String> publishedIds = levelRepository.findAllByPublishedTrue()
                .stream().map(Level::getId).collect(Collectors.toList());
        final int levelsPlayed = attemptRepository.countDistinctLevelsByUserIdAndLevelIdIn(switchId, publishedIds)
                .orElse(0);
        final int levelsCompleted = attemptRepository
                .countDistinctLevelsByUserIdAndCompletedTrueAndLevelIdIn(switchId, publishedIds).orElse(0);

        return new UserStatsDto(switchId, levelsPlayed, levelsCompleted);
    }

    /// Returns the authenticated user.
    ///
    /// @spec.requires user must exist in the database
    /// @spec.modifies nothing
    /// @spec.effects retrieves and returns the authenticated user
    /// @param switchId the Switch authentication ID of the user
    /// @return an optional AuthenticatedUserDto containing switchId and username,
    ///         empty if the user is not found
    ///
    public Optional<AuthenticatedUserDto> getAuthenticatedUser(final String switchId) {
        final Optional<User> userOptional = userRepository.findById(switchId);

        return userOptional.map(user -> new AuthenticatedUserDto(switchId, user.getUsername()));

    }

    /// Returns the list of levels favorited by the given user, most-recent first.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects returns the favorite levels of the user, most-recent first;
    ///               returns an empty list if the user has no favorites or does not
    ///               exist
    /// @param switchId the SWITCH authentication ID of the user
    /// @return the list of favorite Level entities, most-recent first
    public List<Level> listFavorites(final String switchId) {
        return levelReactionRepository.findAllByUserIdAndType(switchId, ReactionType.FAVORITE)
                .stream()
                .map(LevelReaction::getLevelId)
                .map(levelRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(Level::isPublished)
                .toList();
    }

    /// Returns the list of levels liked by the given user, most-recent first.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects returns the liked levels of the user, most-recent first;
    ///               returns an empty list if the user has no liked levels or does
    ///               not exist
    /// @param switchId the SWITCH authentication ID of the user
    /// @return the list of liked Level entities, most-recent first
    public List<Level> listLiked(final String switchId) {
        return levelReactionRepository.findAllByUserIdAndType(switchId, ReactionType.LIKE)
                .stream()
                .map(LevelReaction::getLevelId)
                .map(levelRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(Level::isPublished)
                .toList();
    }

    /// Returns the list of levels disliked by the given user, most-recent first.
    ///
    /// @spec.requires switchId must not be null
    /// @spec.modifies nothing
    /// @spec.effects returns the disliked levels of the user, most-recent first;
    ///               returns an empty list if the user has no disliked levels or
    ///               does not exist
    /// @param switchId the SWITCH authentication ID of the user
    /// @return the list of disliked Level entities, most-recent first
    public List<Level> listDisliked(final String switchId) {
        return levelReactionRepository.findAllByUserIdAndType(switchId, ReactionType.DISLIKE)
                .stream()
                .map(LevelReaction::getLevelId)
                .map(levelRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(Level::isPublished)
                .toList();
    }
}