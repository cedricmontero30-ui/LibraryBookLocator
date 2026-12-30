package librarybooklocator.model;

public class BorrowingRules {

    private int loanDays;
    private int maxBooks;
    private double finePerDay;

    public BorrowingRules(int loanDays, int maxBooks, double finePerDay) {
        setLoanDays(loanDays);
        setMaxBooks(maxBooks);
        setFinePerDay(finePerDay);
    }

    public int getLoanDays() {
        return loanDays;
    }

    public final void setLoanDays(int loanDays) {
        if (loanDays < 1 || loanDays > 365) {
            throw new IllegalArgumentException("The loan period must be 1 to 365 days.");
        }
        this.loanDays = loanDays;
    }

    public int getMaxBooks() {
        return maxBooks;
    }

    public final void setMaxBooks(int maxBooks) {
        if (maxBooks < 1 || maxBooks > 50) {
            throw new IllegalArgumentException("The book limit must be 1 to 50.");
        }
        this.maxBooks = maxBooks;
    }

    public double getFinePerDay() {
        return finePerDay;
    }

    public final void setFinePerDay(double finePerDay) {
        if (finePerDay < 0 || finePerDay > 1000) {
            throw new IllegalArgumentException("The fine per day must be 0 to 1,000 pesos.");
        }
        this.finePerDay = Math.round(finePerDay * 100) / 100.0;
    }
}
