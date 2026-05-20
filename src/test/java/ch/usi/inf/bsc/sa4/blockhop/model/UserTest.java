package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

import java.util.List;

///
///Tests for the User class.
///
@DisplayName("In the User class")
class UserTest { /* default */

    ///
    /// Sample switch id.
    ///
    private static final String ABC123_SWITCH_ID = "abc123";
    ///
    /// Sample username 'mario'.
    ///
    private static final String MARIO_NAME = "mario";
    /// Sample switch id for Thomas.
    private static final String THOMAS_SWITCH_ID = "switch123";
    /// Sample username for Thomas.
    private static final String THOMAS_NAME = "thomas";
    ///
    /// Sample user with switch id 'abc123' and username 'mario'.
    ///
    private static final User MARIO_USER = new User(ABC123_SWITCH_ID, MARIO_NAME);

    /// Sample username 'luigi'.
    private static final String LUIGI = "luigi";

    /// Sample level ids_1.
    private static final String LEVEL_1 = "level-1";

    /// Sample level ids_2.
    private static final String LEVEL_2 = "level-2";

    /// Sample level ids_3.
    private static final String LEVEL_3 = "level-3";
    
    /// Tests that the constructor correctly creates a user with valid values
    @Test
    @DisplayName("Constructor creates user with valid switchId and username")
    void constructorCreatesValidUser() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);

        Assertions.assertAll(
            () -> Assertions.assertEquals(THOMAS_SWITCH_ID, user.getSwitchId()),
            () -> Assertions.assertEquals(THOMAS_NAME, user.getUsername()),
            () -> Assertions.assertTrue(user.getFavorites().isEmpty())
        );
    }

    /// Tests that getSwitchId returns the correct SWITCH identifier
    @Test
    @DisplayName("getSwitchId returns the correct identifier")
    void getSwitchIdReturnsCorrectValue() {

        Assertions.assertEquals(ABC123_SWITCH_ID, MARIO_USER.getSwitchId());
    }

    /// Test that getUsername returns the correct username
    @Test
    @DisplayName("getUsername returns the correct username")
    void getUsernameReturnsCorrectValue() {

        Assertions.assertEquals(MARIO_NAME, MARIO_USER.getUsername());
    }

    /// Tests that setUsername updates the username when the input is valid
    @Test
    @DisplayName("setUsername updates username for valid input")
    void setUsernameUpdatesUsername() {
        final User user = new User("abc123", "mario");

        user.setUsername(LUIGI);

        Assertions.assertEquals(LUIGI, user.getUsername());
    }

    /// Tests that the constructor throws an exception when switchId is blank
    @Test
    @DisplayName("Constructor throws when switchId is blank")
    void constructorThrowsWhenSwitchIdIsBlank() {
        final IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> { 
            User _ = new User("   ", MARIO_NAME); 
        });

        Assertions.assertEquals("switchId must not be empty", exception.getMessage());
    }

    /// Tests that the constructor throws an exception when username is blank
    @Test
    @DisplayName("Constructor throws when username is blank")
    void constructorThrowsWhenUsernameIsBlank() {
        final IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> { 
            User _ =new User(ABC123_SWITCH_ID, "   ");
        });

        Assertions.assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that setUsername throws an exception when username is blank
    @Test
    @DisplayName("setUsername throws when username is blank")
    void setUsernameThrowsWhenUsernameIsBlank() {

        final IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> MARIO_USER.setUsername("   "));

        Assertions.assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that two users with the same switchId are equal,
    ///  even if they have different usernames
    @Test
    @DisplayName("equals returns true for users with the same switchId")
    void equalsReturnsTrueForSameSwitchId() {
        final User second = new User(ABC123_SWITCH_ID, LUIGI);

        Assertions.assertEquals(MARIO_USER, second);
    }

    /// Tests that two users with different switchId are not equal
    @Test
    @DisplayName("equals returns false for users with different switchId")
    void equalsReturnsFalseForDifferentSwitchId() {
        final User second = new User("xyz999", MARIO_NAME);

        Assertions.assertNotEquals(MARIO_USER, second);
    }

    /// Tests that a user is equal to itself
    @Test
    @DisplayName("equals returns true when comparing object to itself")
    void equalsReturnsTrueForSameObject() {
        final User user = MARIO_USER;

        Assertions.assertEquals(user, user);
    }

    ///Tests that a user is not equal to an object of another type
    @Test
    @DisplayName("equals returns false when comparing to different type")
    void equalsReturnsFalseForDifferentType() {

        Assertions.assertNotEquals(ABC123_SWITCH_ID, MARIO_USER);
    }

    /// Tests that hashCode is the same for users with the same switchId
    @Test
    @DisplayName("hashCode is the same for equal users")
    void hashCodeIsSameForEqualUsers() {
        final User second = new User(ABC123_SWITCH_ID, LUIGI);

        Assertions.assertEquals(MARIO_USER.hashCode(), second.hashCode());
    }

    /// Tests that toString contains both switchId and username.
    @Test
    @DisplayName("toString contains switchId and username")
    void toStringContainsFields() {
        final User user = MARIO_USER;

        user.addFavorite(LEVEL_1);

        final String result = user.toString();

        Assertions.assertAll(
            () -> Assertions.assertTrue(result.contains(ABC123_SWITCH_ID)),
            () -> Assertions.assertTrue(result.contains(MARIO_NAME)),
                () -> Assertions.assertTrue(result.contains(LEVEL_1))
        );
    }

    /// Tests that getFavorites initially returns an empty list
    @Test
    @DisplayName("getFavorites returns unmodifiable list")
    void getFavoritesReturnsUnmodifiableList() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);
        user.addFavorite(LEVEL_1);

        final List<String> favorites = user.getFavorites();

        Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> favorites.add("hack")
        );
    }

    /// Tests that addFavorite inserts levels at the front
    @Test
    @DisplayName("addFavorite inserts levels at the front")
    void addFavoriteInsertsAtFront() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);

        user.addFavorite(LEVEL_1);
        user.addFavorite(LEVEL_2);
        user.addFavorite(LEVEL_3);

        Assertions.assertEquals(
                List.of(LEVEL_3, LEVEL_2, LEVEL_1),
                user.getFavorites()
        );
    }

    /// Tests that addFavorite is idempotent
    @Test
    @DisplayName("addFavorite does not duplicate favorites")
    void addFavoriteDoesNotDuplicateFavorites() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);

        user.addFavorite(LEVEL_1);
        user.addFavorite(LEVEL_1);

        Assertions.assertEquals(1, user.getFavorites().size());
    }

    /// Tests that removeFavorite removes a level correctly
    @Test
    @DisplayName("removeFavorite removes existing favorite")
    void removeFavoriteRemovesExistingFavorite() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);

        user.addFavorite(LEVEL_1);
        user.addFavorite(LEVEL_2);

        user.removeFavorite(LEVEL_1);

        Assertions.assertEquals(List.of(LEVEL_2), user.getFavorites());
    }

    /// Tests that removeFavorite is idempotent
    @Test
    @DisplayName("removeFavorite does nothing for missing favorite")
    void removeFavoriteDoesNothingForMissingFavorite() {
        final User user = new User(THOMAS_SWITCH_ID, THOMAS_NAME);

        user.addFavorite(LEVEL_1);

        Assertions.assertDoesNotThrow(() -> user.removeFavorite("missing"));

        Assertions.assertEquals(List.of(LEVEL_1), user.getFavorites());
    }

    /// Tests the equals method against null and edge cases to ensure 100% condition coverage.
    @Test
    @DisplayName("equals handles null and structural checks correctly")
    void equalsStrictConditionCoverage() {
        final User user = new User("unique-id-123", "mario");
        final User identicalUser = new User("unique-id-123", "luigi");
        final Object notUser = "unique-id-123";

        Assertions.assertAll(
                () -> Assertions.assertNotEquals(null, user),
                () -> Assertions.assertEquals(user, identicalUser),
                () -> Assertions.assertNotEquals(new User("different-id", "mario"), user),
                () -> Assertions.assertNotEquals(notUser, user)
        );
    }
}
