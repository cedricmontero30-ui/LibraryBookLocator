package librarybooklocator.service;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Supplier;

import librarybooklocator.bst.BookTree;
import librarybooklocator.bst.SearchResult;
import librarybooklocator.db.BookDAO;
import librarybooklocator.db.BorrowerDAO;
import librarybooklocator.db.DBConnection;
import librarybooklocator.db.LibrarianDAO;
import librarybooklocator.db.LoanDAO;
import librarybooklocator.db.RulesDAO;
import librarybooklocator.model.Book;
import librarybooklocator.model.Borrower;
import librarybooklocator.model.BorrowingRules;
import librarybooklocator.model.Faculty;
import librarybooklocator.model.Librarian;
import librarybooklocator.model.Loan;
import librarybooklocator.model.Student;

public final class Library {

    public static final int SUGGESTION_LIMIT = 6;
    public static final ZoneId PHILIPPINES = ZoneId.of("Asia/Manila");

    private final BookTree tree = new BookTree();
    private final Map<Integer, Book> booksById = new HashMap<>();
    private final Map<String, Borrower> borrowers = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private Librarian librarian;
    private int nextBookId = 1;
    private int nextSequence = 1;
    private int nextLoanId = 1;

    private final Supplier<LocalDate> clock;
    private final DBConnection db;
    private final BookDAO bookDao;
    private final BorrowerDAO borrowerDao;
    private final LoanDAO loanDao;
    private final RulesDAO rulesDao;
    private final LibrarianDAO librarianDao;

    public Library(Path databaseFile) throws SQLException {
        this(databaseFile, () -> LocalDate.now(PHILIPPINES));
    }

    public Library(Path databaseFile, Supplier<LocalDate> clock) throws SQLException {
        this.clock = clock;
        this.db = new DBConnection(databaseFile);
        this.bookDao = new BookDAO(db);
        this.borrowerDao = new BorrowerDAO(db);
        this.loanDao = new LoanDAO(db);
        this.rulesDao = new RulesDAO(db);
        this.librarianDao = new LibrarianDAO(db);
        if (librarianDao.count() == 0) {
            SampleData.fill(this);
            insertEverything();
        } else {
            loadEverything();
        }
    }

    private void loadEverything() throws SQLException {
        rulesDao.load("Student", Student.rules());
        rulesDao.load("Faculty", Faculty.rules());
        librarian = librarianDao.find();
        for (Book book : bookDao.findAllInTreeOrder()) {
            restoreBook(book);
        }
        for (Borrower borrower : borrowerDao.findAll()) {
            restoreBorrower(borrower);
        }
        for (Loan loan : loanDao.findAll()) {
            restoreLoan(loan);
        }
        nextBookId = bookDao.maxId() + 1;
        nextSequence = bookDao.maxSequence() + 1;
        nextLoanId = loanDao.maxId() + 1;
    }

    private void insertEverything() throws SQLException {
        db.inTransaction(() -> {
            rulesDao.save("Student", Student.rules());
            rulesDao.save("Faculty", Faculty.rules());
            librarianDao.save(librarian);
            int order = 0;
            for (Book book : tree.preOrder()) {
                bookDao.insert(book, order++);
            }
            for (Borrower borrower : borrowers.values()) {
                borrowerDao.insert(borrower);
            }
            for (Loan loan : loans) {
                loanDao.insert(loan);
            }
        });
    }

    private void store(DBConnection.Work work) throws LibraryException {
        try {
            db.inTransaction(work);
        } catch (SQLException e) {
            throw new LibraryException("Could not save to the database: " + e.getMessage());
        }
    }

    public LocalDate today() {
        return clock.get();
    }

    public SearchResult search(String title) {
        return tree.search(title);
    }

    public List<Book> suggestions(String text, int limit) {
        return tree.prefixSearch(text, limit);
    }

    public List<Book> didYouMean(String text) {
        String key = BookTree.makeKey(text);
        for (int length = key.length(); length >= 2; length--) {
            List<Book> found = tree.prefixSearch(key.substring(0, length), 3);
            if (!found.isEmpty()) {
                return found;
            }
        }
        return Collections.emptyList();
    }

    public List<Book> catalog() {
        return tree.inOrder();
    }

    public List<String> categories() {
        TreeSet<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Book book : booksById.values()) {
            names.add(book.getCategory());
        }
        return new ArrayList<>(names);
    }

    public Book getBook(int id) {
        return booksById.get(id);
    }

    public Book addBook(String title, String author, String category, String shelf, int copies)
            throws LibraryException {
        Book existing = tree.find(title);
        if (existing != null) {
            throw new LibraryException("\u201c" + existing.getTitle()
                    + "\u201d is already in the catalog (Shelf " + existing.getShelf() + ").");
        }
        Book book;
        try {
            book = new Book(nextBookId, title, author, category, shelf, copies, nextSequence, today());
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        nextBookId++;
        nextSequence++;
        tree.insert(book);
        booksById.put(book.getId(), book);
        try {
            store(() -> {
                bookDao.insert(book, 0);
                bookDao.saveTreeOrder(tree.preOrder());
            });
        } catch (LibraryException e) {
            tree.delete(book.getTitle());
            booksById.remove(book.getId());
            throw e;
        }
        return book;
    }

    public Book updateBook(int id, String title, String author, String category, String shelf,
                           int copies) throws LibraryException {
        Book book = requireBook(id);
        String oldKey = BookTree.makeKey(book.getTitle());
        String newKey = BookTree.makeKey(title);
        if (!newKey.equals(oldKey)) {
            Book other = tree.find(title);
            if (other != null) {
                throw new LibraryException("\u201c" + other.getTitle() + "\u201d is already in the catalog.");
            }
        }
        try {
            new Book(id, title, author, category, shelf, Math.max(copies, 1), 0, today());
            book.setCopies(copies);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        if (!newKey.equals(oldKey)) {
            tree.delete(book.getTitle());
            book.setTitle(title);
            tree.insert(book);
        } else {
            book.setTitle(title);
        }
        book.setAuthor(author);
        book.setCategory(category);
        book.setShelf(shelf);
        boolean moved = !newKey.equals(oldKey);
        store(() -> {
            bookDao.update(book);
            if (moved) {
                bookDao.saveTreeOrder(tree.preOrder());
            }
        });
        return book;
    }

    public Book deleteBook(int id) throws LibraryException {
        Book book = requireBook(id);
        if (book.getOnLoan() > 0) {
            throw new LibraryException("\u201c" + book.getTitle() + "\u201d has " + plural(book.getOnLoan(), "copy", "copies")
                    + " on loan. Record the return first.");
        }
        tree.delete(book.getTitle());
        booksById.remove(id);
        store(() -> {
            bookDao.delete(id);
            bookDao.saveTreeOrder(tree.preOrder());
        });
        return book;
    }

    public int[] rebalance() throws LibraryException {
        int before = tree.height();
        tree.rebalance();
        store(() -> bookDao.saveTreeOrder(tree.preOrder()));
        return new int[] {before, tree.height()};
    }

    public int linearComparisons(String title) {
        Book target = tree.find(title);
        if (target == null) {
            return booksById.size();
        }
        int count = 0;
        for (Book book : booksById.values()) {
            if (book.getSequence() <= target.getSequence()) {
                count++;
            }
        }
        return count;
    }

    public String placement(Book book) {
        return tree.placement(book);
    }

    public int getTreeHeight() {
        return tree.height();
    }

    public int getBestHeight() {
        return tree.bestHeight();
    }

    public List<BookTree.Placed> treeLayout() {
        return tree.layout();
    }

    public int getTitleCount() {
        return tree.size();
    }

    public int getCopiesOnShelf() {
        int total = 0;
        for (Book book : booksById.values()) {
            total += book.getAvailable();
        }
        return total;
    }

    public LocalDate nextDueDate(Book book) {
        LocalDate next = null;
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getBookId() == book.getId()
                    && (next == null || loan.getDueOn().isBefore(next))) {
                next = loan.getDueOn();
            }
        }
        return next;
    }

    private Book requireBook(int id) throws LibraryException {
        Book book = booksById.get(id);
        if (book == null) {
            throw new LibraryException("That book is no longer in the catalog.");
        }
        return book;
    }

    public Borrower findBorrower(String id) {
        if (id == null) {
            return null;
        }
        String clean = id.trim();
        Borrower found = borrowers.get(clean);
        return found != null ? found : borrowers.get(clean.toUpperCase());
    }

    public List<Borrower> getBorrowers() {
        List<Borrower> list = new ArrayList<>(borrowers.values());
        list.sort(Comparator.comparing((Borrower b) -> b.getName().toLowerCase()));
        return list;
    }

    public Student registerStudent(String studentId, String name, String course,
                                   String password, String confirm) throws LibraryException {
        String id;
        try {
            id = Student.normalizeId(studentId);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        checkNewPassword(password, confirm);
        Borrower existing = borrowers.get(id);
        if (existing instanceof Faculty) {
            throw new LibraryException("ID " + id + " belongs to a faculty account.");
        }
        Student student = (Student) existing;
        try {
            if (student != null) {
                claimAccount(student, name);
                if (course != null && !course.trim().isEmpty()) {
                    student.setGroup(course);
                }
            } else {
                student = new Student(id, name, course);
            }
            student.setPassword(password);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        borrowers.put(student.getId(), student);
        Student saved = student;
        store(() -> {
            if (existing == null) {
                borrowerDao.insert(saved);
            } else {
                borrowerDao.update(saved);
            }
        });
        return student;
    }

    public Faculty registerFaculty(String facultyId, String name, String department,
                                   String password, String confirm) throws LibraryException {
        if (Student.isStudentId(facultyId)) {
            throw new LibraryException("This is a student ID. Use the Student tab to create the account.");
        }
        String id;
        try {
            id = Faculty.normalizeId(facultyId);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        checkNewPassword(password, confirm);
        Borrower existing = borrowers.get(id);
        if (existing instanceof Student) {
            throw new LibraryException("ID " + id + " belongs to a student account.");
        }
        Faculty faculty = (Faculty) existing;
        try {
            if (faculty != null) {
                claimAccount(faculty, name);
                if (department != null && !department.trim().isEmpty()) {
                    faculty.setGroup(department);
                }
            } else {
                faculty = new Faculty(id, name, department);
            }
            faculty.setPassword(password);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        borrowers.put(faculty.getId(), faculty);
        Faculty saved = faculty;
        store(() -> {
            if (existing == null) {
                borrowerDao.insert(saved);
            } else {
                borrowerDao.update(saved);
            }
        });
        return faculty;
    }

    private void claimAccount(Borrower existing, String name) throws LibraryException {
        if (existing.hasPassword()) {
            throw new LibraryException("ID " + existing.getId() + " already has an account. "
                    + "Sign in instead, or ask the librarian to reset your password.");
        }
        String typed = name == null ? "" : name.trim().replaceAll("\\s+", " ");
        if (!existing.getName().equalsIgnoreCase(typed)) {
            throw new LibraryException("ID " + existing.getId() + " is already in the library "
                    + "records under another name. Check your ID, or ask the librarian.");
        }
    }

    private void checkNewPassword(String password, String confirm) throws LibraryException {
        if (password == null || password.length() < 6) {
            throw new LibraryException("The password must have at least 6 characters.");
        }
        if (!password.equals(confirm)) {
            throw new LibraryException("The two passwords do not match.");
        }
    }

    public Borrower addBorrower(boolean faculty, String id, String name, String group)
            throws LibraryException {
        Borrower borrower;
        try {
            borrower = faculty ? new Faculty(id, name, group) : new Student(id, name, group);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        Borrower existing = borrowers.get(borrower.getId());
        if (existing != null) {
            throw new LibraryException("ID " + existing.getId() + " is already registered to "
                    + existing.getName() + " (" + existing.getRole().toLowerCase() + ").");
        }
        if (faculty && Student.isStudentId(id)) {
            throw new LibraryException("This is a student ID. Add the person as a student.");
        }
        borrowers.put(borrower.getId(), borrower);
        store(() -> borrowerDao.insert(borrower));
        return borrower;
    }

    public void updateBorrower(String id, String name, String group) throws LibraryException {
        Borrower borrower = requireBorrower(id);
        try {
            borrower.setName(name);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        borrower.setGroup(group);
        store(() -> borrowerDao.update(borrower));
    }

    public Borrower deleteBorrower(String id) throws LibraryException {
        Borrower borrower = requireBorrower(id);
        int out = getBooksOut(borrower);
        if (out > 0) {
            throw new LibraryException(borrower.getName() + " still has " + plural(out, "book", "books")
                    + " on loan. Record the returns first.");
        }
        borrowers.remove(borrower.getId());
        store(() -> borrowerDao.delete(borrower.getId()));
        return borrower;
    }

    public void resetPassword(String id) throws LibraryException {
        Borrower borrower = requireBorrower(id);
        borrower.clearPassword();
        store(() -> borrowerDao.update(borrower));
    }

    public int getBooksOut(Borrower borrower) {
        int count = 0;
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.getBorrowerId().equals(borrower.getId())) {
                count++;
            }
        }
        return count;
    }

    private Borrower requireBorrower(String id) throws LibraryException {
        Borrower borrower = findBorrower(id);
        if (borrower == null) {
            throw new LibraryException("That borrower is no longer registered.");
        }
        return borrower;
    }

    public int countBorrowers(String role) {
        int count = 0;
        for (Borrower borrower : borrowers.values()) {
            if (borrower.getRole().equals(role)) {
                count++;
            }
        }
        return count;
    }

    public Borrower signIn(String role, String id, String password) throws LibraryException {
        String clean;
        try {
            clean = "Student".equals(role) ? Student.normalizeId(id) : Faculty.normalizeId(id);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        Borrower borrower = borrowers.get(clean);
        if (borrower != null && !borrower.getRole().equals(role)) {
            throw new LibraryException("This is a " + borrower.getRole().toLowerCase()
                    + " account. Use the " + borrower.getRole() + " tab.");
        }
        if (borrower != null && !borrower.hasPassword()) {
            throw new LibraryException("This ID has no password yet. Click \u201cCreate an account\u201d to set one.");
        }
        if (borrower == null || !borrower.checkPassword(password)) {
            throw new LibraryException("Wrong ID or password.");
        }
        return borrower;
    }

    public Librarian signInLibrarian(String username, String password) throws LibraryException {
        String name = username == null ? "" : username.trim();
        if (!librarian.getId().equalsIgnoreCase(name) || !librarian.checkPassword(password)) {
            throw new LibraryException("Wrong username or password.");
        }
        return librarian;
    }

    public Librarian getLibrarian() {
        return librarian;
    }

    public void changeLibrarianPassword(String current, String password, String confirm)
            throws LibraryException {
        if (!librarian.checkPassword(current)) {
            throw new LibraryException("The current password is not correct.");
        }
        checkNewPassword(password, confirm);
        librarian.setPassword(password);
        store(() -> librarianDao.save(librarian));
    }

    public Loan borrow(String borrowerId, String title, int days) throws LibraryException {
        Borrower borrower = findBorrower(borrowerId);
        if (borrower == null) {
            throw new LibraryException("No student or faculty member with ID \u201c"
                    + (borrowerId == null ? "" : borrowerId.trim()) + "\u201d. Register them in Borrowers first.");
        }
        Book book = tree.find(title);
        if (book == null) {
            throw new LibraryException("\u201c" + (title == null ? "" : title.trim())
                    + "\u201d is not in the catalog.");
        }
        if (!book.isAvailable()) {
            LocalDate next = nextDueDate(book);
            throw new LibraryException("All copies of \u201c" + book.getTitle() + "\u201d are on loan."
                    + (next == null ? "" : " The next one is due back on " + Dates.format(next) + "."));
        }
        LocalDate today = today();
        int out = 0;
        for (Loan loan : loans) {
            if (loan.isReturned() || !loan.getBorrowerId().equals(borrower.getId())) {
                continue;
            }
            out++;
            if (loan.getBookId() == book.getId()) {
                throw new LibraryException(borrower.getName() + " already has \u201c" + book.getTitle() + "\u201d.");
            }
            if (loan.isOverdue(today)) {
                throw new LibraryException(borrower.getName() + " has an overdue book (\u201c"
                        + loan.getTitle() + "\u201d). Return it first.");
            }
        }
        if (out >= borrower.getMaxBooks()) {
            throw new LibraryException(borrower.getName() + " already has " + plural(out, "book", "books")
                    + ", the limit for " + borrower.getRole().toLowerCase() + ".");
        }
        if (days < 1 || days > 365) {
            throw new LibraryException("The loan period must be 1 to 365 days.");
        }
        Loan loan = new Loan(nextLoanId++, book, borrower, today, today.plusDays(days));
        book.lendCopy();
        loans.add(loan);
        try {
            store(() -> {
                loanDao.insert(loan);
                bookDao.setOnLoan(book.getId(), book.getOnLoan());
            });
        } catch (LibraryException e) {
            loans.remove(loan);
            book.returnCopy();
            throw e;
        }
        return loan;
    }

    public double returnLoan(int loanId) throws LibraryException {
        Loan loan = getLoan(loanId);
        if (loan == null) {
            throw new LibraryException("That loan no longer exists.");
        }
        if (loan.isReturned()) {
            throw new LibraryException("That loan was already returned.");
        }
        loan.markReturned(today());
        Book book = booksById.get(loan.getBookId());
        if (book != null) {
            book.returnCopy();
        }
        store(() -> {
            loanDao.markReturned(loan);
            if (book != null) {
                bookDao.setOnLoan(book.getId(), book.getOnLoan());
            }
        });
        return loan.getFinePaid();
    }

    public Loan getLoan(int id) {
        for (Loan loan : loans) {
            if (loan.getId() == id) {
                return loan;
            }
        }
        return null;
    }

    public List<Loan> getActiveLoans() {
        List<Loan> active = new ArrayList<>();
        for (Loan loan : loans) {
            if (!loan.isReturned()) {
                active.add(loan);
            }
        }
        active.sort(Comparator.comparing(Loan::getDueOn));
        return active;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> overdue = new ArrayList<>();
        LocalDate today = today();
        for (Loan loan : getActiveLoans()) {
            if (loan.isOverdue(today)) {
                overdue.add(loan);
            }
        }
        return overdue;
    }

    public List<Loan> getLoansOf(String borrowerId) {
        List<Loan> mine = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.getBorrowerId().equals(borrowerId)) {
                mine.add(loan);
            }
        }
        mine.sort(Comparator.comparing(Loan::isReturned)
                .thenComparing(Loan::getBorrowedOn, Comparator.reverseOrder()));
        return mine;
    }

    public List<Loan> getHistory(String filter) {
        List<Loan> list = new ArrayList<>();
        LocalDate today = today();
        for (Loan loan : loans) {
            boolean keep;
            if ("On loan".equals(filter)) {
                keep = !loan.isReturned();
            } else if ("Overdue".equals(filter)) {
                keep = loan.isOverdue(today);
            } else if ("Returned".equals(filter)) {
                keep = loan.isReturned();
            } else {
                keep = true;
            }
            if (keep) {
                list.add(loan);
            }
        }
        Collections.reverse(list);
        return list;
    }

    public List<String> getRecentActivity(int limit) {
        List<Object[]> events = new ArrayList<>();
        for (Loan loan : loans) {
            events.add(new Object[] {loan.getBorrowedOn(), loan.getId() * 2,
                    loan.getBorrowerName() + " borrowed \u201c" + loan.getTitle() + "\u201d"});
            if (loan.isReturned()) {
                events.add(new Object[] {loan.getReturnedOn(), loan.getId() * 2 + 1,
                        loan.getBorrowerName() + " returned \u201c" + loan.getTitle() + "\u201d"});
            }
        }
        events.sort((a, b) -> {
            int byDate = ((LocalDate) b[0]).compareTo((LocalDate) a[0]);
            return byDate != 0 ? byDate : Integer.compare((Integer) b[1], (Integer) a[1]);
        });
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < events.size() && i < limit; i++) {
            lines.add(Dates.formatShort((LocalDate) events.get(i)[0]) + "  \u00b7  " + events.get(i)[2]);
        }
        return lines;
    }

    public BorrowingRules getStudentRules() {
        return Student.rules();
    }

    public BorrowingRules getFacultyRules() {
        return Faculty.rules();
    }

    public void updateRules(int studentDays, int studentMax, double studentFine,
                            int facultyDays, int facultyMax, double facultyFine) throws LibraryException {
        try {
            new BorrowingRules(studentDays, studentMax, studentFine);
            new BorrowingRules(facultyDays, facultyMax, facultyFine);
        } catch (IllegalArgumentException e) {
            throw new LibraryException(e.getMessage());
        }
        setRules(Student.rules(), studentDays, studentMax, studentFine);
        setRules(Faculty.rules(), facultyDays, facultyMax, facultyFine);
        store(() -> {
            rulesDao.save("Student", Student.rules());
            rulesDao.save("Faculty", Faculty.rules());
        });
    }

    static void setRules(BorrowingRules rules, int days, int max, double fine) {
        rules.setLoanDays(days);
        rules.setMaxBooks(max);
        rules.setFinePerDay(fine);
    }

    public Path getDatabaseFile() {
        return db.getFile();
    }

    void restoreCounters(int bookId, int sequence, int loanId) {
        this.nextBookId = bookId;
        this.nextSequence = sequence;
        this.nextLoanId = loanId;
    }

    void restoreLibrarian(Librarian librarian) {
        this.librarian = librarian;
    }

    void restoreBook(Book book) {
        tree.insert(book);
        booksById.put(book.getId(), book);
    }

    void restoreBorrower(Borrower borrower) {
        borrowers.put(borrower.getId(), borrower);
    }

    void restoreLoan(Loan loan) {
        loans.add(loan);
    }

    static String plural(int count, String one, String many) {
        return count + " " + (count == 1 ? one : many);
    }
}
