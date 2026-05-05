package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.Assertions;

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
    ///
    /// Sample user with switch id 'abc123' and username 'mario'.
    ///
    private static final User MARIO_USER = new User(ABC123_SWITCH_ID, "mario");

    /// Sample username 'luigi'.
    private static final String LUIGI ="luigi" ;
    
    /// Tests that the constructor correctly creates a user with valid values
    @Test
    @DisplayName("Constructor creates user with valid switchId and username")
    void constructorCreatesValidUser() {
        final User user = new User("switch123", "thomas");

        Assertions.assertAll(
            () -> Assertions.assertEquals("switch123", user.getSwitchId()),
            () -> Assertions.assertEquals("thomas", user.getUsername())
        );
    }

    /// Tests that getSwitchId returns the correct SWITCH identifier
    @Test
    @DisplayName("getSwitchId returns the correct identifier")
    void getSwitchIdReturnsCorrectValue() {
        final User user = MARIO_USER;

        Assertions.assertEquals(ABC123_SWITCH_ID, user.getSwitchId());
    }

    /// Test that getUsername returns the correct username
    @Test
    @DisplayName("getUsername returns the correct username")
    void getUsernameReturnsCorrectValue() {
        final User user = MARIO_USER;

        Assertions.assertEquals(MARIO_NAME, user.getUsername());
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
        final User user = MARIO_USER;

        final IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> user.setUsername("   "));

        Assertions.assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that two users with the same switchId are equal,
    ///  even if they have different usernames
    @Test
    @DisplayName("equals returns true for users with the same switchId")
    void equalsReturnsTrueForSameSwitchId() {
        final User first = MARIO_USER;
        final User second = new User(ABC123_SWITCH_ID, LUIGI);

        Assertions.assertEquals(first, second);
    }

    /// Tests that two users with different switchId are not equal
    @Test
    @DisplayName("equals returns false for users with different switchId")
    void equalsReturnsFalseForDifferentSwitchId() {
        final User first = MARIO_USER;
        final User second = new User("xyz999", MARIO_NAME);

        Assertions.assertNotEquals(first, second);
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
        final User user = MARIO_USER;

        Assertions.assertNotEquals(ABC123_SWITCH_ID, user);
    }

    /// Tests that hashCode is the same for users with the same switchId
    @Test
    @DisplayName("hashCode is the same for equal users")
    void hashCodeIsSameForEqualUsers() {
        final User first = MARIO_USER;
        final User second = new User(ABC123_SWITCH_ID, LUIGI);

        Assertions.assertEquals(first.hashCode(), second.hashCode());
    }

    /// Tests that toString contains both switchId and username.
    @Test
    @DisplayName("toString contains switchId and username")
    void toStringContainsFields() {
        final User user = MARIO_USER;

        final String result = user.toString();

        Assertions.assertAll(
            () -> Assertions.assertTrue(result.contains(ABC123_SWITCH_ID)),
            () -> Assertions.assertTrue(result.contains(MARIO_NAME))
        );
    }
}