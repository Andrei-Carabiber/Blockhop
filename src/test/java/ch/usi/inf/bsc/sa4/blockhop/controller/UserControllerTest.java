package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@DisplayName("User Controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class UserControllerTest {

    @MockitoBean
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    private static final String SWITCH_ID_1 = "tommygel123";
    private static final String USERNAME_1 = "67lol@lmao.com";
    private static final String SWITCH_ID_2 = "alboda111";
    private static final String USERNAME_2 = "emailofsomebody@lol.com";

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
            mockMvc.perform(get("/me"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("should return authenticated user with correct data")
        void shouldReturnAuthenticatedUser() throws Exception {
            mockMvc.perform(get("/me")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put("sub", SWITCH_ID_1);
                                attrs.put("email", USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "tommygel123",
                          "username": "67lol@lmao.com"
                        }
                        """));

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_1, USERNAME_1);
            verify(userService).getAuthenticatedUser(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should use 'anonymous' when email attribute is missing")
        void shouldUseAnonymousWhenEmailMissing() throws Exception {
            when(userService.getAuthenticatedUser(SWITCH_ID_2))
                    .thenReturn(Optional.of(new AuthenticatedUserDto(SWITCH_ID_2, "anonymous")));

            mockMvc.perform(get("/me")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put("sub", SWITCH_ID_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "alboda111",
                          "username": "anonymous"
                        }
                        """));

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, "anonymous");
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
        }

        @Test
        @DisplayName("should return correct data for different users")
        void shouldReturnCorrectDataForDifferentUsers() throws Exception {
            mockMvc.perform(get("/me")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put("sub", SWITCH_ID_2);
                                attrs.put("email", USERNAME_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "alboda111",
                          "username": "emailofsomebody@lol.com"
                        }
                        """));

            verify(userService).getOrCreateUserAfterLogin(SWITCH_ID_2, USERNAME_2);
            verify(userService).getAuthenticatedUser(SWITCH_ID_2);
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
        void shouldReturnUserProfile() throws Exception {
            mockMvc.perform(get("/myprofile")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put("sub", SWITCH_ID_1);
                                attrs.put("email", USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "tommygel123",
                          "username": "player1@example.com"
                        }
                        """));

            verify(userService).getUserProfile(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return correct profile for different users")
        void shouldReturnCorrectProfileForDifferentUsers() throws Exception {
            mockMvc.perform(get("/myprofile")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put("sub", SWITCH_ID_2);
                                attrs.put("email", USERNAME_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "alboda111",
                          "username": "emailofsomebody@lol.com"
                        }
                        """));

            verify(userService).getUserProfile(SWITCH_ID_2);
        }
    }
}