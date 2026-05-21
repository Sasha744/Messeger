package entities;

public class User {
    private String userId;
    private String username;
    private boolean isOnline;

    public User(String userId, String username) {
        this.userId = userId;
        this.username = username;
        this.isOnline = false;
    }

    // Геттеры и сеттеры
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public boolean isOnline() { return isOnline; }
    public void setOnline(boolean online) { isOnline = online; }
}
