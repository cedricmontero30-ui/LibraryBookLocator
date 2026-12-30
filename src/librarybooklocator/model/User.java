package librarybooklocator.model;

import librarybooklocator.util.PasswordHasher;

public abstract class User {

    private final String id;
    private String name;
    private String passwordHash;

    protected User(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("An ID is required.");
        }
        this.id = id.trim();
        setName(name);
        this.passwordHash = "";
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        String clean = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("A name is required.");
        }
        this.name = clean;
    }

    public boolean hasPassword() {
        return !passwordHash.isEmpty();
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("The password must have at least 6 characters.");
        }
        this.passwordHash = PasswordHasher.hash(password);
    }

    public boolean checkPassword(String password) {
        return hasPassword() && PasswordHasher.matches(password, passwordHash);
    }

    public void clearPassword() {
        this.passwordHash = "";
    }

    public String getStoredHash() {
        return passwordHash;
    }

    public void restoreStoredHash(String storedHash) {
        this.passwordHash = storedHash == null ? "" : storedHash;
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ", " + id + ")";
    }
}
