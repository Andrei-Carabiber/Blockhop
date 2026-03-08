package ch.usi.inf.bsc.sa4.blockhop.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    
    /// Tests that the constructor correctly creates a user with valid values
    @Test
    @DisplayName("Constructor creates user with valid switchId and username")
    void constructorCreatesValidUser() {
        User user = new User("switch123", "thomas");

        assertEquals("switch123", user.getSwitchId());
        assertEquals("thomas", user.getUsername());
    }

    /// Tests that getSwitchId returns the correct SWITCH identifier
    @Test
    @DisplayName("getSwitchId returns the correct identifier")
    void getSwitchIdReturnsCorrectValue() {
        User user = new User("abc123", "mario");

        assertEquals("abc123", user.getSwitchId());
    }

    /// Test that getUsername returns the correct username
    @Test
    @DisplayName("getUsername returns the correct username")
    void getUsernameReturnsCorrectValue() {
        User user = new User("abc123", "mario");

        assertEquals("mario", user.getUsername());
    }

    /// Tests that setUsername updates the username when the input is valid
    @Test
    @DisplayName("setUsername updates username for valid input")
    void setUsernameUpdatesUsername() {
        User user = new User("abc123", "mario");

        user.setUsername("luigi");

        assertEquals("luigi", user.getUsername());
    }

    /// Tests that the constructor throws an exception when switchId is blank
    @Test
    @DisplayName("Constructor throws when switchId is blank")
    void constructorThrowsWhenSwitchIdIsBlank() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new User("   ", "mario"));

        assertEquals("switchId must not be empty", exception.getMessage());
    }

    /// Tests that the constructor throws an exception when username is blank
    @Test
    @DisplayName("Constructor throws when username is blank")
    void constructorThrowsWhenUsernameIsBlank() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new User("abc123", "   "));

        assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that setUsername throws an exception when username is blank
    @Test
    @DisplayName("setUsername throws when username is blank")
    void setUsernameThrowsWhenUsernameIsBlank() {
        User user = new User("abc123", "mario");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> user.setUsername("   "));

        assertEquals("username must not be empty", exception.getMessage());
    }

    /// Tests that two users with the same switchId are equal, even if they have different usernames
    @Test
    @DisplayName("equals returns true for users with the same switchId")
    void equalsReturnsTrueForSameSwitchId() {
        User first = new User("abc123", "mario");
        User second = new User("abc123", "luigi");

        assertEquals(first, second);
    }

    /// Tests that two users with different switchId are not equal
    @Test
    @DisplayName("equals returns false for users with different switchId")
    void equalsReturnsFalseForDifferentSwitchId() {
        User first = new User("abc123", "mario");
        User second = new User("xyz999", "mario");

        assertNotEquals(first, second);
    }

    /// Tests that a user is equal to itself
    @Test
    @DisplayName("equals returns true when comparing object to itself")
    void equalsReturnsTrueForSameObject() {
        User user = new User("abc123", "mario");

        assertEquals(user, user);
    }

    ///Tests that a user is not equal to an object of another type
    @Test
    @DisplayName("equals returns false when comparing to different type")
    void equalsReturnsFalseForDifferentType() {
        User user = new User("abc123", "mario");

        assertNotEquals("abc123", user);
    }

    /// Tests that hashCode is the same for users with the same switchId
    @Test
    @DisplayName("hashCode is the same for equal users")
    void hashCodeIsSameForEqualUsers() {
        User first = new User("abc123", "mario");
        User second = new User("abc123", "luigi");

        assertEquals(first.hashCode(), second.hashCode());
    }

    /// Tests that toString contains both switchId and username.
    @Test
    @DisplayName("toString contains switchId and username")
    void toStringContainsFields() {
        User user = new User("abc123", "mario");

        String result = user.toString();

        assertTrue(result.contains("abc123"));
        assertTrue(result.contains("mario"));
    }
}