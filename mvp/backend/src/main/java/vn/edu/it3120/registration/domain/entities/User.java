package vn.edu.it3120.registration.domain.entities;

public abstract class User {

    protected final String userId;
    protected final String fullName;
    protected final String email;

    protected User(String userId, String fullName, String email) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public abstract String getRole();
}
