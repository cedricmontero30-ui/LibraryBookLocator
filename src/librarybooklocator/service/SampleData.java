package librarybooklocator.service;

import java.time.LocalDate;

import librarybooklocator.model.Book;
import librarybooklocator.model.Borrower;
import librarybooklocator.model.Faculty;
import librarybooklocator.model.Librarian;
import librarybooklocator.model.Loan;
import librarybooklocator.model.Student;

final class SampleData {

    static final String STUDENT_PASSWORD = "student123";
    static final String FACULTY_PASSWORD = "faculty123";

    private static final String[][] BOOKS = {
        {"Literature and Society", "Literature", "C-3"},
        {"Chemistry Essentials", "Science", "B-1"},
        {"Statistics for Beginners", "Mathematics", "D-2"},
        {"Biology Basics", "Science", "B-4"},
        {"Economics Today", "Social Science", "A-2"},
        {"Philippine History", "History", "E-1"},
        {"World Geography", "Social Science", "E-5"},
    };

    private SampleData() {
    }

    static void fill(Library library) {
        LocalDate today = library.today();
        Library.setRules(Student.rules(), 7, 3, 5.00);
        Library.setRules(Faculty.rules(), 30, 10, 5.00);

        Librarian librarian = new Librarian(Librarian.DEFAULT_USERNAME);
        librarian.setPassword(Librarian.DEFAULT_PASSWORD);
        library.restoreLibrarian(librarian);

        int id = 1;
        for (String[] b : BOOKS) {
            library.restoreBook(new Book(id, b[0], "", b[1], b[2], 1, id, today));
            id++;
        }

        Student juan = student("25-01234", "Juan Dela Cruz", "BSCS 1");
        Student maria = student("24-02718", "Maria Santos", "BSEd 2");
        Student ana = student("23-00456", "Ana Reyes", "BSBA 3");
        Faculty rosa = new Faculty("001234", "Rosa Villanueva", "Computer Science");
        rosa.setPassword(FACULTY_PASSWORD);
        for (Borrower borrower : new Borrower[] {juan, maria, ana, rosa}) {
            library.restoreBorrower(borrower);
        }

        int loanId = 1;
        Book biology = library.search("Biology Basics").getBook();
        LocalDate anaBorrowed = today.minusDays(12);
        library.restoreLoan(new Loan(loanId++, biology.getId(), biology.getTitle(), ana.getId(), ana.getName(),
                ana.getRole(), anaBorrowed, anaBorrowed.plusDays(7), ana.getFinePerDay(), today.minusDays(6), 0));

        loanId = lend(library, loanId, "Statistics for Beginners", juan, today.minusDays(4));
        loanId = lend(library, loanId, "World Geography", maria, today.minusDays(9));

        library.restoreCounters(id, id, loanId);
    }

    private static Student student(String id, String name, String course) {
        Student student = new Student(id, name, course);
        student.setPassword(STUDENT_PASSWORD);
        return student;
    }

    private static int lend(Library library, int loanId, String title, Borrower borrower, LocalDate borrowed) {
        Book book = library.search(title).getBook();
        book.lendCopy();
        library.restoreLoan(new Loan(loanId, book, borrower, borrowed, borrowed.plusDays(borrower.getLoanDays())));
        return loanId + 1;
    }
}
