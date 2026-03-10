package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

/// Data Transfer Object for authenticated user information
///
/// @spec.requires nothing
/// @spec.modifies nothing
/// @spec.effects provides authenticated user data for API responses
///
public class AuthenticatedUserDto {
    private final String switchId;
    private final String username;

    /// Constructs an AuthenticatedUserDto
    ///
    /// @spec.requires switchId and username must not be null
    /// @spec.modifies this
    /// @spec.effects creates a new DTO with the provided switch ID and username
    /// @param switchId the Switch authentication ID
    /// @param username the username of the user
    ///
    public AuthenticatedUserDto(String switchId, String username) {
        this.switchId = switchId;
        this.username = username;
    }

    /// Returns the Switch authentication ID
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the switchId
    /// @return the Switch ID
    ///
    public String getSwitchId() {
        return switchId;
    }

    /// Returns the username
    ///
    /// @spec.requires nothing
    /// @spec.modifies nothing
    /// @spec.effects returns the username
    /// @return the username
    ///
    public String getUsername() {
        return username;
    }
}
