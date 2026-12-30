package librarybooklocator.model;

public class Student extends Borrower {

    private static final BorrowingRules RULES = new BorrowingRules(7, 3, 5.00);

    public Student(String studentId, String name, String course) {
        super(normalizeId(studentId), name, course);
    }

    public static BorrowingRules rules() {
        return RULES;
    }

    public static String normalizeId(String raw) {
        String id = raw == null ? "" : raw.trim();
        if (!id.matches("\\d{2}-\\d{5}")) {
            throw new IllegalArgumentException("Student IDs look like 25-12345.");
        }
        return id;
    }

    public static boolean isStudentId(String raw) {
        return raw != null && raw.trim().matches("\\d{2}-\\d{5}");
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public BorrowingRules getRules() {
        return RULES;
    }

    @Override
    public String getGroupLabel() {
        return "Course";
    }
}
