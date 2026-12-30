package librarybooklocator.model;

public class Librarian extends User {

    public static final String DEFAULT_USERNAME = "admin";
    public static final String DEFAULT_PASSWORD = "admin123";

    public Librarian(String username) {
        super(username, "Librarian");
    }

    @Override
    public String getRole() {
        return "Librarian";
    }

    public boolean usesDefaultPassword() {
        return checkPassword(DEFAULT_PASSWORD);
    }
}
