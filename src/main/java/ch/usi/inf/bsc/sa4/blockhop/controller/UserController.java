package ch.usi.inf.bsc.sa4.blockhop.controller;

import ch.usi.inf.bsc.sa4.blockhop.model.User;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    @GetMapping("/me")
    public ResponseEntity<User> index(OAuth2AuthenticationToken authentication) {

        String switchId = authentication
                .getPrincipal()
                .getName();

        String username = authentication
                .getPrincipal()
                .getAttribute("email");

        if (username == null) {
            username = "anonymous";
        }

        return ResponseEntity.ok(new User(switchId, username));
    }
}