package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.AuthenticatedUserDto;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.UserProfileDto;
import ch.usi.inf.bsc.sa4.blockhop.service.UserService;
import ch.usi.inf.bsc.sa4.blockhop.controller.dto.LevelSummaryDto;
import ch.usi.inf.bsc.sa4.blockhop.model.ClearCondition;
import ch.usi.inf.bsc.sa4.blockhop.model.Level;
import ch.usi.inf.bsc.sa4.blockhop.model.ObjectLayer;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.model.WorldLayer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/// This class verifies authentication logic and user profile
/// retrieval endpoints.
@WebMvcTest(UserController.class)
@DisplayName("User Controller")
@Import({ SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class })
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

    /// Tests for the GET /me/favorites endpoint.
    @Nested
    @DisplayName("GET /me/favorites")
    class ListFavoritesTests {

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get(FAVORITES))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should return 200 with list of favorite levels")
        void shouldReturnFavoriteLevels() throws Exception {
            final Level level1 = new Level(LEVEL_ID_1, SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());
            final Level level2 = new Level(LEVEL_ID_2, SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());

            final LevelSummaryDto dto1 = new LevelSummaryDto(LEVEL_ID_1, "", SWITCH_ID_1,
                    false, false, 0, 0, 0.0, 0, "", "", 0, true, 0, 0, 0, ReactionType.FAVORITE);
            final LevelSummaryDto dto2 = new LevelSummaryDto(LEVEL_ID_2, "", SWITCH_ID_1,
                    false, false, 0, 0, 0.0, 0, "", "", 0, true, 0, 0, 0, ReactionType.FAVORITE);

            when(userService.listFavorites(SWITCH_ID_1)).thenReturn(List.of(level1, level2));
            when(levelMapper.toSummaryForUser(level1, SWITCH_ID_1)).thenReturn(dto1);
            when(levelMapper.toSummaryForUser(level2, SWITCH_ID_1)).thenReturn(dto2);

            mockMvc.perform(get(FAVORITES)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2));

            verify(userService).listFavorites(SWITCH_ID_1);
            verify(levelMapper).toSummaryForUser(level1, SWITCH_ID_1);
            verify(levelMapper).toSummaryForUser(level2, SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return 200 with empty list when user has no favorites")
        void shouldReturnEmptyListWhenNoFavorites() throws Exception {
            when(userService.listFavorites(SWITCH_ID_2)).thenReturn(List.of());

            mockMvc.perform(get(FAVORITES)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
                                attrs.put(EMAIL, USERNAME_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("[]"));

            verify(userService).listFavorites(SWITCH_ID_2);
        }
    }

    /// Tests for the GET /me/liked endpoint.
    @Nested
    @DisplayName("GET /me/liked")
    class ListLikedTests {

        /// Endpoint for the authenticated user's liked levels.
        private static final String LIKED = "/me/liked";

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get(LIKED))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should return 200 with list of liked levels")
        void shouldReturnLikedLevels() throws Exception {
            final Level level = new Level(LEVEL_ID_1, SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());

            final LevelSummaryDto dto = new LevelSummaryDto(LEVEL_ID_1, "", SWITCH_ID_1,
                    false, false, 0, 0, 0.0, 0, "", "", 0, true, 0, 0, 0, ReactionType.LIKE);

            when(userService.listLiked(SWITCH_ID_1)).thenReturn(List.of(level));
            when(levelMapper.toSummaryForUser(level, SWITCH_ID_1)).thenReturn(dto);

            mockMvc.perform(get(LIKED)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));

            verify(userService).listLiked(SWITCH_ID_1);
            verify(levelMapper).toSummaryForUser(level, SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return 200 with empty list when user has no liked levels")
        void shouldReturnEmptyListWhenNoLikedLevels() throws Exception {
            when(userService.listLiked(SWITCH_ID_2)).thenReturn(List.of());

            mockMvc.perform(get(LIKED)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
                                attrs.put(EMAIL, USERNAME_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("[]"));

            verify(userService).listLiked(SWITCH_ID_2);
        }
    }

    /// Tests for the GET /me/disliked endpoint.
    @Nested
    @DisplayName("GET /me/disliked")
    class ListDislikedTests {

        /// Endpoint for the authenticated user's disliked levels.
        private static final String DISLIKED = "/me/disliked";

        @Test
        @DisplayName("should return 401 when not authenticated")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
            mockMvc.perform(get(DISLIKED))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("should return 200 with list of disliked levels")
        void shouldReturnDislikedLevels() throws Exception {
            final Level level = new Level(LEVEL_ID_1, SWITCH_ID_1, "",
                    new WorldLayer(), new ObjectLayer(), new ClearCondition(), new ArrayList<>());

            final LevelSummaryDto dto = new LevelSummaryDto(LEVEL_ID_1, "", SWITCH_ID_1,
                    false, false, 0, 0, 0.0, 0, "", "", 0, true, 0, 0, 0, ReactionType.DISLIKE);

            when(userService.listDisliked(SWITCH_ID_1)).thenReturn(List.of(level));
            when(levelMapper.toSummaryForUser(level, SWITCH_ID_1)).thenReturn(dto);

            mockMvc.perform(get(DISLIKED)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_1);
                                attrs.put(EMAIL, USERNAME_1);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));

            verify(userService).listDisliked(SWITCH_ID_1);
            verify(levelMapper).toSummaryForUser(level, SWITCH_ID_1);
        }

        @Test
        @DisplayName("should return 200 with empty list when user has no disliked levels")
        void shouldReturnEmptyListWhenNoDislikedLevels() throws Exception {
            when(userService.listDisliked(SWITCH_ID_2)).thenReturn(List.of());

            mockMvc.perform(get(DISLIKED)
                            .with(oauth2Login().attributes(attrs -> {
                                attrs.put(SUB, SWITCH_ID_2);
                                attrs.put(EMAIL, USERNAME_2);
                            })))
                    .andExpect(status().isOk())
                    .andExpect(content().json("[]"));

            verify(userService).listDisliked(SWITCH_ID_2);
        }
    }
}