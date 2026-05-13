package ch.usi.inf.bsc.sa4.blockhop.controller;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;

import ch.usi.inf.bsc.sa4.blockhop.configuration.SecurityConfiguration;
import ch.usi.inf.bsc.sa4.blockhop.model.LevelReaction;
import ch.usi.inf.bsc.sa4.blockhop.model.ReactionType;
import ch.usi.inf.bsc.sa4.blockhop.service.LevelReactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

/// Tests for the LevelReactionController class.
@WebMvcTest(LevelReactionController.class)
@DisplayName("LevelReactionController")
@Import({SecurityConfiguration.class, RestTestClientDefaultsTestConfiguration.class})
public class LevelReactionControllerTest {

    /// Mocked level reaction service.
    @MockitoBean
    private LevelReactionService levelReactionService;

    /// RestTestClient instance used to perform unauthenticated HTTP requests.
    @Autowired
    private RestTestClient restTestClient;

    /// Factory for RestTestClient instances with a mocked OAuth2 principal.
    @Autowired
    private AuthenticatedRestTestClientFactory authenticatedClients;

    /// Sample Switch ID for the authenticated user.
    private static final String SWITCH_ID = "user-123";

    /// Sample level ID used throughout the tests.
    private static final String LEVEL_ID = "level-abc";

    /// URL template for the like endpoint of a level.
    private static final String LIKE_URL = "/levels/" + LEVEL_ID + "/like";

    /// URL template for the dislike endpoint of a level.
    private static final String DISLIKE_URL = "/levels/" + LEVEL_ID + "/dislike";

    /// URL template for the favorite endpoint of a level.
    private static final String FAVORITE_URL = "/levels/" + LEVEL_ID + "/favorite";

    /// Display name shared by all unauthenticated test cases.
    private static final String UNAUTHENTICATED = "returns 401 when not authenticated";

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
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.post().uri(LIKE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after liking")
        void shouldReturn200WithReactionCountsAfterLiking() {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.FALSE);

            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .post().uri(LIKE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("LIKE")
                    .jsonPath(JSON_IS_FAVORITED).isEqualTo(Boolean.FALSE);

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE);
        }

        @Test
        @DisplayName("returns 404 when the level does not exist")
        void shouldReturn404WhenLevelDoesNotExist() {
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenThrow(new NoSuchElementException("Level not found"));

            assertDoesNotThrow(() -> {
                authenticatedClients.authenticatedClient(SWITCH_ID)
                        .post().uri(LIKE_URL)
                        .exchange()
                        .expectStatus().isNotFound();
            });
        }

        @Test
        @DisplayName("returns 403 when user is not the owner of an unpublished level")
        void shouldReturn403WhenUserIsNotOwnerOfUnpublishedLevel() {
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE))
                    .thenThrow(new SecurityException("User is not the owner of this level"));

            assertDoesNotThrow(() -> {
                authenticatedClients.authenticatedClient(SWITCH_ID)
                        .post().uri(LIKE_URL)
                        .exchange()
                        .expectStatus().isForbidden();
            });
        }
    }

    /// Tests for DELETE /levels/{levelId}/like.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/like")
    class RemoveLikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.delete().uri(LIKE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after removing like")
        void shouldReturn200WithReactionCountsAfterRemovingLike() {
            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .delete().uri(LIKE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("NONE");

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.LIKE);
        }

        @Test
        @DisplayName("returns 404 when the level does not exist")
        void shouldReturn404WhenLevelDoesNotExist() {
            doThrow(new NoSuchElementException("Level not found."))
                    .when(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);

            assertDoesNotThrow(() -> {
                authenticatedClients.authenticatedClient(SWITCH_ID)
                        .delete().uri(DISLIKE_URL)
                        .exchange()
                        .expectStatus().isNotFound();
            });
        }

        @Test
        @DisplayName("returns 403 when user is not the owner of an unpublished level")
        void shouldReturn403WhenUserIsNotOwnerOfUnpublishedLevel() {
            doThrow(new SecurityException("User is not the owner and the level is not published"))
                    .when(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);

            assertDoesNotThrow(() -> {
                authenticatedClients.authenticatedClient(SWITCH_ID)
                        .delete().uri(DISLIKE_URL)
                        .exchange()
                        .expectStatus().isForbidden();
            });
        }
    }

    /// Tests for POST /levels/{levelId}/dislike.
    @Nested
    @DisplayName("POST /levels/{levelId}/dislike")
    class AddDislikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.post().uri(DISLIKE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after disliking")
        void shouldReturn200WithReactionCountsAfterDisliking() {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.FALSE);

            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .post().uri(DISLIKE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("DISLIKE")
                    .jsonPath(JSON_IS_FAVORITED).isEqualTo(Boolean.FALSE);

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);
        }
    }

    /// Tests for DELETE /levels/{levelId}/dislike.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/dislike")
    class RemoveDislikeTests {

        @Test
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.delete().uri(DISLIKE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with updated reaction counts after removing dislike")
        void shouldReturn200WithReactionCountsAfterRemovingDislike() {
            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .delete().uri(DISLIKE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("NONE");

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.DISLIKE);
        }
    }

    /// Tests for POST /levels/{levelId}/favorite.
    @Nested
    @DisplayName("POST /levels/{levelId}/favorite")
    class AddFavoriteTests {

        @Test
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.post().uri(FAVORITE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with isFavorited true after favoriting")
        void shouldReturn200WithIsFavoritedTrueAfterFavoriting() {
            final LevelReaction reaction = new LevelReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE,
                    LocalDateTime.now(ZoneOffset.UTC));
            when(levelReactionService.addReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE))
                    .thenReturn(reaction);
            when(levelReactionService.isLevelFavoritedByUser(SWITCH_ID, LEVEL_ID)).thenReturn(Boolean.TRUE);

            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .post().uri(FAVORITE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("FAVORITE")
                    .jsonPath(JSON_IS_FAVORITED).isEqualTo(Boolean.TRUE);

            verify(levelReactionService).addReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE);
        }
    }

    /// Tests for DELETE /levels/{levelId}/favorite.
    @Nested
    @DisplayName("DELETE /levels/{levelId}/favorite")
    class RemoveFavoriteTests {

        @Test
        @DisplayName(UNAUTHENTICATED)
        void shouldReturn401WhenNotAuthenticated() {
            assertDoesNotThrow(() -> {
                restTestClient.delete().uri(FAVORITE_URL)
                        .exchange()
                        .expectStatus().isUnauthorized();
            });
        }

        @Test
        @DisplayName("returns 200 with isFavorited false after removing favorite")
        void shouldReturn200WithIsFavoritedFalseAfterRemovingFavorite() {
            authenticatedClients.authenticatedClient(SWITCH_ID)
                    .delete().uri(FAVORITE_URL)
                    .exchange()
                    .expectStatus().isOk()
                    .expectBody()
                    .jsonPath(JSON_LIKES).isEqualTo(3)
                    .jsonPath(JSON_DISLIKES).isEqualTo(1)
                    .jsonPath(JSON_FAVORITES).isEqualTo(2)
                    .jsonPath(JSON_MY_REACTION).isEqualTo("NONE")
                    .jsonPath(JSON_IS_FAVORITED).isEqualTo(Boolean.FALSE);

            verify(levelReactionService).removeReaction(SWITCH_ID, LEVEL_ID, ReactionType.FAVORITE);
        }
    }
}
