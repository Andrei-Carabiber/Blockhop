package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

/// This class verifies authentication logic and user profile retrieval endpoints.
@WebMvcTest(UserController.class)
@DisplayName("User Controller")
@Import({SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class})
public class UserControllerTest {

    /// Mocked user service to handle business logic during controller tests.
    @MockitoBean
    private UserService userService;

    /// RestTestClient instance used to perform HTTP requests and verify responses.
    @Autowired
    private RestTestClient restTestClient;

    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// Constant for the first test user's Switch ID.
    private static final String SWITCH_ID_1 = "tommygel123";

    /// Constant for the first test user's email.
    private static final String USERNAME_1 = "67lol@lmao.com";

    /// Constant for the second test user's Switch ID.
    private static final String SWITCH_ID_2 = "alboda111";

    /// Constant for the second test user's email.
    private static final String USERNAME_2 = "emailofsomebody@lol.com";

    /// Endpoint for the current authenticated user.
    private static final String ME = "/me";

    /// Tests for the GET /me endpoint.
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
        void shouldReturnUnauthenticatedUserWhenNotLoggingIn() throws Exception {
            restTestClient.get().uri(ME)
                    .exchange()
                    .expectStatus().isUnauthorized();
        }

        @Test
        @DisplayName("should return authenticated user with correct data")
        void shouldReturnAuthenticatedUser() throws Exception {
            authenticatedClients.authenticatedClient(SWITCH_ID_1, USERNAME_1)
                    .get().uri(ME)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("""
                        {
                          "switchId": "tommygel123",
                          "username": "67lol@lmao.com"
                        }
                        """);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_1, USERNAME_1);
            verify(userService).getAuthenticatedUser(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should use 'anonymous' when email attribute is missing")
        void shouldUseAnonymousWhenEmailMissing() throws Exception {
            when(userService.getAuthenticatedUser(SWITCH_ID_2))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_2, "anonymous")));

            authenticatedClients.authenticatedClient(SWITCH_ID_2)
                    .get().uri(ME)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("""
                        {
                          "switchId": "alboda111",
                          "username": "anonymous"
                        }
                        """);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, "anonymous");
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
        }

        @Test
        @DisplayName("should return correct data for different users")
        void shouldReturnCorrectDataForDifferentUsers() throws Exception {
            authenticatedClients.authenticatedClient(SWITCH_ID_2, USERNAME_2)
                    .get().uri(ME)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("""
                        {
                          "switchId": "alboda111",
                          "username": "emailofsomebody@lol.com"
                        }
                        """);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, USERNAME_2);
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
        }
    }

    /// Tests for the GET /myprofile endpoint.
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
        void shouldReturnUserProfile() throws Exception {
            authenticatedClients.authenticatedClient(SWITCH_ID_1, USERNAME_1)
                    .get().uri("/myprofile")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("""
                        {
                          "switchId": "tommygel123",
                          "username": "67lol@lmao.com"
                        }
                        """);

            verify(userService).getUserProfile(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return correct profile for different users")
        void shouldReturnCorrectProfileForDifferentUsers() throws Exception {
            authenticatedClients.authenticatedClient(SWITCH_ID_2, USERNAME_2)
                    .get().uri("/myprofile")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .json("""
                        {
                          "switchId": "alboda111",
                          "username": "emailofsomebody@lol.com"
                        }
                        """);

            verify(userService).getUserProfile(SWITCH_ID_2);
        }
    }
}
