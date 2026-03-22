package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashMap;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;

@WebMvcTest(UserController.class)
@AutoConfigureRestTestClient
@DisplayName("User Controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class UserControllerTest {

    // Mock the dependencies services
    @MockitoBean
    private UserService userService;

    @Autowired
    private RestTestClient restTestClient;

    // Test Data
    private static final String SWITCH_ID_1 = "switchId123";
    private static final String USERNAME_1 = "player1@example.com";
    private static final String SWITCH_ID_2 = "switchId456";
    private static final String USERNAME_2 = "player2@example.com";

    // Helper method to create OAuth2AuthenticationToken
    private OAuth2AuthenticationToken createOAuth2Token(String switchId, Optional<String> email) {
        HashMap<String, Object> attributes = new HashMap<>();
        attributes.put("sub", switchId);
        email.ifPresent(s -> attributes.put("email", s));
        DefaultOAuth2User principal = new DefaultOAuth2User(Collections.emptyList(), attributes, "sub");
        return new OAuth2AuthenticationToken(principal, Collections.emptyList(), "oauth2");
    }

    @Nested
    @DisplayName("GET /me")
    class GetAuthenticatedUserTests {

        @BeforeEach
        void setUp() {
            when(userService.getAuthenticatedUser(SWITCH_ID_1))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_1, USERNAME_1)));
            when(userService.getAuthenticatedUser(SWITCH_ID_2))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_2, USERNAME_2)));
        }

        @Test
        @DisplayName("should redirect to switchID page when not logged in")
        void shouldReturnUnauthenticatedUserWhenNotLoggingIn() {
            // When unauthenticated, should redirect to login
            restTestClient
                    .get()
                    .uri("/me")
                    .exchange()
                    .expectStatus()
                    .is3xxRedirection();
        }

        @Test
        @DisplayName("should return authenticated user with correct data")
        void shouldReturnAuthenticatedUser() {

            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_1, USERNAME_1);
            // Setup the security context with authenticated user
            OAuth2AuthenticationToken auth = createOAuth2Token(SWITCH_ID_1, Optional.of(USERNAME_1));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            try {
                restTestClient
                        .get()
                        .uri("/me")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

                verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_1, USERNAME_1);
                verify(userService).getAuthenticatedUser(SWITCH_ID_1);
            } finally {
                SecurityContextHolder.clearContext();
            }
        }

        @Test
        @DisplayName("should use 'anonymous' when email attribute is missing")
        void shouldUseAnonymousWhenEmailMissing() {
            when(userService.getAuthenticatedUser(SWITCH_ID_2))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_2, "anonymous")));

            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_2, "anonymous");
            // Create token without email attribute
            OAuth2AuthenticationToken auth = createOAuth2Token(SWITCH_ID_2, Optional.empty());
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            try {
                restTestClient
                        .get()
                        .uri("/me")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

                verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, "anonymous");
                verify(userService).getAuthenticatedUser(SWITCH_ID_2);

            } finally {
                SecurityContextHolder.clearContext();
            }
        }

        @Test
        @DisplayName("should return correct data for different users")
        void shouldReturnCorrectDataForDifferentUsers() {
            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_2, USERNAME_2);
            OAuth2AuthenticationToken auth = createOAuth2Token(SWITCH_ID_2, Optional.of(USERNAME_2));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            try {
                restTestClient
                        .get()
                        .uri("/me")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

                verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, USERNAME_2);
                verify(userService).getAuthenticatedUser(SWITCH_ID_2);

            } finally {
                SecurityContextHolder.clearContext();
            }
        }
    }

    @Nested
    @DisplayName("GET /myprofile")
    class GetMyProfileTests {

        @BeforeEach
        void setUp() {
            when(userService.getUserProfile(SWITCH_ID_1))
                    .thenReturn(Optional.of(new UserProfileDto(SWITCH_ID_1, USERNAME_1)));
            when(userService.getUserProfile(SWITCH_ID_2))
                    .thenReturn(Optional.of(new UserProfileDto(SWITCH_ID_2, USERNAME_2)));
        }

        @Test
        @DisplayName("should return user profile with correct data")
        void shouldReturnUserProfile() {
            var expectedUserProfileDto = new UserProfileDto(SWITCH_ID_1, USERNAME_1);
            OAuth2AuthenticationToken auth = createOAuth2Token(SWITCH_ID_1, Optional.of(USERNAME_1));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            try {
                restTestClient
                        .get()
                        .uri("/myprofile")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(UserProfileDto.class).isEqualTo(expectedUserProfileDto);

                verify(userService).getUserProfile(SWITCH_ID_1);
            } finally {
                SecurityContextHolder.clearContext();
            }
        }

        @Test
        @DisplayName("should return correct profile")
        void shouldReturnCorrectProfile() {
            var expectedUserProfileDto = new UserProfileDto(SWITCH_ID_2, USERNAME_2);
            OAuth2AuthenticationToken auth = createOAuth2Token(SWITCH_ID_2, Optional.of(USERNAME_2));
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            try {
                restTestClient
                        .get()
                        .uri("/myprofile")
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(UserProfileDto.class).isEqualTo(expectedUserProfileDto);

                verify(userService).getUserProfile(SWITCH_ID_2);
            } finally {
                SecurityContextHolder.clearContext();
            }
        }
    }
}


