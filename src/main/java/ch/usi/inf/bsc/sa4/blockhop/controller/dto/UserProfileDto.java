package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

///
/// Data Transfer Object for user profile information.
///
public class UserProfileDto {

    /// The Switch authentication ID of the user.
    private final String switchId;

    /// The username of the user.
    private final String username;

    ///
    /// Constructs a UserProfileDto.
    ///
    /// @param switchId the Switch authentication ID
    /// @param username the username of the user
    ///
    public UserProfileDto(final String switchId, final String username) {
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