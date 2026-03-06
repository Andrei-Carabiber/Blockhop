package ch.usi.inf.bsc.sa4.blockhop.model;

public class User {

    // private final long id;
    private final String switchId;
    private String username;

    public User(String switchId, String username) {
        this.switchId = switchId;
        this.username = username;
    }

    public String getSwitchId() {
        return switchId;
    }

    public String getUsername() {
        return username;
    }
}