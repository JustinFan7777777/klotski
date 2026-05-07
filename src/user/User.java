package user;

public class User {
    private final String username;
    private final String password;
    private int point;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.point = 0;
    }

    public String getUsername() {
        return username;
    }

    public void setPoint(int point) {
        this.point = point;
    }
}
