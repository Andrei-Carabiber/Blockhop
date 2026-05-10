package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/// Tests for the LevelReactionController class.
@WebMvcTest(LevelReactionController.class)
@DisplayName("LevelReactionController")
@Import({ SecurityConfiguration.class, MockMvcDefaultsTestConfiguration.class })
public class LevelReactionControllerTest {

    /// Mocked level reaction service.
    @MockitoBean
    private LevelReactionService levelReactionService;

    /// MockMvc instance used to perform HTTP requests and verify responses.
    @Autowired
    private MockMvc mockMvc;

    /// Sample Switch ID for the authenticated user.
    private static final String SWITCH_ID = "user-123";

    /// Sample level ID used throughout the tests.
    private static final String LEVEL_ID = "level-abc";

    /// OAuth2 attribute key for the subject (user ID).
    private static final String SUB = "sub";

    /// URL template for the like endpoint of a level.
    private static final String LIKE_URL = "/levels/" + LEVEL_ID + "/like";

    /// URL template for the dislike endpoint of a level.
    private static final String DISLIKE_URL = "/levels/" + LEVEL_ID + "/dislike";

    /// URL template for the favorite endpoint of a level.
    private static final String FAVORITE_URL = "/levels/" + LEVEL_ID + "/favorite";

    /// Display name shared by all unauthenticated test cases.
    private static final String UNAUTHENTICATED_DISPLAY_NAME = "returns 401 when not authenticated";

    /// JSON path to the likes count in the response body.
    private static final String JSON_LIKES = "$.likes";

    /// JSON path to the dislikes count in the response body.
    private static final String JSON_DISLIKES = "$.dislikes";

    /// JSON path to the favorites count in the response body.
    private static final String JSON_FAVORITES = "$.favorites";

    /// JSON path to the user's reaction in the response body.
    private static final String JSON_MY_REACTION = "$.myReaction";

    /// JSON path to the favorited flag in the response body.
    private static final String JSON_IS_FAVORITED = "$.isFavorited";

    @BeforeEach
    void setUp() {
        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.LIKE)).thenReturn(3);
        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.DISLIKE)).thenReturn(1);
        when(levelReactionService.countReactionsByLevelAndType(LEVEL_ID, ReactionType.FAVORITE)).thenReturn(2);
    }

    /// Tests for POST /levels/{levelId}/like.
    @Nested
    @DisplayName("POST /levels/{levelId}/like")
    class AddLikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(post(LIKE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after liking")
        void shouldReturn200WithReactionCountsAfterLiking() throws Exception {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.FALSE);

            mockMvc.perform(post(LIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("LIKE"))
                    .andExpect(jsonPath(JSON_IS_FAVORITED).value(Boolean.FALSE));

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE);
        }

        @Test
        @DisplayName("returns 404 when the level does not exist")
        void shouldReturn404WhenLevelDoesNotExist() throws Exception {
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenThrow(new NoSuchElementException("Level not found"));

            mockMvc.perform(post(LIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("returns 403 when user is not the owner of an unpublished level")
        void shouldReturn403WhenUserIsNotOwnerOfUnpublishedLevel() throws Exception {
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenThrow(new SecurityException("User is not the owner of this level"));

            mockMvc.perform(post(LIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isForbidden());
        }
    }

    /// Tests for DELETE /levels/{levelId}/like.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/like")
    class RemoveLikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(delete(LIKE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after removing like")
        void shouldReturn200WithReactionCountsAfterRemovingLike() throws Exception {
            mockMvc.perform(delete(LIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("NONE"));

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE);
        }

        @Test
        @DisplayName("returns 404 when the level does not exist")
        void shouldReturn404WhenLevelDoesNotExist() throws Exception {
            Mockito.doThrow(new NoSuchElementException("Level not found."))
                    .when(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);

            mockMvc.perform(delete(DISLIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("returns 403 when user is not the owner of an unpublished level")
        void shouldReturn403WhenUserIsNotOwnerOfUnpublishedLevel() throws Exception {
            Mockito.doThrow(new SecurityException("User is not the owner and the level is not published"))
                    .when(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);

            mockMvc.perform(delete(DISLIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isForbidden());
        }
    }

    /// Tests for POST /levels/{levelId}/dislike.
    @Nested
    @DisplayName("POST /levels/{levelId}/dislike")
    class AddDislikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(post(DISLIKE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after disliking")
        void shouldReturn200WithReactionCountsAfterDisliking() throws Exception {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.FALSE);

            mockMvc.perform(post(DISLIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("DISLIKE"))
                    .andExpect(jsonPath(JSON_IS_FAVORITED).value(Boolean.FALSE));

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);
        }
    }

    /// Tests for DELETE /levels/{levelId}/dislike.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/dislike")
    class RemoveDislikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(delete(DISLIKE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after removing dislike")
        void shouldReturn200WithReactionCountsAfterRemovingDislike() throws Exception {
            mockMvc.perform(delete(DISLIKE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("NONE"));

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);
        }
    }

    /// Tests for POST /levels/{levelId}/favorite.
    @Nested
    @DisplayName("POST /levels/{levelId}/favorite")
    class AddFavoriteTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(post(FAVORITE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with isFavorited true after favoriting")
        void shouldReturn200WithIsFavoritedTrueAfterFavoriting() throws Exception {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.TRUE);

            mockMvc.perform(post(FAVORITE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("FAVORITE"))
                    .andExpect(jsonPath(JSON_IS_FAVORITED).value(Boolean.TRUE));

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE);
        }
    }

    /// Tests for DELETE /levels/{levelId}/favorite.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/favorite")
    class RemoveFavoriteTests {

        @Test
        @DisplayName(UNAUTHENTICATED_DISPLAY_NAME)
        void shouldReturn401WhenNotAuthenticated() {
            Assertions.assertDoesNotThrow(() ->
                    mockMvc.perform(delete(FAVORITE_URL))
                            .andExpect(status().isUnauthorized())
            );
        }

        @Test
        @DisplayName("returns 200 with isFavorited false after removing favorite")
        void shouldReturn200WithIsFavoritedFalseAfterRemovingFavorite() throws Exception {
            mockMvc.perform(delete(FAVORITE_URL)
                            .with(oauth2Login().attributes(attrs -> attrs.put(SUB, SWITCH_ID))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath(JSON_LIKES).value(3))
                    .andExpect(jsonPath(JSON_DISLIKES).value(1))
                    .andExpect(jsonPath(JSON_FAVORITES).value(2))
                    .andExpect(jsonPath(JSON_MY_REACTION).value("NONE"))
                    .andExpect(jsonPath(JSON_IS_FAVORITED).value(Boolean.FALSE));

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE);
        }
    }
}