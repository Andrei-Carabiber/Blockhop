package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserStatsDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

 /// REST controller for managing user-related endpoints.
 /// 
 /// This controller handles OAuth2 authenticated user requests and provides endpoints
 /// for retrieving authenticated user information and user profile data. It integrates
 /// with the OAuth2 authentication mechanism to extract user details from the authentication token.
 /// 
@RestController
public class UserController {

    private final UserService userService;

     /// Constructor for UserController.
     /// 
     /// @param userService the service layer for user operations
     /// 
    public UserController(UserService userService) {
        this.userService = userService;
    }

     /// Retrieves the authenticated user's information.
     /// 
     /// This endpoint is called after OAuth2 login to get or create the user and return
     /// their authenticated user data. The switchId is extracted from the OAuth2 principal's name,
     /// and the username (email) is extracted from the OAuth2 principal's attributes.
     /// If the email attribute is missing, it defaults to "anonymous".
     /// 
     /// The endpoint ensures the user exists in the database by calling getOrCreateUserAfterLogin.
     /// 
     /// @param authentication the OAuth2 authentication token containing user principal information
     /// @return ResponseEntity containing the AuthenticatedUserDto with switchId and username
     /// 
    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserDto> getAuthenticatedUser(OAuth2AuthenticationToken authentication) {

        String switchId = authentication.getPrincipal().getName();
        String username = authentication.getPrincipal().getAttribute("email");

        if (username == null) {
            username = "anonymous";
        }

        /// ensure user exists
        userService.getOrCreateUserAfterLogin(switchId, username);
        Optional<AuthenticatedUserDto> dto = userService.getAuthenticatedUser(switchId);

        return ResponseEntity.of(dto);
    }

     /// Retrieves the profile information of the authenticated user.
     /// 
     /// This endpoint returns detailed profile information for the authenticated user.
     /// The switchId is extracted from the OAuth2 principal's name and used to fetch
     /// the user's profile from the database.
     /// 
     /// @param authentication the OAuth2 authentication token containing user principal information
     /// @return ResponseEntity containing the UserProfileDto with user's profile details
     /// 
    @GetMapping("/myprofile")
    public ResponseEntity<UserProfileDto> getMyProfile(OAuth2AuthenticationToken authentication) {

        String switchId = authentication.getPrincipal().getName();
        Optional<UserProfileDto> profile = userService.getUserProfile(switchId);

        return ResponseEntity.of(profile);
    }

     /// Retrieves gameplay statistics for the authenticated user.
     ///
     /// This endpoint returns the number of distinct levels the user has played
     /// and the number of distinct levels the user has completed.
     ///
     /// @param authentication the OAuth2 authentication token containing user principal information
     /// @return ResponseEntity containing the UserStatsDto with levelsPlayed and levelsCompleted
     ///
    @GetMapping("/stats/me")
    public ResponseEntity<UserStatsDto> getUserStats(OAuth2AuthenticationToken authentication) {

        String switchId = authentication.getPrincipal().getName();
        UserStatsDto stats = userService.getUserStats(switchId);

        return ResponseEntity.ok(stats);
    }
}