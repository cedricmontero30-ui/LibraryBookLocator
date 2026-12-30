package librarybooklocator.model;

public abstract class Borrower extends User {

    private String group;

    protected Borrower(String id, String name, String group) {
        super(id, name);
        setGroup(group);
    }

    public abstract BorrowingRules getRules();

    public abstract String getGroupLabel();

    public int getLoanDays() {
        return getRules().getLoanDays();
    }

    public int getMaxBooks() {
        return getRules().getMaxBooks();
    }

    public double getFinePerDay() {
        return getRules().getFinePerDay();
    }

    public String getGroup() {
        return group;
    }

    public final void setGroup(String group) {
        this.group = group == null ? "" : group.trim().replaceAll("\\s+", " ");
    }
}
