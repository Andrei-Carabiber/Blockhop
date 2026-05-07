package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


import java.util.Optional;
import java.util.List;
import java.util.NoSuchElementException;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/// This class verifies authentication logic and user profile retrieval endpoints.
@WebMvcTest(UserController.class)
@DisplayName("User Controller")
@Import({SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class})
public class UserControllerTest {

    /// Mocked user service to handle business logic during controller tests.
    @MockitoBean
    private UserService userService;

    /// Mocked level mapper required by UserController constructor.
    @MockitoBean
    private LevelMapper levelMapper;

    /// MockMvc instance used to perform HTTP requests and verify responses.
    @Autowired
    private MockMvc mockMvc;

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

    /// OAuth2 attribute key for the subject (user ID).
    private static final String SUB = "sub";

    /// OAuth2 attribute key for the user's email address.
    private static final String EMAIL = "email";

    /// Base endpoint for favorites.
    private static final String FAVORITES = "/me/favorites";

    /// Sample level identifier used in favorites tests.
    private static final String LEVEL_ID_1 = "level-abc-123";

    /// Sample level identifier used in favorites tests.
    private static final String LEVEL_ID_2 = "level-def-456";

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
            mockMvc.perform(get(ME))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should return authenticated user with correct data")
        void shouldReturnAuthenticatedUser() throws Exception {
            mockMvc.perform(get(ME)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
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

            mockMvc.perform(get(ME)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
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
            mockMvc.perform(get(ME)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
                                attrs.put(EMAIL, USERNAME_2);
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
            mockMvc.perform(get("/myprofile")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("""
                        {
                          "switchId": "tommygel123",
                          "username": "67lol@lmao.com"
                        }
                        """));

            verify(userService).getUserProfile(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return correct profile for different users")
        void shouldReturnCorrectProfileForDifferentUsers() throws Exception {
            mockMvc.perform(get("/myprofile")
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
                                attrs.put(EMAIL, USERNAME_2);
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

    /// Tests for the POST /me/favorites/{levelId} endpoint.
    @Nested
    @DisplayName("POST /me/favorites/{levelId}")
    class AddFavoriteTests {

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturnUnauthorizedWhenNotLoggedIn() throws Exception {
            mockMvc.perform(post(FAVORITES + "/" + LEVEL_ID_1).with(csrf()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should add the level to favorites and return 200")
        void shouldAddFavorite() throws Exception {
            mockMvc.perform(post(FAVORITES + "/" + LEVEL_ID_1)
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk());

            verify(userService).addFavorite(SWITCH_ID_1, LEVEL_ID_1);
        }

        @Test
        @DisplayName("should return 404 when the level does not exist")
        void shouldReturnNotFoundWhenLevelMissing() throws Exception {
            doThrow(new NoSuchElementException("Level not found: " + LEVEL_ID_1))
                    .when(userService).addFavorite(SWITCH_ID_1, LEVEL_ID_1);

            mockMvc.perform(post(FAVORITES + "/" + LEVEL_ID_1)
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isNotFound());
        }
    }

    /// Tests for the DELETE /me/favorites/{levelId} endpoint.
    @Nested
    @DisplayName("DELETE /me/favorites/{levelId}")
    class RemoveFavoriteTests {

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturnUnauthorizedWhenNotLoggedIn() throws Exception {
            mockMvc.perform(delete(FAVORITES + "/" + LEVEL_ID_1).with(csrf()))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should remove the level from favorites and return 200")
        void shouldRemoveFavorite() throws Exception {
            mockMvc.perform(delete(FAVORITES + "/" + LEVEL_ID_1)
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk());

            verify(userService).removeFavorite(SWITCH_ID_1, LEVEL_ID_1);
        }

        @Test
        @DisplayName("should be idempotent and return 200 when level was not favorited")
        void shouldBeIdempotent() throws Exception {
            mockMvc.perform(delete(FAVORITES + "/" + LEVEL_ID_2)
                            .with(csrf())
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk());

            verify(userService).removeFavorite(SWITCH_ID_1, LEVEL_ID_2);
        }
    }

    /// Tests for the GET /me/favorites endpoint.
    @Nested
    @DisplayName("GET /me/favorites")
    class ListFavoritesTests {

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturnUnauthorizedWhenNotLoggedIn() throws Exception {
            mockMvc.perform(get(FAVORITES))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should return empty list when user has no favorites")
        void shouldReturnEmptyListWhenNoFavorites() throws Exception {
            when(userService.listFavorites(SWITCH_ID_1)).thenReturn(List.of());

            mockMvc.perform(get(FAVORITES)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("[]"));

            verify(userService).listFavorites(SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return favorites mapped via LevelMapper")
        void shouldReturnFavoritesViaMapper() throws Exception {
            final Level level1 = mock(Level.class);
            final Level level2 = mock(Level.class);
            when(userService.listFavorites(SWITCH_ID_1)).thenReturn(List.of(level1, level2));

            final LevelSummaryDto dto1 = mock(LevelSummaryDto.class);
            final LevelSummaryDto dto2 = mock(LevelSummaryDto.class);
            when(levelMapper.toSummary(eq(level1), any())).thenReturn(dto1);
            when(levelMapper.toSummary(eq(level2), any())).thenReturn(dto2);

            mockMvc.perform(get(FAVORITES)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));

            verify(userService).listFavorites(SWITCH_ID_1);
            verify(levelMapper).toSummary(eq(level1), any());
            verify(levelMapper).toSummary(eq(level2), any());
        }
    }
}