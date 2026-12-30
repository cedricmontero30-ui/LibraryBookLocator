package librarybooklocator.bst;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import librarybooklocator.model.Book;

public class SearchResult {

    public static class Step {
        private final Book book;
        private final String move;

        Step(Book book, String move) {
            this.book = book;
            this.move = move;
        }

        public Book getBook() {
            return book;
        }

        public String getMove() {
            return move;
        }
    }

    private final Book book;
    private final List<Step> steps;

    SearchResult(Book book, List<Step> steps) {
        this.book = book;
        this.steps = Collections.unmodifiableList(new ArrayList<>(steps));
    }

    public boolean isFound() {
        return book != null;
    }

    public Book getBook() {
        return book;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public int getComparisons() {
        return steps.size();
    }

    public String describePath() {
        StringBuilder text = new StringBuilder();
        for (Step step : steps) {
            if (text.length() > 0) {
                text.append(" \u2192 ");
            }
            text.append(step.getBook().getTitle());
        }
        if (!isFound() && !steps.isEmpty()) {
            text.append(" \u2192 empty link");
        }
        return text.toString();
    }
}
