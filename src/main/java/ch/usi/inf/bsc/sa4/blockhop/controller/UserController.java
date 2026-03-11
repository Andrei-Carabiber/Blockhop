package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUserDto> getAuthenticatedUser(OAuth2AuthenticationToken authentication) {

        String switchId = authentication.getPrincipal().getName();
        String username = authentication.getPrincipal().getAttribute("email");

        if (username == null) {
            username = "anonymous";
        }

        /// ensure user exists
        userService.getOrCreateUserAfterLogin(switchId, username);
        AuthenticatedUserDto dto = userService.getAuthenticatedUser(switchId);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/myprofile")
    public ResponseEntity<UserProfileDto> getMyProfile(OAuth2AuthenticationToken authentication) {

        String switchId = authentication.getPrincipal().getName();
        UserProfileDto profile = userService.getUserProfile(switchId);

        return ResponseEntity.ok(profile);
    }
}