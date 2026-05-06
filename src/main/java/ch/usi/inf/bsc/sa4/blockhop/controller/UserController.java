package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

///
/// REST controller for managing user-related endpoints.
/// Handles OAuth2 authenticated user requests and provides
/// endpoints for retrieving authenticated user information,
/// user profile data and managing favorites.
///
@RestController
public class UserController {

    /// The service used to manage user operations.
    private final UserService userService;

    /// The mapper used to convert Level entities to DTOs.
    private final LevelMapper levelMapper;

    ///
    /// Constructs a new UserController with the required dependencies.
    ///
    /// @param userService  the service layer for user operations
    /// @param levelMapper  the mapper used for level DTO conversion
    ///
    public UserController(final UserService userService, final LevelMapper levelMapper) {
        this.userService = userService;
        this.levelMapper = levelMapper;
    }

    ///
    /// Retrieves the authenticated user's information.
    /// Called after OAuth2 login to get or create the user.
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

    ///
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

    /// Adds a level to the authenticated user's favorites.
    ///
    /// @spec.requires authentication must not be null, levelId must not be blank
    /// @spec.modifies the user's favorites list in the database
    /// @spec.effects adds the level to favorites if not already present (idempotent)
    /// @param authentication the OAuth2 authentication token
    /// @param levelId the ID of the level to favorite
    /// @return 200 OK if successful, 404 if level not found
    @PostMapping("/me/favorites/{levelId}")
    public ResponseEntity<Void> addFavorite(
            final OAuth2AuthenticationToken authentication,
            @PathVariable final String levelId) {
        final String switchId = authentication.getPrincipal().getName();
        userService.addFavorite(switchId, levelId);
        return ResponseEntity.ok().build();
    }

    /// Removes a level from the authenticated user's favorites.
    ///
    /// @spec.requires authentication must not be null, levelId must not be blank
    /// @spec.modifies the user's favorites list in the database
    /// @spec.effects removes the level from favorites if present (idempotent)
    /// @param authentication the OAuth2 authentication token
    /// @param levelId the ID of the level to unfavorite
    /// @return 200 OK if successful
    @DeleteMapping("/me/favorites/{levelId}")
    public ResponseEntity<Void> removeFavorite(
            final OAuth2AuthenticationToken authentication,
            @PathVariable final String levelId) {
        final String switchId = authentication.getPrincipal().getName();
        userService.removeFavorite(switchId, levelId);
        return ResponseEntity.ok().build();
    }

    /// Returns the authenticated user's favorites as level summaries,
    /// ordered most-recent first.
    ///
    /// @spec.requires authentication must not be null
    /// @spec.modifies nothing
    /// @spec.effects returns the list of favorited levels as summaries with
    ///               isFavorited set to true
    /// @param authentication the OAuth2 authentication token
    /// @return 200 OK with the list of LevelSummaryDto
    @GetMapping("/me/favorites")
    public ResponseEntity<List<LevelSummaryDto>> listFavorites(
            final OAuth2AuthenticationToken authentication) {
        final String switchId = authentication.getPrincipal().getName();
        final Optional<String> currentUserId = Optional.of(switchId);

        final List<LevelSummaryDto> favorites = userService.listFavorites(switchId).stream()
                .map(level -> levelMapper.toSummary(level, currentUserId))
                .collect(Collectors.toList());

        return ResponseEntity.ok(favorites);
    }
}