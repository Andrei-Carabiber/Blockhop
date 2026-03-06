package ch.usi.inf.bsc.sa4.blockhop.model;

public class User {

    private final String switchId;
    private String username;

    /**
     * Constructs a new User
     *
     * @spec.requires nothing
     * @spec.modifies this
     * @spec.effects creates a new user with the provided SWITCH id and username
     * @param switchId the SWITCH identifier of the user, must not be null and blank
     * @param username the username of the user, must not be null and blank
     * @throws IllegalArgumentException if switchId or username are null or blank         
     * @return nothing        
     */
    public User(String switchId, String username) {
        this.switchId = validateSwitchId(switchId);
        this.username = validateUsername(username);
    }

    /**
     * Returns the SWITCH identifier of this user
     *
     * @spec.requires nothing
     * @spec.modifies  nothing
     * @spec.effects returns the unique SWITCH identifier of this user
     * @return the SWITCH identifier
     */
    public String getSwitchId() {
        return switchId;
    }

    /**
     * Returns the username of this user
     *
     * @spec.requires nothing
     * @spec.modifies nothing
     * @spec.effects returns the username associated with this user
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Validates a SWITCH identifier
     *
     * @spec.requires switchId != null && !switchId.isBlank()
     * @spec.modifies nothing
     * @spec.effects returns a validated switchId
     * @param switchId the identifier to validate
     * @return the validated identifier
     * @throws IllegalArgumentException if switchId is null or blank
     */
    private static String validateSwitchId(String switchId) {
        if (switchId == null) {
            throw new IllegalArgumentException("switchId must not be null");
        }

        if (switchId.isBlank()) {
            throw new IllegalArgumentException("switchId must not be empty");
        }

        return switchId;
    }

    /**
     * Validates a username
     *
     * @spec.requires username != null && !username.isBlank()
     * @spec.modifies nothing
     * @spec.effects returns a validated username
     * @param username the username to validate
     * @return the validated username
     * @throws IllegalArgumentException if  username is null or blank
     */
    private static String validateUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("username must not be null");
        }

        if (username.isBlank()) {
            throw new IllegalArgumentException("username must not be empty");
        }

        return username;
    }
}