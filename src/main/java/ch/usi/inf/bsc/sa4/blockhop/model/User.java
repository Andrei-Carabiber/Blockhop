package ch.usi.inf.bsc.sa4.blockhop.model;

import java.util.Objects;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

@Document("users") // MongoDB collection name
public class User {

    @Id
    @MongoId(FieldType.STRING)
    private final String switchId;
    private String username;

    /// Constructs a new User
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects creates a new user with the provided SWITCH id and username
    /// @param switchId the SWITCH identifier of the user, must not be blank
    /// @param username the username of the user, must not be blank
    /// @throws IllegalArgumentException if switchId or username are blank
    ///
    public User(String switchId, String username) {
        this.switchId = validateSwitchId(switchId);
        this.username = validateUsername(username);
    }

    /// Returns the SWITCH identifier of this user
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the unique SWITCH identifier of this user
    /// @return the SWITCH identifier
    ///
    public String getSwitchId() {
        return switchId;
    }

    /// Returns the username of this user
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the username associated with this user
    /// @return the username
    ///
    public String getUsername() {
        return username;
    }

    /// Updates the username of this user
    ///
    /// @spec.requires nothing
    /// @spec.modifies this
    /// @spec.effects updates the username of this user
    /// @param username the new username, must not be blank
    /// @throws IllegalArgumentException if username is blank
    ///
    public void setUsername(String username) {
        this.username = validateUsername(username);
    }

    /// Returns a string representation of this user
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns a String representation of the user
    /// @return a string containing the SWITCH id and username
    ///
    @Override
    public String toString() {
        return "User{" + "switchId='" + switchId + '\'' + ", username='" + username + '\'' + '}';
    }

    /// Compares this user with another object for equality
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns true if the given object is a User with the same SWITCH
    ///               identifier
    /// @param obj the object to compare with
    /// @return true if the objects represent the same user
    ///
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof User other)) {
            return false;
        }

        return switchId.equals(other.switchId);
    }

    /// Returns a hash code
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects computes the hash code based on the SWITCH identifier
    /// @return the hash code of this user
    ///
    @Override
    public int hashCode() {
        return Objects.hash(switchId);
    }

    /// Validates a SWITCH identifier
    ///
    /// @spec.requires !switchId.isBlank()
    /// @spec.modifies nothing
    /// @spec.effects returns a validated switchId
    /// @param switchId the identifier to validate
    /// @return the validated identifier
    /// @throws IllegalArgumentException if switchId is blank
    ///
    private static String validateSwitchId(String switchId) {
        if (switchId.isBlank()) {
            throw new IllegalArgumentException("switchId must not be empty");
        }

        return switchId;
    }

    /// Validates a username
    ///
    /// @spec.requires !username.isBlank()
    /// @spec.modifies nothing
    /// @spec.effects returns a validated username
    /// @param username the username to validate
    /// @return the validated username
    /// @throws IllegalArgumentException if username is blank
    ///
    private static String validateUsername(String username) {
        if (username.isBlank()) {
            throw new IllegalArgumentException("username must not be empty");
        }

        return username;
    }
}