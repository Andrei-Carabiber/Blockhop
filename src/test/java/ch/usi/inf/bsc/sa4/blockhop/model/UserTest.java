package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    
    /// Tests that the constructor correctly creates a user with valid values
    @Test
    @DisplayName("Constructor creates user with valid switchId and username")
    void constructorCreatesValidUser() {
        final User user = new User("switch123", "thomas");

        assertAll(
            () -> assertEquals("switch123", user.getSwitchId()),
            () -> assertEquals("thomas", user.getUsername())
        );
    }

    /// Tests that getSwitchId returns the correct SWITCH identifier
    @Test
    @DisplayName("getSwitchId returns the correct identifier")
    void getSwitchIdReturnsCorrectValue() {
        final User user = new User("abc123", "mario");

        assertEquals("abc123", user.getSwitchId());
    }

    /// Test that getUsername returns the correct username
    @Test
    @DisplayName("getUsername returns the correct username")
    void getUsernameReturnsCorrectValue() {
        final User user = new User("abc123", "mario");

        assertEquals("mario", user.getUsername());
    }

    /// Tests that setUsername updates the username when the input is valid
    @Test
    @DisplayName("setUsername updates username for valid input")
    void setUsernameUpdatesUsername() {
        final User user = new User("abc123", "mario");

        user.setUsername("luigi");

        assertEquals("luigi", user.getUsername());
    }

    /// Tests that the constructor throws an exception when switchId is blank
    @Test
    @DisplayName("Constructor throws when switchId is blank")
    void constructorThrowsWhenSwitchIdIsBlank() {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new User("   ", "mario"));

        assertEquals("switchId must not be empty", exception.getMessage());
    }

    /// Tests that the constructor throws an exception when username is blank
    @Test
    @DisplayName("Constructor throws when username is blank")
    void constructorThrowsWhenUsernameIsBlank() {
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new User("abc123", "   "));

        assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that setUsername throws an exception when username is blank
    @Test
    @DisplayName("setUsername throws when username is blank")
    void setUsernameThrowsWhenUsernameIsBlank() {
        final User user = new User("abc123", "mario");

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> user.setUsername("   "));

        assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that two users with the same switchId are equal, even if they have different usernames
    @Test
    @DisplayName("equals returns true for users with the same switchId")
    void equalsReturnsTrueForSameSwitchId() {
        final User first = new User("abc123", "mario");
        final User second = new User("abc123", "luigi");

        assertEquals(first, second);
    }

    /// Tests that two users with different switchId are not equal
    @Test
    @DisplayName("equals returns false for users with different switchId")
    void equalsReturnsFalseForDifferentSwitchId() {
        final User first = new User("abc123", "mario");
        final User second = new User("xyz999", "mario");

        assertNotEquals(first, second);
    }

    /// Tests that a user is equal to itself
    @Test
    @DisplayName("equals returns true when comparing object to itself")
    void equalsReturnsTrueForSameObject() {
        final User user = new User("abc123", "mario");

        assertEquals(user, user);
    }

    ///Tests that a user is not equal to an object of another type
    @Test
    @DisplayName("equals returns false when comparing to different type")
    void equalsReturnsFalseForDifferentType() {
        final User user = new User("abc123", "mario");

        assertNotEquals("abc123", user);
    }

    /// Tests that hashCode is the same for users with the same switchId
    @Test
    @DisplayName("hashCode is the same for equal users")
    void hashCodeIsSameForEqualUsers() {
        final User first = new User("abc123", "mario");
        final User second = new User("abc123", "luigi");

        assertEquals(first.hashCode(), second.hashCode());
    }

    /// Tests that toString contains both switchId and username.
    @Test
    @DisplayName("toString contains switchId and username")
    void toStringContainsFields() {
        final User user = new User("abc123", "mario");

        final String result = user.toString();

        assertAll(
            () -> assertTrue(result.contains("abc123")),
            () -> assertTrue(result.contains("mario"))
        );
    }
}