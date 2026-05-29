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


package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelMapperCoordinator;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/// REST controller for managing user-related endpoints. Handles OAuth2
/// authenticated user requests and provides endpoints for retrieving
/// authenticated user information, user profile data and managing favorites.
///
@RestController
public class UserController {

    /// The service used to manage user operations.
    private final UserService userService;

    /// Coordinator responsible for orchestrating external metadata for mappings
    private final LevelMapperCoordinator levelMapperCoordinator;

    /// Constructs a new UserController with the required dependencies.
    ///
    /// @param userService the service layer for user operations
    /// @param levelMapperCoordinator builds level DTOs with stats and user data
    ///
    public UserController(final UserService userService, final LevelMapperCoordinator levelMapperCoordinator) {
        this.userService = userService;
        this.levelMapperCoordinator = levelMapperCoordinator;
    }

    /// Retrieves the authenticated user's information. Called after OAuth2 login to
    /// get or create the user.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity containing the AuthenticatedUserDto
    ///
    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserDto> getAuthenticatedUser(
            final OAuth2AuthenticationToken authentication) {

        final String switchId = authentication.getPrincipal().getName();
        String username = authentication.getPrincipal().getAttribute("email");

        if (username == null) {
            username = "anonymous";
        }

        userService.getOrCreateUserAfterLogin(switchId, username);
        final Optional<AuthenticatedUserDto> dto = userService.getAuthenticatedUser(switchId);

        return ResponseEntity.of(dto);
    }

    /// Retrieves the profile information of the authenticated user.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return ResponseEntity containing the UserProfileDto
    ///
    @GetMapping("/myprofile")
    public ResponseEntity<UserProfileDto> getMyProfile(
            final OAuth2AuthenticationToken authentication) {

        final String switchId = authentication.getPrincipal().getName();
        final Optional<UserProfileDto> profile = userService.getUserProfile(switchId);

        return ResponseEntity.of(profile);
    }

    /// Returns the authenticated user's favorites as level summaries, ordered
    /// most-recent first.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return 200 OK with the list of LevelSummaryDto
    @GetMapping("/me/favorites")
    public ResponseEntity<List<LevelSummaryDto>> listFavorites(final OAuth2AuthenticationToken authentication) {
        final String switchId = authentication.getPrincipal().getName();
        final List<LevelSummaryDto> favorites = userService.listFavorites(switchId).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.of(switchId)))
                .toList();

        return ResponseEntity.ok(favorites);
    }

    /// Returns the authenticated user's liked levels as level summaries.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return 200 OK with the list of LevelSummaryDto for liked levels
    @GetMapping("/me/liked")
    public ResponseEntity<List<LevelSummaryDto>> listLiked(final OAuth2AuthenticationToken authentication) {
        final String switchId = authentication.getPrincipal().getName();
        final List<LevelSummaryDto> liked = userService.listLiked(switchId).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.of(switchId)))
                .toList();

        return ResponseEntity.ok(liked);
    }

    /// Returns the authenticated user's disliked levels as level summaries.
    ///
    /// @param authentication the OAuth2 authentication token
    /// @return 200 OK with the list of LevelSummaryDto for disliked levels
    @GetMapping("/me/disliked")
    public ResponseEntity<List<LevelSummaryDto>> listDisliked(final OAuth2AuthenticationToken authentication) {
        final String switchId = authentication.getPrincipal().getName();
        final List<LevelSummaryDto> disliked = userService.listDisliked(switchId).stream()
                .map(level -> levelMapperCoordinator.buildSummary(level, Optional.of(switchId)))
                .toList();

        return ResponseEntity.ok(disliked);
    }
}