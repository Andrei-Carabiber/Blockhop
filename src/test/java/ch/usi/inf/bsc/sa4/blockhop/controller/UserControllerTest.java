package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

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

        @WithMockUser(username = SWITCH_ID_1)
        @Test
        @DisplayName("should return authenticated user with correct data")
        void shouldReturnAuthenticatedUser() {
            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_1, USERNAME_1);

            restTestClient
                    .get()
                    .uri("/me")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_1, USERNAME_1);
            verify(userService).getAuthenticatedUser(SWITCH_ID_1);
        }

        @WithMockUser(username = SWITCH_ID_2)
        @Test
        @DisplayName("should use 'anonymous' when email attribute is missing")
        void shouldUseAnonymousWhenEmailMissing() {
            when(userService.getAuthenticatedUser(SWITCH_ID_2))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_2, "anonymous")));

            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_2, "anonymous");
            
            restTestClient
                    .get()
                    .uri("/me")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, "anonymous");
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
        }

        @WithMockUser(username = SWITCH_ID_2)
        @Test
        @DisplayName("should return correct data for different users")
        void shouldReturnCorrectDataForDifferentUsers() {
            var expectedAuthenticatedUserDto = new AuthenticatedUserDto(SWITCH_ID_2, USERNAME_2);

            restTestClient
                    .get()
                    .uri("/me")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(AuthenticatedUserDto.class).isEqualTo(expectedAuthenticatedUserDto);

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, USERNAME_2);
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
        }
    }

    @WithMockUser(username = SWITCH_ID_1)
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

        @WithMockUser(username = SWITCH_ID_1)
        @Test
        @DisplayName("should return user profile with correct data")
        void shouldReturnUserProfile() {
            var expectedUserProfileDto = new UserProfileDto(SWITCH_ID_1, USERNAME_1);

            restTestClient
                    .get()
                    .uri("/myprofile")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(UserProfileDto.class).isEqualTo(expectedUserProfileDto);

            verify(userService).getUserProfile(SWITCH_ID_1);
        }

        @WithMockUser(username = SWITCH_ID_2)
        @Test
        @DisplayName("should return correct profile for different users")
        void shouldReturnCorrectProfileForDifferentUsers() {
            var expectedUserProfileDto = new UserProfileDto(SWITCH_ID_2, USERNAME_2);

            restTestClient
                    .get()
                    .uri("/myprofile")
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody(UserProfileDto.class).isEqualTo(expectedUserProfileDto);

            verify(userService).getUserProfile(SWITCH_ID_2);
        }
    }
}


