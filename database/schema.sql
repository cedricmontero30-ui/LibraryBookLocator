-- Library Book Locator - SQLite database schema
-- The app creates these tables by itself in library.db the first time it runs,
-- and fills them with the sample books and accounts. You do not need to run
-- this file. It is here so the database structure can be read or rebuilt:
--     sqlite3 library.db < database/schema.sql
-- (The app then adds the sample data the next time it starts.)

PRAGMA foreign_keys = ON;

-- Loan period, book limit and fine for each kind of borrower (2 rows).
CREATE TABLE IF NOT EXISTS borrowing_rules (
    role          TEXT    PRIMARY KEY CHECK (role IN ('Student', 'Faculty')),
    loan_days     INTEGER NOT NULL,
    max_books     INTEGER NOT NULL,
    fine_per_day  REAL    NOT NULL
);

-- The librarian account (the password is stored only as a salted hash).
CREATE TABLE IF NOT EXISTS librarian (
    username      TEXT    PRIMARY KEY,
    password_hash TEXT    NOT NULL
);

-- The catalog. title_key is the title in lowercase with single spaces: the
-- binary search tree key, and UNIQUE so the same title cannot be added twice.
-- tree_order is the book's position in a pre-order walk of the tree, so the
-- app rebuilds the same tree every time it starts.
CREATE TABLE IF NOT EXISTS books (
    book_id       INTEGER PRIMARY KEY,
    title         TEXT    NOT NULL,
    title_key     TEXT    NOT NULL UNIQUE,
    author        TEXT    NOT NULL DEFAULT '',
    category      TEXT    NOT NULL,
    shelf         TEXT    NOT NULL,
    copies        INTEGER NOT NULL CHECK (copies >= 1),
    on_loan       INTEGER NOT NULL DEFAULT 0 CHECK (on_loan >= 0 AND on_loan <= copies),
    added_on      TEXT    NOT NULL,          -- YYYY-MM-DD
    sequence_no   INTEGER NOT NULL,          -- 1 = first book the library added
    tree_order    INTEGER NOT NULL
);

-- Students and faculty in one table, told apart by role.
CREATE TABLE IF NOT EXISTS borrowers (
    borrower_id   TEXT    PRIMARY KEY,       -- e.g. 25-01234 or 001234
    role          TEXT    NOT NULL REFERENCES borrowing_rules (role),
    name          TEXT    NOT NULL,
    group_name    TEXT    NOT NULL DEFAULT '',   -- course (students) or department (faculty)
    password_hash TEXT    NOT NULL DEFAULT ''    -- '' = no password set yet
);

-- Every borrowing, kept as the loan history. The title, name and role are
-- copied in so the history still reads correctly if a book or an account
-- is removed later.
CREATE TABLE IF NOT EXISTS loans (
    loan_id       INTEGER PRIMARY KEY,
    book_id       INTEGER REFERENCES books (book_id) ON DELETE SET NULL,
    title         TEXT    NOT NULL,
    borrower_id   TEXT    REFERENCES borrowers (borrower_id) ON DELETE SET NULL,
    borrower_name TEXT    NOT NULL,
    borrower_role TEXT    NOT NULL,
    borrowed_on   TEXT    NOT NULL,          -- YYYY-MM-DD
    due_on        TEXT    NOT NULL,
    fine_per_day  REAL    NOT NULL,
    returned_on   TEXT,                      -- NULL while the book is out
    fine_paid     REAL    NOT NULL DEFAULT 0
);
