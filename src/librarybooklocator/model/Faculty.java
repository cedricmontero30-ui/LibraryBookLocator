package librarybooklocator.model;

public class Faculty extends Borrower {

    private static final BorrowingRules RULES = new BorrowingRules(30, 10, 5.00);

    public Faculty(String facultyId, String name, String department) {
        super(normalizeId(facultyId), name, department);
    }

    public static BorrowingRules rules() {
        return RULES;
    }

    public static String normalizeId(String raw) {
        String id = raw == null ? "" : raw.trim().toUpperCase();
        if (!id.matches("[A-Z0-9][A-Z0-9-]{0,19}")) {
            throw new IllegalArgumentException(
                    "Faculty IDs use letters, digits and dashes only (for example 000123).");
        }
        return id;
    }

    @Override
    public String getRole() {
        return "Faculty";
    }

    @Override
    public BorrowingRules getRules() {
        return RULES;
    }

    @Override
    public String getGroupLabel() {
        return "Department";
    }
}
