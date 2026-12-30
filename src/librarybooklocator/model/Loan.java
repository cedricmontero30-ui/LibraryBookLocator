package librarybooklocator.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private final int id;
    private final int bookId;
    private final String title;
    private final String borrowerId;
    private final String borrowerName;
    private final String borrowerRole;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;
    private final double finePerDay;
    private LocalDate returnedOn;
    private double finePaid;

    public Loan(int id, Book book, Borrower borrower, LocalDate borrowedOn, LocalDate dueOn) {
        this(id, book.getId(), book.getTitle(), borrower.getId(), borrower.getName(),
                borrower.getRole(), borrowedOn, dueOn, borrower.getFinePerDay(), null, 0);
    }

    public Loan(int id, int bookId, String title, String borrowerId, String borrowerName,
                String borrowerRole, LocalDate borrowedOn, LocalDate dueOn, double finePerDay,
                LocalDate returnedOn, double finePaid) {
        this.id = id;
        this.bookId = bookId;
        this.title = title;
        this.borrowerId = borrowerId;
        this.borrowerName = borrowerName;
        this.borrowerRole = borrowerRole;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
        this.finePerDay = finePerDay;
        this.returnedOn = returnedOn;
        this.finePaid = finePaid;
    }

    public boolean isReturned() {
        return returnedOn != null;
    }

    public long getDaysOverdue(LocalDate today) {
        LocalDate end = isReturned() ? returnedOn : today;
        return Math.max(0, ChronoUnit.DAYS.between(dueOn, end));
    }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && getDaysOverdue(today) > 0;
    }

    public double getFine(LocalDate today) {
        if (isReturned()) {
            return finePaid;
        }
        return getDaysOverdue(today) * finePerDay;
    }

    public String getState(LocalDate today) {
        if (isReturned()) {
            return finePaid > 0 ? "Returned late" : "Returned";
        }
        long overdue = getDaysOverdue(today);
        if (overdue > 0) {
            return overdue + (overdue == 1 ? " day overdue" : " days overdue");
        }
        long left = ChronoUnit.DAYS.between(today, dueOn);
        if (left == 0) {
            return "Due today";
        }
        return left + (left == 1 ? " day left" : " days left");
    }

    public void markReturned(LocalDate today) {
        if (isReturned()) {
            throw new IllegalStateException("This loan was already returned.");
        }
        this.finePaid = getDaysOverdue(today) * finePerDay;
        this.returnedOn = today;
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getBorrowerId() {
        return borrowerId;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public String getBorrowerRole() {
        return borrowerRole;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public double getFinePerDay() {
        return finePerDay;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public double getFinePaid() {
        return finePaid;
    }
}
