LIBRARY BOOK LOCATOR
A database-driven Java Swing desktop application for a school library

Developer : Cedric James M. Montero
Course    : Object-Oriented Programming (Java)
Instructor: Coravil Joy C. Avila

======================================================================
1. USERNAMES AND PASSWORDS
======================================================================

On the sign-in window, choose the tab first (Student, Faculty or Librarian).

  Tab        ID / Username   Password     Who
  ---------  --------------  -----------  ----------------------------------
  Librarian  admin           admin123     The librarian (manages everything)
  Student    25-01234        student123   Juan Dela Cruz, BSCS 1
  Student    24-02718        student123   Maria Santos, BSEd 2 (has an overdue book)
  Student    23-00456        student123   Ana Reyes, BSBA 3
  Faculty    001234          faculty123   Rosa Villanueva, Computer Science

Students and faculty can also click "Create an account" to register.

======================================================================
2. HOW TO RUN
======================================================================

You need Java 11 or newer (recent Eclipse versions already include it).

Option A - Eclipse
  1. File > Import... > General > Existing Projects into Workspace > Next.
  2. "Select root directory": choose the LibraryBookLocator folder
     (or "Select archive file" if you have the .zip). Click Finish.
  3. Open src > librarybooklocator > Main.java.
  4. Right-click Main.java > Run As > Java Application.

  The SQLite driver (lib/sqlite-jdbc-3.47.1.0.jar) is already on the
  build path. To keep the project small, the driver keeps only its
  Windows, macOS and 64-bit Linux parts. On any other computer, download
  the full sqlite-jdbc-3.47.1.0.jar from
  https://github.com/xerial/sqlite-jdbc/releases and put it in lib/. If Eclipse shows errors about it, right-click the project >
  Build Path > Configure Build Path > Libraries > Add JARs... and choose
  lib/sqlite-jdbc-3.47.1.0.jar.

Option B - without Eclipse
  Double-click dist/LibraryBookLocator.jar, or in a terminal opened in the
  project folder type:
      java -jar dist/LibraryBookLocator.jar
  Keep the dist and lib folders together inside the project folder.

======================================================================
3. THE DATABASE (SQLite)
======================================================================

The database is the file library.db in the project folder. It already
has the sample books, accounts and loans.

  - Nothing has to be imported. There is no server to start.
  - If library.db is deleted, the app creates a new one by itself the
    next time it starts, with all the tables and the sample data.
  - database/schema.sql shows every table (CREATE TABLE statements).
    To rebuild the empty tables by hand:  sqlite3 library.db < database/schema.sql
  - To look inside the database, open library.db with the free
    "DB Browser for SQLite" (https://sqlitebrowser.org).

Tables: borrowing_rules, librarian, books, borrowers, loans.
Every Add, Edit, Remove, Lend and Return in the app is saved right away
with an SQL INSERT, UPDATE or DELETE.

======================================================================
4. WHAT THE APP DOES
======================================================================

Students and faculty
  - Search books: type a title; suggestions appear as you type. Shows the
    shelf, copies on the shelf, and the path of the binary search tree search.
  - Catalog A-Z: every title in alphabetical order, with filters.
  - My borrowed books: due dates, overdue books and fines.

Librarian
  - Dashboard, Search books, Manage books (add, edit, remove, rebalance tree),
    Borrow & return, Borrowers (add, edit, remove, reset password),
    Loan history (with CSV export), Settings (borrowing rules, password).

Borrowing rules (can be changed in Settings)
  Student: 7 days, at most 3 books, P5.00 fine per day late
  Faculty: 30 days, at most 10 books, P5.00 fine per day late

Users are signed out after 3 minutes with no mouse or keyboard activity.
For a demonstration, use a shorter time: Run > Run Configurations > Main >
Arguments > VM arguments:  -Dlbl.idleSeconds=20

3D movement
  The sign-in window shows the library in 3D. The camera walks up to the
  entrance when the app starts, moves when you choose Student, Faculty or
  Librarian, and flies in through the door when you sign in. In the main
  window, every tab has its own place in the library: choosing a tab moves
  the camera there while the page flies away and the new one arrives.
  Signing out walks back out through the door.
  The 3D is drawn by the project's own small renderer (package view3d),
  with plain Java 2D, so no extra library is needed.
  To turn the movement off (on a slow computer), add the VM argument
      -Dlbl.motion=off

======================================================================
5. PROJECT FOLDER
======================================================================

  src/librarybooklocator/
      Main.java       starts the program
      model/          User, Borrower, Student, Faculty, Librarian,
                      BorrowingRules, Book, Loan
      bst/            BookTree, BSTNode, SearchResult (the binary search tree)
      db/             DBConnection and the DAO classes (all the SQL)
      service/        Library (the rules), SampleData, LibraryException, Dates
      util/           PasswordHasher (salted PBKDF2 password hashes)
      ui/             the Swing windows, tabs and forms
      view3d/         the 3D library and its renderer: Scene3D, Shape3D and
                      its shapes (Bookcase, Lamp, Desk, ...), SceneView
  lib/                sqlite-jdbc-3.47.1.0.jar (the SQLite JDBC driver)
  dist/               LibraryBookLocator.jar (the runnable program)
  database/           schema.sql
  library.db          the SQLite database
  MANIFEST.MF         the manifest used to build the runnable jar
  .project, .classpath, .settings/   Eclipse project files

======================================================================
6. OOP IN THE CODE
======================================================================

Search the code for "OOP PILLAR" to find each explanation.

  Encapsulation  private fields with checked setters: User (password is
                 only set through setPassword, which hashes it), Book
                 (copies change only through lendCopy/returnCopy),
                 BorrowingRules, Library.
  Inheritance    User -> Borrower -> Student / Faculty, User -> Librarian;
                 BaseDAO -> BookDAO, BorrowerDAO, LoanDAO, RulesDAO,
                 LibrarianDAO; MainFrame -> BorrowerFrame / LibrarianFrame;
                 LibraryPanel -> every tab; Shape3D -> Block -> Lamp,
                 Shape3D -> Tile -> WindowPane, Shape3D -> Bookcase, Desk,
                 ReadingTable, Chair, Tree; JTabbedPane -> MovingTabs.
  Polymorphism   getRole(), getRules(), getLoanDays(), getMaxBooks():
                 7 days for a Student, 30 for Faculty, from the same call.
                 In 3D, the scene calls build(), light() and halo() on every
                 shape; a Lamp gives a light and a glow, a Chair gives none.
  Abstraction    abstract classes User, Borrower, BaseDAO, MainFrame,
                 LibraryPanel, RowTableModel and Shape3D.
