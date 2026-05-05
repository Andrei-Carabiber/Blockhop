package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

///
/// Data Transfer Object for authenticated user information.
///
public class AuthenticatedUserDto {

    /// The Switch authentication ID of the authenticated user.
    private final String switchId;

    /// The username of the authenticated user.
    private final String username;

    ///
    /// Constructs an AuthenticatedUserDto.
    ///
    /// @param switchId the Switch authentication ID
    /// @param username the username of the user
    ///
    public AuthenticatedUserDto(final String switchId, final String username) {
        this.switchId = switchId;
        this.username = username;
    }

    ///
    /// Returns the Switch authentication ID.
    ///
    /// @return the Switch ID
    ///
    public String getSwitchId() {
        return switchId;
    }

    ///
    /// Returns the username.
    ///
    /// @return the username
    ///
    public String getUsername() {
        return username;
    }
}