package librarybooklocator.model;

import java.time.LocalDate;

public class Book {

    private final int id;
    private String title;
    private String author;
    private String category;
    private String shelf;
    private int copies;
    private int onLoan;
    private final int sequence;
    private final LocalDate addedOn;

    public Book(int id, String title, String author, String category, String shelf,
                int copies, int sequence, LocalDate addedOn) {
        this.id = id;
        setTitle(title);
        setAuthor(author);
        setCategory(category);
        setShelf(shelf);
        setCopies(copies);
        this.sequence = sequence;
        this.addedOn = addedOn;
    }

    public int getAvailable() {
        return copies - onLoan;
    }

    public boolean isAvailable() {
        return getAvailable() > 0;
    }

    public String getStatus() {
        return isAvailable() ? "Available" : "Borrowed";
    }

    public void lendCopy() {
        if (!isAvailable()) {
            throw new IllegalStateException("No copy of \"" + title + "\" is on the shelf.");
        }
        onLoan++;
    }

    public void returnCopy() {
        if (onLoan > 0) {
            onLoan--;
        }
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public final void setTitle(String title) {
        String clean = clean(title);
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Please enter the book title.");
        }
        if (clean.length() > 150) {
            throw new IllegalArgumentException("The title can have at most 150 characters.");
        }
        this.title = clean;
    }

    public String getAuthor() {
        return author;
    }

    public final void setAuthor(String author) {
        this.author = clean(author);
    }

    public String getCategory() {
        return category;
    }

    public final void setCategory(String category) {
        String clean = clean(category);
        this.category = clean.isEmpty() ? "General" : clean;
    }

    public String getShelf() {
        return shelf;
    }

    public final void setShelf(String shelf) {
        String clean = clean(shelf).toUpperCase();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Please enter the shelf location, for example C-3.");
        }
        this.shelf = clean;
    }

    public int getCopies() {
        return copies;
    }

    public final void setCopies(int copies) {
        if (copies < 1 || copies > 999) {
            throw new IllegalArgumentException("Copies must be 1 to 999.");
        }
        if (copies < onLoan) {
            throw new IllegalArgumentException(
                    onLoan + " copies are on loan now, so copies cannot be less than " + onLoan + ".");
        }
        this.copies = copies;
    }

    public int getOnLoan() {
        return onLoan;
    }

    public void restoreOnLoan(int onLoan) {
        this.onLoan = Math.max(0, Math.min(onLoan, copies));
    }

    public int getSequence() {
        return sequence;
    }

    public LocalDate getAddedOn() {
        return addedOn;
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim().replaceAll("\\s+", " ");
    }

    @Override
    public String toString() {
        return title;
    }
}
